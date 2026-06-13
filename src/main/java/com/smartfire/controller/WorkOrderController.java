package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartfire.common.Result;
import com.smartfire.entity.WorkOrder;
import com.smartfire.mapper.WorkOrderMapper;
import com.smartfire.service.WorkOrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/work-order")
public class WorkOrderController {

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private WorkOrderService workOrderService;

    @GetMapping("/list")
    public Result<Page<WorkOrder>> listWorkOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String area) {
        Page<WorkOrder> pageResult = new Page<>(page, size);
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getDeleted, 0)
                .eq(status != null, WorkOrder::getStatus, status)
                .eq(orderType != null, WorkOrder::getOrderType, orderType)
                .eq(area != null, WorkOrder::getArea, area)
                .orderByDesc(WorkOrder::getCreateTime);
        return Result.ok(workOrderMapper.selectPage(pageResult, wrapper));
    }

    @GetMapping("/{id}")
    public Result<WorkOrder> getWorkOrder(@PathVariable Long id) {
        return Result.ok(workOrderMapper.selectById(id));
    }

    @PutMapping("/{id}/complete")
    public Result<String> completeWorkOrder(
            @PathVariable Long id,
            @RequestParam String result) {
        workOrderService.completeWorkOrder(id, result);
        return Result.ok("Work order completed");
    }

    @PutMapping("/{id}/escalate")
    public Result<String> escalateWorkOrder(
            @PathVariable Long id,
            @RequestParam String reason) {
        workOrderService.escalateWorkOrder(id, reason);
        return Result.ok("Work order escalated");
    }

    @GetMapping("/stats")
    public Result<Object> getWorkOrderStats(
            @RequestParam(required = false) String area) {
        long pending = workOrderService.countByStatusAndArea("pending", area);
        long assigned = workOrderService.countByStatusAndArea("assigned", area);
        long processing = workOrderService.countByStatusAndArea("processing", area);
        long completed = workOrderService.countByStatusAndArea("completed", area);
        long escalated = workOrderService.countByStatusAndArea("escalated", area);
        java.util.Map<String, Long> stats = new java.util.LinkedHashMap<>();
        stats.put("pending", pending);
        stats.put("assigned", assigned);
        stats.put("processing", processing);
        stats.put("completed", completed);
        stats.put("escalated", escalated);
        return Result.ok(stats);
    }
}
