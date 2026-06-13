package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.WorkOrderStatus;
import com.smartfire.common.WorkOrderType;
import com.smartfire.entity.*;
import com.smartfire.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class WorkOrderService {

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private FireStationService fireStationService;

    @Resource
    private NotificationService notificationService;

    private static final AtomicInteger ORDER_SEQ = new AtomicInteger(0);

    public WorkOrder createEmergencyWorkOrder(Warning warning, FireFacility facility, Building building) {
        WorkOrder order = new WorkOrder();
        order.setOrderCode(generateOrderCode("EMR"));
        order.setOrderType(WorkOrderType.EMERGENCY_RESPONSE.getCode());
        order.setWarningId(warning.getId());
        order.setFacilityId(warning.getFacilityId());
        order.setBuildingId(warning.getBuildingId());
        order.setTitle(String.format("应急处置 - %s 预警级别%d", facility.getFacilityName(), warning.getWarningLevel()));
        order.setDescription(warning.getDescription());
        order.setPriority(warning.getWarningLevel());
        order.setStatus(WorkOrderStatus.PENDING.getCode());

        if (building != null) {
            order.setLongitude(building.getLongitude());
            order.setLatitude(building.getLatitude());
            order.setArea(building.getArea());
        }

        FireStation station = fireStationService.findNearestAvailableStation(
                order.getLongitude(), order.getLatitude(), warning.getWarningLevel());
        if (station != null) {
            order.setAssignedStationId(station.getId());
            order.setAssignedUserName(station.getContactPerson());
            order.setAssignedTime(LocalDateTime.now());
            order.setStatus(WorkOrderStatus.ASSIGNED.getCode());
            fireStationService.incrementLoad(station.getId());

            notificationService.sendWorkOrderNotification(order.getId(), order.getOrderType(),
                    order.getTitle(), "fire_department", station.getId(), station.getStationName());
        }

        if (warning.getWarningLevel() >= 3) {
            order.setDeadline(LocalDateTime.now().plusMinutes(10));
        } else if (warning.getWarningLevel() >= 2) {
            order.setDeadline(LocalDateTime.now().plusMinutes(30));
        } else {
            order.setDeadline(LocalDateTime.now().plusHours(2));
        }

        workOrderMapper.insert(order);
        log.info("Emergency work order created: {}, assigned to station: {}", order.getOrderCode(),
                station != null ? station.getStationName() : "none");
        return order;
    }

    public WorkOrder createLaneViolationWorkOrder(FireLaneViolation violation) {
        WorkOrder order = new WorkOrder();
        order.setOrderCode(generateOrderCode("LAN"));
        order.setOrderType(WorkOrderType.LANE_VIOLATION.getCode());
        order.setTitle(String.format("消防通道违停 - 车牌 %s", violation.getPlateNumber()));
        order.setDescription(String.format("车牌号 %s 在 %s 占用消防通道", violation.getPlateNumber(), violation.getCameraLocation()));
        order.setPriority(2);
        order.setStatus(WorkOrderStatus.PENDING.getCode());
        order.setArea(violation.getLaneArea());
        workOrderMapper.insert(order);
        return order;
    }

    public WorkOrder createRectificationWorkOrder(InspectionTask task) {
        WorkOrder order = new WorkOrder();
        order.setOrderCode(generateOrderCode("REC"));
        order.setOrderType(WorkOrderType.RECTIFICATION.getCode());
        order.setFacilityId(task.getFacilityId());
        order.setBuildingId(task.getBuildingId());
        order.setTitle(String.format("整改工单 - %s 不合格", task.getBuildingName()));
        order.setDescription(task.getUnqualifiedItems());
        order.setPriority(3);
        order.setStatus(WorkOrderStatus.PENDING.getCode());
        order.setArea(task.getArea());
        order.setDeadline(LocalDateTime.now().plusDays(3));
        workOrderMapper.insert(order);

        task.setRectificationOrderId(order.getId());
        log.info("Rectification work order created: {} for task: {}", order.getOrderCode(), task.getTaskCode());
        return order;
    }

    public WorkOrder createMaintenanceWorkOrder(ElectronicTag tag, String abnormalType) {
        WorkOrder order = new WorkOrder();
        order.setOrderCode(generateOrderCode("MNT"));
        order.setOrderType(WorkOrderType.EQUIPMENT_MAINTENANCE.getCode());
        order.setFacilityId(tag.getFacilityId());
        order.setBuildingId(tag.getBuildingId());
        order.setTitle(String.format("设备维护 - %s %s", tag.getFacilityName(), abnormalType));
        order.setDescription(String.format("%s 位置 %s 检测到异常: %s", tag.getFacilityName(), tag.getLocation(), abnormalType));
        order.setPriority(2);
        order.setStatus(WorkOrderStatus.ASSIGNED.getCode());
        order.setArea(tag.getArea());
        order.setMaintenanceUnitId(tag.getMaintenanceUnitId());
        order.setMaintenanceUnitName(tag.getMaintenanceUnitName());
        order.setAssignedTime(LocalDateTime.now());
        if ("expiry".equals(abnormalType)) {
            order.setDeadline(LocalDateTime.now().plusDays(1));
        } else {
            order.setDeadline(LocalDateTime.now().plusDays(3));
        }

        workOrderMapper.insert(order);

        if (tag.getMaintenanceUnitId() != null) {
            notificationService.sendWorkOrderNotification(order.getId(), order.getOrderType(),
                    order.getTitle(), "maintenance", tag.getMaintenanceUnitId(), tag.getMaintenanceUnitName());
        }

        log.info("Maintenance work order created: {} for tag: {}", order.getOrderCode(), tag.getTagCode());
        return order;
    }

    public void completeWorkOrder(Long orderId, String result) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) return;

        order.setStatus(WorkOrderStatus.COMPLETED.getCode());
        order.setCompletedTime(LocalDateTime.now());
        order.setResult(result);
        workOrderMapper.updateById(order);

        if (order.getAssignedStationId() != null) {
            fireStationService.decrementLoad(order.getAssignedStationId());
        }

        notificationService.sendNotification("work_order_completed", orderId,
                "property", order.getBuildingId(), "物业管理",
                "工单完成通知", String.format("工单 %s 已完成", order.getOrderCode()));
    }

    public void escalateWorkOrder(Long orderId, String reason) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) return;

        order.setStatus(WorkOrderStatus.ESCALATED.getCode());
        workOrderMapper.updateById(order);

        notificationService.sendEscalationNotification(order.getWarningId(), reason, order.getBuildingId());
    }

    private String generateOrderCode(String prefix) {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int seq = ORDER_SEQ.incrementAndGet() % 10000;
        return String.format("%s-%s-%04d", prefix, datePart, seq);
    }

    public long countByStatusAndArea(String status, String area) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrder::getDeleted, 0);
        if (status != null) wrapper.eq(WorkOrder::getStatus, status);
        if (area != null) wrapper.eq(WorkOrder::getArea, area);
        return workOrderMapper.selectCount(wrapper);
    }
}
