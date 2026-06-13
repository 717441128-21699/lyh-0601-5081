package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.WarningLevel;
import com.smartfire.entity.*;
import com.smartfire.mapper.*;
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
public class WarningService {

    @Resource
    private WarningMapper warningMapper;

    @Resource
    private ThresholdConfigMapper thresholdConfigMapper;

    @Resource
    private FireFacilityMapper fireFacilityMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private NotificationService notificationService;

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Value("${fire.warning.response-timeout-minutes:15}")
    private int responseTimeoutMinutes;

    private static final AtomicInteger WARNING_SEQ = new AtomicInteger(0);

    public Warning evaluateAndCreateWarning(FacilityData data) {
        String facilityType = data.getFacilityType();
        List<ThresholdConfig> configs = thresholdConfigMapper.selectList(
                new LambdaQueryWrapper<ThresholdConfig>()
                        .eq(ThresholdConfig::getFacilityType, facilityType)
                        .eq(ThresholdConfig::getEnabled, true));

        Warning highestWarning = null;
        for (ThresholdConfig config : configs) {
            Double actualValue = getParameterValue(data, config.getParameterName());
            if (actualValue == null) continue;

            int level = determineWarningLevel(config, actualValue);
            if (level > 0) {
                Warning warning = createWarning(data, config, actualValue, level);
                if (highestWarning == null || level > highestWarning.getWarningLevel()) {
                    highestWarning = warning;
                }
            }
        }

        if (highestWarning != null) {
            FireFacility facility = fireFacilityMapper.selectById(data.getFacilityId());
            Building building = facility != null ? buildingMapper.selectById(facility.getBuildingId()) : null;
            workOrderService.createEmergencyWorkOrder(highestWarning, facility, building);

            String buildingName = building != null ? building.getBuildingName() : "未知建筑";
            notificationService.sendWarningNotification(highestWarning.getId(),
                    highestWarning.getWarningLevel(), highestWarning.getDescription(),
                    highestWarning.getBuildingId(), buildingName);
        }

        return highestWarning;
    }

    private int determineWarningLevel(ThresholdConfig config, Double actualValue) {
        String mode = config.getCompareMode();
        int level = 0;

        if ("gt".equals(mode)) {
            if (actualValue > config.getLevel4Threshold()) level = 4;
            else if (actualValue > config.getLevel3Threshold()) level = 3;
            else if (actualValue > config.getLevel2Threshold()) level = 2;
            else if (actualValue > config.getLevel1Threshold()) level = 1;
        } else if ("lt".equals(mode)) {
            if (actualValue < config.getLevel4Threshold()) level = 4;
            else if (actualValue < config.getLevel3Threshold()) level = 3;
            else if (actualValue < config.getLevel2Threshold()) level = 2;
            else if (actualValue < config.getLevel1Threshold()) level = 1;
        }

        return level;
    }

    private Double getParameterValue(FacilityData data, String paramName) {
        switch (paramName) {
            case "pressure": return data.getSprinklerPressure();
            case "concentration": return data.getSmokeConcentration();
            case "current": return data.getElectricalCurrent();
            case "temperature": return data.getElectricalTemperature();
            default: return null;
        }
    }

    private Warning createWarning(FacilityData data, ThresholdConfig config, Double actualValue, int level) {
        Warning warning = new Warning();
        warning.setWarningCode(generateWarningCode());
        warning.setFacilityId(data.getFacilityId());
        warning.setWarningLevel(level);
        warning.setWarningType(data.getFacilityType());
        warning.setWarningSource(config.getParameterName());
        warning.setActualValue(actualValue);

        Double threshold = getThresholdByLevel(config, level);
        warning.setThresholdValue(threshold);

        WarningLevel wl = WarningLevel.fromLevel(level);
        warning.setDescription(String.format("%s %s异常: 实际值%.2f, 阈值%.2f, %s",
                data.getFacilityType(), config.getParameterName(), actualValue, threshold, wl.getName()));

        FireFacility facility = fireFacilityMapper.selectById(data.getFacilityId());
        if (facility != null) {
            warning.setBuildingId(facility.getBuildingId());
            warning.setArea(facility.getArea());
        }

        warning.setStatus("active");
        warning.setTriggerTime(data.getCollectTime());
        warning.setIsEscalated(false);
        warningMapper.insert(warning);

        log.info("Warning created: code={}, level={}, type={}", warning.getWarningCode(), level, data.getFacilityType());
        return warning;
    }

    private Double getThresholdByLevel(ThresholdConfig config, int level) {
        switch (level) {
            case 1: return config.getLevel1Threshold();
            case 2: return config.getLevel2Threshold();
            case 3: return config.getLevel3Threshold();
            case 4: return config.getLevel4Threshold();
            default: return null;
        }
    }

    public void checkAndEscalateTimeoutWarnings() {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(responseTimeoutMinutes);
        List<Warning> activeWarnings = warningMapper.selectList(
                new LambdaQueryWrapper<Warning>()
                        .eq(Warning::getStatus, "active")
                        .eq(Warning::getIsEscalated, false)
                        .lt(Warning::getTriggerTime, timeoutThreshold));

        for (Warning warning : activeWarnings) {
            warning.setIsEscalated(true);
            warning.setEscalatedTime(LocalDateTime.now());
            warning.setEscalateReason(String.format("预警响应超时%d分钟未处理", responseTimeoutMinutes));
            warning.setStatus("escalated");
            warningMapper.updateById(warning);

            notificationService.sendEscalationNotification(warning.getId(), warning.getEscalateReason(), warning.getBuildingId());

            workOrderService.escalateWorkOrder(findWorkOrderByWarningId(warning.getId()),
                    warning.getEscalateReason());

            log.warn("Warning escalated: code={}, reason={}", warning.getWarningCode(), warning.getEscalateReason());
        }
    }

    private Long findWorkOrderByWarningId(Long warningId) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getWarningId, warningId)
                .eq(WorkOrder::getDeleted, 0)
                .last("LIMIT 1");
        WorkOrder order = workOrderMapper.selectList(wrapper).stream().findFirst().orElse(null);
        return order != null ? order.getId() : null;
    }

    public void acknowledgeWarning(Long warningId) {
        Warning warning = warningMapper.selectById(warningId);
        if (warning != null && "active".equals(warning.getStatus())) {
            warning.setStatus("acknowledged");
            warning.setAcknowledgedTime(LocalDateTime.now());
            warningMapper.updateById(warning);
        }
    }

    public void resolveWarning(Long warningId) {
        Warning warning = warningMapper.selectById(warningId);
        if (warning != null) {
            warning.setStatus("resolved");
            warning.setResolvedTime(LocalDateTime.now());
            warningMapper.updateById(warning);
        }
    }

    private String generateWarningCode() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int seq = WARNING_SEQ.incrementAndGet() % 10000;
        return String.format("WRN-%s-%04d", datePart, seq);
    }

    public long countByLevelAndArea(Integer level, String area) {
        LambdaQueryWrapper<Warning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Warning::getDeleted, 0);
        if (level != null) wrapper.eq(Warning::getWarningLevel, level);
        if (area != null) wrapper.eq(Warning::getArea, area);
        return warningMapper.selectCount(wrapper);
    }
}
