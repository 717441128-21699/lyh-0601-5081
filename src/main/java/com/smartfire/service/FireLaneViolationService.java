package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.FireLaneViolation;
import com.smartfire.mapper.FireLaneViolationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class FireLaneViolationService {

    @Resource
    private FireLaneViolationMapper violationMapper;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private NotificationService notificationService;

    @Value("${fire.lane.vehicle-removal-timeout-minutes:30}")
    private int removalTimeoutMinutes;

    private static final AtomicInteger VIOLATION_SEQ = new AtomicInteger(0);

    public FireLaneViolation reportViolation(FireLaneViolation violation) {
        violation.setViolationCode(generateViolationCode());
        violation.setViolationTime(LocalDateTime.now());
        violation.setStatus("detected");
        violation.setOwnerNotified(false);
        violation.setPropertyNotified(false);
        violation.setEnforced(false);
        violationMapper.insert(violation);

        workOrderService.createLaneViolationWorkOrder(violation);

        notificationService.sendLaneViolationNotification(violation.getId(),
                violation.getPlateNumber(), violation.getCameraLocation());

        violation.setOwnerNotified(true);
        violation.setOwnerNotifyTime(LocalDateTime.now());
        violation.setPropertyNotified(true);
        violation.setPropertyNotifyTime(LocalDateTime.now());
        violation.setStatus("notified");
        violationMapper.updateById(violation);

        log.info("Fire lane violation reported: plate={}, location={}",
                violation.getPlateNumber(), violation.getCameraLocation());
        return violation;
    }

    public void checkTimeoutViolations() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(removalTimeoutMinutes);
        List<FireLaneViolation> violations = violationMapper.selectList(
                new LambdaQueryWrapper<FireLaneViolation>()
                        .eq(FireLaneViolation::getStatus, "notified")
                        .eq(FireLaneViolation::getEnforced, false)
                        .lt(FireLaneViolation::getViolationTime, timeoutThreshold));

        for (FireLaneViolation violation : violations) {
            violation.setEnforced(true);
            violation.setEnforceTime(LocalDateTime.now());
            violation.setStatus("enforced");
            violationMapper.updateById(violation);

            notificationService.sendEnforcementNotification(violation.getId(),
                    violation.getPlateNumber(), violation.getCameraLocation());

            log.warn("Lane violation enforced: plate={}, location={}, minutes elapsed",
                    violation.getPlateNumber(), violation.getCameraLocation());
        }
    }

    public void markVehicleRemoved(Long violationId) {
        FireLaneViolation violation = violationMapper.selectById(violationId);
        if (violation != null) {
            violation.setStatus("removed");
            violationMapper.updateById(violation);
            log.info("Vehicle removed: violationId={}, plate={}", violationId, violation.getPlateNumber());
        }
    }

    private String generateViolationCode() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int seq = VIOLATION_SEQ.incrementAndGet() % 10000;
        return String.format("VLN-%s-%04d", datePart, seq);
    }

    public long countByAreaAndDate(String area, LocalDateTime since) {
        LambdaQueryWrapper<FireLaneViolation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FireLaneViolation::getDeleted, 0);
        if (area != null) wrapper.eq(FireLaneViolation::getLaneArea, area);
        if (since != null) wrapper.ge(FireLaneViolation::getViolationTime, since);
        return violationMapper.selectCount(wrapper);
    }
}
