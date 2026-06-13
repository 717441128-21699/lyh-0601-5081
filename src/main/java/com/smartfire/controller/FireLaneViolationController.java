package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartfire.common.Result;
import com.smartfire.entity.FireLaneViolation;
import com.smartfire.mapper.FireLaneViolationMapper;
import com.smartfire.service.FireLaneViolationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/lane-violation")
public class FireLaneViolationController {

    @Resource
    private FireLaneViolationMapper violationMapper;

    @Resource
    private FireLaneViolationService laneViolationService;

    @PostMapping("/report")
    public Result<FireLaneViolation> reportViolation(@RequestBody FireLaneViolation violation) {
        return Result.ok(laneViolationService.reportViolation(violation));
    }

    @GetMapping("/list")
    public Result<Page<FireLaneViolation>> listViolations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String plateNumber) {
        Page<FireLaneViolation> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<FireLaneViolation> wrapper = new LambdaQueryWrapper<FireLaneViolation>()
                .eq(FireLaneViolation::getDeleted, 0)
                .eq(status != null, FireLaneViolation::getStatus, status)
                .like(plateNumber != null, FireLaneViolation::getPlateNumber, plateNumber)
                .orderByDesc(FireLaneViolation::getViolationTime);
        return Result.ok(violationMapper.selectPage(pageResult, wrapper));
    }

    @PutMapping("/{id}/vehicle-removed")
    public Result<String> markVehicleRemoved(@PathVariable Long id) {
        laneViolationService.markVehicleRemoved(id);
        return Result.ok("Vehicle marked as removed");
    }

    @PostMapping("/check-timeout")
    public Result<String> checkTimeout() {
        laneViolationService.checkTimeoutViolations();
        return Result.ok("Timeout check completed");
    }
}
