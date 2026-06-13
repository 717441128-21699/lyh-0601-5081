package com.smartfire.controller;

import com.smartfire.common.Result;
import com.smartfire.entity.FacilityData;
import com.smartfire.entity.FireFacility;
import com.smartfire.mapper.FireFacilityMapper;
import com.smartfire.service.FacilityDataService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/facility")
public class FacilityDataController {

    @Resource
    private FacilityDataService facilityDataService;

    @Resource
    private FireFacilityMapper fireFacilityMapper;

    @PostMapping("/data/collect")
    public Result<FacilityData> collectData(@RequestBody FacilityData data) {
        return Result.ok(facilityDataService.collectData(data));
    }

    @PostMapping("/data/batch")
    public Result<String> batchCollectData(@RequestBody List<FacilityData> dataList) {
        facilityDataService.batchCollectData(dataList);
        return Result.ok("Batch data collected successfully");
    }

    @GetMapping("/data/{facilityId}/latest")
    public Result<FacilityData> getLatestData(@PathVariable Long facilityId) {
        return Result.ok(facilityDataService.getLatestData(facilityId));
    }

    @GetMapping("/data/{facilityId}/recent")
    public Result<List<FacilityData>> getRecentData(
            @PathVariable Long facilityId,
            @RequestParam(defaultValue = "24") int hours) {
        return Result.ok(facilityDataService.getRecentData(facilityId, hours));
    }

    @GetMapping("/list")
    public Result<List<FireFacility>> listFacilities(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String facilityType) {
        return Result.ok(fireFacilityMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FireFacility>()
                        .eq(buildingId != null, FireFacility::getBuildingId, buildingId)
                        .eq(facilityType != null, FireFacility::getFacilityType, facilityType)
                        .eq(FireFacility::getDeleted, 0)));
    }
}
