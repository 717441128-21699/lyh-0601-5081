package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartfire.common.Result;
import com.smartfire.entity.InspectionTask;
import com.smartfire.mapper.InspectionTaskMapper;
import com.smartfire.service.InspectionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/inspection")
public class InspectionController {

    @Resource
    private InspectionTaskMapper inspectionTaskMapper;

    @Resource
    private InspectionService inspectionService;

    @PostMapping("/generate-weekly")
    public Result<List<InspectionTask>> generateWeeklyTasks() {
        return Result.ok(inspectionService.generateWeeklyTasks());
    }

    @GetMapping("/list")
    public Result<Page<InspectionTask>> listTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long inspectorId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduledDate) {
        Page<InspectionTask> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<InspectionTask> wrapper = new LambdaQueryWrapper<InspectionTask>()
                .eq(InspectionTask::getDeleted, 0)
                .eq(status != null, InspectionTask::getStatus, status)
                .eq(inspectorId != null, InspectionTask::getInspectorId, inspectorId)
                .eq(scheduledDate != null, InspectionTask::getScheduledDate, scheduledDate)
                .orderByDesc(InspectionTask::getScheduledDate);
        return Result.ok(inspectionTaskMapper.selectPage(pageResult, wrapper));
    }

    @PutMapping("/{id}/assign")
    public Result<String> assignTask(
            @PathVariable Long id,
            @RequestParam Long inspectorId,
            @RequestParam String inspectorName) {
        inspectionService.assignTask(id, inspectorId, inspectorName);
        return Result.ok("Task assigned");
    }

    @PutMapping("/{id}/submit")
    public Result<String> submitResult(
            @PathVariable Long id,
            @RequestParam String result,
            @RequestParam Boolean isQualified,
            @RequestParam(required = false) String unqualifiedItems) {
        inspectionService.submitInspectionResult(id, result, isQualified, unqualifiedItems);
        return Result.ok("Inspection result submitted");
    }

    @GetMapping("/by-inspector/{inspectorId}")
    public Result<List<InspectionTask>> getTasksByInspector(@PathVariable Long inspectorId) {
        return Result.ok(inspectionService.getTasksByInspector(inspectorId));
    }

    @GetMapping("/by-date")
    public Result<List<InspectionTask>> getTasksByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.ok(inspectionService.getTasksByDate(date));
    }
}
