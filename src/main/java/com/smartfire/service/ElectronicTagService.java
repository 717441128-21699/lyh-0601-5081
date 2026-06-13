package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.ElectronicTag;
import com.smartfire.mapper.ElectronicTagMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ElectronicTagService {

    @Resource
    private ElectronicTagMapper electronicTagMapper;

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private NotificationService notificationService;

    public ElectronicTag syncTagData(ElectronicTag tagData) {
        ElectronicTag existing = electronicTagMapper.selectOne(
                new LambdaQueryWrapper<ElectronicTag>()
                        .eq(ElectronicTag::getTagCode, tagData.getTagCode())
                        .eq(ElectronicTag::getDeleted, 0));

        if (existing != null) {
            existing.setPressure(tagData.getPressure());
            existing.setLastMaintenanceDate(tagData.getLastMaintenanceDate());
            existing.setNextMaintenanceDate(tagData.getNextMaintenanceDate());
            existing.setExpiryDate(tagData.getExpiryDate());
            checkAbnormal(existing);
            electronicTagMapper.updateById(existing);
            log.info("Electronic tag synced: code={}", tagData.getTagCode());
            return existing;
        } else {
            checkAbnormal(tagData);
            electronicTagMapper.insert(tagData);
            log.info("New electronic tag registered: code={}", tagData.getTagCode());
            return tagData;
        }
    }

    public void batchSyncTagData(List<ElectronicTag> tags) {
        for (ElectronicTag tag : tags) {
            syncTagData(tag);
        }
    }

    private void checkAbnormal(ElectronicTag tag) {
        boolean wasAbnormal = tag.getIsAbnormal() != null && tag.getIsAbnormal();
        tag.setIsAbnormal(false);
        tag.setAbnormalType(null);

        if (tag.getPressure() != null && tag.getPressureThreshold() != null
                && tag.getPressure() < tag.getPressureThreshold()) {
            tag.setIsAbnormal(true);
            tag.setAbnormalType("pressure");
            tag.setStatus("abnormal");
            if (!wasAbnormal) {
                workOrderService.createMaintenanceWorkOrder(tag, "pressure");
                notificationService.sendNotification("equipment_abnormal", tag.getId(),
                        "maintenance", tag.getMaintenanceUnitId(), tag.getMaintenanceUnitName(),
                        "设备压力异常", String.format("%s 压力异常: %.2f < %.2f",
                                tag.getFacilityName(), tag.getPressure(), tag.getPressureThreshold()));
            }
            return;
        }

        if (tag.getExpiryDate() != null && tag.getExpiryDate().isBefore(LocalDate.now())) {
            tag.setIsAbnormal(true);
            tag.setAbnormalType("expiry");
            tag.setStatus("expired");
            if (!wasAbnormal) {
                workOrderService.createMaintenanceWorkOrder(tag, "expiry");
                notificationService.sendNotification("equipment_expired", tag.getId(),
                        "maintenance", tag.getMaintenanceUnitId(), tag.getMaintenanceUnitName(),
                        "设备已过期", String.format("%s 已超过有效期: %s",
                                tag.getFacilityName(), tag.getExpiryDate().toString()));
            }
            return;
        }

        if (tag.getNextMaintenanceDate() != null
                && tag.getNextMaintenanceDate().isBefore(LocalDateTime.now())) {
            tag.setIsAbnormal(true);
            tag.setAbnormalType("overdue_maintenance");
            tag.setStatus("overdue_maintenance");
            if (!wasAbnormal) {
                workOrderService.createMaintenanceWorkOrder(tag, "overdue_maintenance");
            }
            return;
        }

        if (wasAbnormal) {
            tag.setStatus("normal");
        }
    }

    public List<ElectronicTag> getAbnormalTags() {
        return electronicTagMapper.selectList(
                new LambdaQueryWrapper<ElectronicTag>()
                        .eq(ElectronicTag::getIsAbnormal, true)
                        .eq(ElectronicTag::getDeleted, 0));
    }

    public List<ElectronicTag> getTagsByBuilding(Long buildingId) {
        return electronicTagMapper.selectList(
                new LambdaQueryWrapper<ElectronicTag>()
                        .eq(ElectronicTag::getBuildingId, buildingId)
                        .eq(ElectronicTag::getDeleted, 0));
    }

    public long countByArea(String area) {
        return electronicTagMapper.selectCount(
                new LambdaQueryWrapper<ElectronicTag>()
                        .eq(ElectronicTag::getArea, area)
                        .eq(ElectronicTag::getDeleted, 0));
    }

    public long countAbnormalByArea(String area) {
        LambdaQueryWrapper<ElectronicTag> wrapper = new LambdaQueryWrapper<ElectronicTag>()
                .eq(ElectronicTag::getIsAbnormal, true)
                .eq(ElectronicTag::getDeleted, 0);
        if (area != null) wrapper.eq(ElectronicTag::getArea, area);
        return electronicTagMapper.selectCount(wrapper);
    }
}
