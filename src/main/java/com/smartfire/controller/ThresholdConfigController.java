package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.Result;
import com.smartfire.entity.ThresholdConfig;
import com.smartfire.mapper.ThresholdConfigMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/threshold")
public class ThresholdConfigController {

    @Resource
    private ThresholdConfigMapper thresholdConfigMapper;

    @GetMapping("/list")
    public Result<List<ThresholdConfig>> listConfigs(
            @RequestParam(required = false) String facilityType) {
        LambdaQueryWrapper<ThresholdConfig> wrapper = new LambdaQueryWrapper<>();
        if (facilityType != null) wrapper.eq(ThresholdConfig::getFacilityType, facilityType);
        return Result.ok(thresholdConfigMapper.selectList(wrapper));
    }

    @PostMapping
    public Result<String> addConfig(@RequestBody ThresholdConfig config) {
        thresholdConfigMapper.insert(config);
        return Result.ok("Threshold config added");
    }

    @PutMapping
    public Result<String> updateConfig(@RequestBody ThresholdConfig config) {
        thresholdConfigMapper.updateById(config);
        return Result.ok("Threshold config updated");
    }

    @PutMapping("/{id}/toggle")
    public Result<String> toggleConfig(@PathVariable Long id) {
        ThresholdConfig config = thresholdConfigMapper.selectById(id);
        if (config != null) {
            config.setEnabled(!config.getEnabled());
            thresholdConfigMapper.updateById(config);
        }
        return Result.ok("Threshold config toggled");
    }
}
