package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartfire.common.Result;
import com.smartfire.entity.Warning;
import com.smartfire.mapper.WarningMapper;
import com.smartfire.service.WarningService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/warning")
public class WarningController {

    @Resource
    private WarningMapper warningMapper;

    @Resource
    private WarningService warningService;

    @GetMapping("/list")
    public Result<Page<Warning>> listWarnings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long buildingId) {
        Page<Warning> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<Warning> wrapper = new LambdaQueryWrapper<Warning>()
                .eq(Warning::getDeleted, 0)
                .eq(level != null, Warning::getWarningLevel, level)
                .eq(status != null, Warning::getStatus, status)
                .eq(buildingId != null, Warning::getBuildingId, buildingId)
                .orderByDesc(Warning::getTriggerTime);
        return Result.ok(warningMapper.selectPage(pageResult, wrapper));
    }

    @GetMapping("/{id}")
    public Result<Warning> getWarning(@PathVariable Long id) {
        return Result.ok(warningMapper.selectById(id));
    }

    @PutMapping("/{id}/acknowledge")
    public Result<String> acknowledgeWarning(@PathVariable Long id) {
        warningService.acknowledgeWarning(id);
        return Result.ok("Warning acknowledged");
    }

    @PutMapping("/{id}/resolve")
    public Result<String> resolveWarning(@PathVariable Long id) {
        warningService.resolveWarning(id);
        return Result.ok("Warning resolved");
    }

    @PostMapping("/check-timeout")
    public Result<String> checkTimeout() {
        warningService.checkAndEscalateTimeoutWarnings();
        return Result.ok("Timeout check completed");
    }
}
