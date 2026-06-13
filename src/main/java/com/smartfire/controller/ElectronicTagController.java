package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.Result;
import com.smartfire.entity.ElectronicTag;
import com.smartfire.mapper.ElectronicTagMapper;
import com.smartfire.service.ElectronicTagService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/electronic-tag")
public class ElectronicTagController {

    @Resource
    private ElectronicTagMapper electronicTagMapper;

    @Resource
    private ElectronicTagService electronicTagService;

    @PostMapping("/sync")
    public Result<ElectronicTag> syncTagData(@RequestBody ElectronicTag tagData) {
        return Result.ok(electronicTagService.syncTagData(tagData));
    }

    @PostMapping("/batch-sync")
    public Result<String> batchSyncTagData(@RequestBody List<ElectronicTag> tags) {
        electronicTagService.batchSyncTagData(tags);
        return Result.ok("Batch sync completed");
    }

    @GetMapping("/abnormal")
    public Result<List<ElectronicTag>> getAbnormalTags() {
        return Result.ok(electronicTagService.getAbnormalTags());
    }

    @GetMapping("/building/{buildingId}")
    public Result<List<ElectronicTag>> getTagsByBuilding(@PathVariable Long buildingId) {
        return Result.ok(electronicTagService.getTagsByBuilding(buildingId));
    }

    @GetMapping("/list")
    public Result<List<ElectronicTag>> listTags(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String facilityType,
            @RequestParam(required = false) Boolean isAbnormal) {
        LambdaQueryWrapper<ElectronicTag> wrapper = new LambdaQueryWrapper<ElectronicTag>()
                .eq(ElectronicTag::getDeleted, 0)
                .eq(area != null, ElectronicTag::getArea, area)
                .eq(facilityType != null, ElectronicTag::getFacilityType, facilityType)
                .eq(isAbnormal != null, ElectronicTag::getIsAbnormal, isAbnormal);
        return Result.ok(electronicTagMapper.selectList(wrapper));
    }
}
