package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.FacilityData;
import com.smartfire.entity.FireFacility;
import com.smartfire.mapper.FacilityDataMapper;
import com.smartfire.mapper.FireFacilityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class FacilityDataService {

    @Resource
    private FacilityDataMapper facilityDataMapper;

    @Resource
    private FireFacilityMapper fireFacilityMapper;

    @Resource
    private WarningService warningService;

    public FacilityData collectData(FacilityData data) {
        if (data.getCollectTime() == null) {
            data.setCollectTime(LocalDateTime.now());
        }
        facilityDataMapper.insert(data);

        FireFacility facility = fireFacilityMapper.selectById(data.getFacilityId());
        if (facility != null) {
            updateFacilityStatus(facility, data);
        }

        warningService.evaluateAndCreateWarning(data);

        log.info("Facility data collected: facilityId={}, type={}", data.getFacilityId(), data.getFacilityType());
        return data;
    }

    public void batchCollectData(List<FacilityData> dataList) {
        for (FacilityData data : dataList) {
            collectData(data);
        }
    }

    private void updateFacilityStatus(FireFacility facility, FacilityData data) {
        boolean abnormal = false;
        String status = "normal";

        if ("sprinkler".equals(data.getFacilityType())) {
            if (data.getSprinklerPressure() != null && data.getSprinklerPressure() < 0.4) {
                abnormal = true;
                status = "abnormal";
            }
            if (data.getSprinklerActive() != null && data.getSprinklerActive()) {
                status = "alarm";
            }
        } else if ("smoke_detector".equals(data.getFacilityType())) {
            if (data.getSmokeAlarmTriggered() != null && data.getSmokeAlarmTriggered()) {
                abnormal = true;
                status = "alarm";
            }
        } else if ("electrical_monitor".equals(data.getFacilityType())) {
            if (data.getElectricalAlarmTriggered() != null && data.getElectricalAlarmTriggered()) {
                abnormal = true;
                status = "alarm";
            }
        }

        if (!"normal".equals(facility.getStatus()) && "normal".equals(status)) {
            return;
        }

        facility.setStatus(status);
        fireFacilityMapper.updateById(facility);
    }

    public List<FacilityData> getRecentData(Long facilityId, int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return facilityDataMapper.selectList(
                new LambdaQueryWrapper<FacilityData>()
                        .eq(FacilityData::getFacilityId, facilityId)
                        .ge(FacilityData::getCollectTime, since)
                        .orderByDesc(FacilityData::getCollectTime));
    }

    public FacilityData getLatestData(Long facilityId) {
        return facilityDataMapper.selectList(
                new LambdaQueryWrapper<FacilityData>()
                        .eq(FacilityData::getFacilityId, facilityId)
                        .orderByDesc(FacilityData::getCollectTime)
                        .last("LIMIT 1")).stream().findFirst().orElse(null);
    }
}
