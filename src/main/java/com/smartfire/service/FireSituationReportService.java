package com.smartfire.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.*;
import com.smartfire.mapper.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class FireSituationReportService {

    @Resource
    private WarningMapper warningMapper;

    @Resource
    private WorkOrderMapper workOrderMapper;

    @Resource
    private FireLaneViolationMapper violationMapper;

    @Resource
    private InspectionTaskMapper inspectionTaskMapper;

    @Resource
    private ElectronicTagMapper electronicTagMapper;

    @Resource
    private FireSituationReportMapper reportMapper;

    public FireSituationReport generateDailyReport(String dateStr) {
        LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : LocalDate.now().minusDays(1);
        String reportDate = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        FireSituationReport report = new FireSituationReport();
        report.setReportDate(reportDate);

        int totalWarnings = countWarnings(null, dayStart, dayEnd);
        report.setTotalWarnings(totalWarnings);
        report.setLevel1Warnings(countWarnings(1, dayStart, dayEnd));
        report.setLevel2Warnings(countWarnings(2, dayStart, dayEnd));
        report.setLevel3Warnings(countWarnings(3, dayStart, dayEnd));
        report.setLevel4Warnings(countWarnings(4, dayStart, dayEnd));

        long totalEquipment = electronicTagMapper.selectCount(
                new LambdaQueryWrapper<ElectronicTag>().eq(ElectronicTag::getDeleted, 0));
        long abnormalEquipment = electronicTagMapper.selectCount(
                new LambdaQueryWrapper<ElectronicTag>().eq(ElectronicTag::getIsAbnormal, true).eq(ElectronicTag::getDeleted, 0));
        report.setEquipmentIntactRate(totalEquipment > 0 ? (double)(totalEquipment - abnormalEquipment) / totalEquipment * 100 : 100.0);

        long totalInspections = inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getDeleted, 0)
                        .ge(InspectionTask::getScheduledDate, date)
                        .lt(InspectionTask::getScheduledDate, date.plusDays(1)));
        long completedInspections = inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getDeleted, 0)
                        .eq(InspectionTask::getStatus, "completed")
                        .ge(InspectionTask::getScheduledDate, date)
                        .lt(InspectionTask::getScheduledDate, date.plusDays(1)));
        report.setInspectionCompletionRate(totalInspections > 0 ? (double) completedInspections / totalInspections * 100 : 0.0);
        report.setTotalInspections((int) totalInspections);

        long qualifiedInspections = inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getDeleted, 0)
                        .eq(InspectionTask::getIsQualified, true)
                        .ge(InspectionTask::getScheduledDate, date)
                        .lt(InspectionTask::getScheduledDate, date.plusDays(1)));
        long unqualifiedInspections = inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getDeleted, 0)
                        .eq(InspectionTask::getIsQualified, false)
                        .ge(InspectionTask::getScheduledDate, date)
                        .lt(InspectionTask::getScheduledDate, date.plusDays(1)));
        report.setQualifiedInspections((int) qualifiedInspections);
        report.setUnqualifiedInspections((int) unqualifiedInspections);

        long totalOrders = workOrderMapper.selectCount(
                new LambdaQueryWrapper<WorkOrder>()
                        .eq(WorkOrder::getDeleted, 0)
                        .ge(WorkOrder::getCreateTime, dayStart)
                        .lt(WorkOrder::getCreateTime, dayEnd));
        long completedOrders = workOrderMapper.selectCount(
                new LambdaQueryWrapper<WorkOrder>()
                        .eq(WorkOrder::getDeleted, 0)
                        .eq(WorkOrder::getStatus, "completed")
                        .ge(WorkOrder::getCreateTime, dayStart)
                        .lt(WorkOrder::getCreateTime, dayEnd));
        report.setTotalWorkOrders((int) totalOrders);
        report.setCompletedWorkOrders((int) completedOrders);
        report.setPendingWorkOrders((int)(totalOrders - completedOrders));
        report.setRectificationTimelinessRate(totalOrders > 0 ? (double) completedOrders / totalOrders * 100 : 0.0);

        report.setEscalatedWarnings((int) warningMapper.selectCount(
                new LambdaQueryWrapper<Warning>()
                        .eq(Warning::getIsEscalated, true)
                        .eq(Warning::getDeleted, 0)
                        .ge(Warning::getTriggerTime, dayStart)
                        .lt(Warning::getTriggerTime, dayEnd)));

        report.setLaneViolations((int) violationMapper.selectCount(
                new LambdaQueryWrapper<FireLaneViolation>()
                        .eq(FireLaneViolation::getDeleted, 0)
                        .ge(FireLaneViolation::getViolationTime, dayStart)
                        .lt(FireLaneViolation::getViolationTime, dayEnd)));

        report.setEnforcedViolations((int) violationMapper.selectCount(
                new LambdaQueryWrapper<FireLaneViolation>()
                        .eq(FireLaneViolation::getEnforced, true)
                        .eq(FireLaneViolation::getDeleted, 0)
                        .ge(FireLaneViolation::getViolationTime, dayStart)
                        .lt(FireLaneViolation::getViolationTime, dayEnd)));

        reportMapper.insert(report);
        log.info("Daily fire situation report generated: date={}, warnings={}, orders={}",
                reportDate, totalWarnings, totalOrders);
        return report;
    }

    private int countWarnings(Integer level, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Warning> wrapper = new LambdaQueryWrapper<Warning>()
                .eq(Warning::getDeleted, 0)
                .ge(Warning::getTriggerTime, start)
                .lt(Warning::getTriggerTime, end);
        if (level != null) wrapper.eq(Warning::getWarningLevel, level);
        return (int) warningMapper.selectCount(wrapper);
    }

    public List<FireSituationReport> getReports(String startDate, String endDate, String area) {
        LambdaQueryWrapper<FireSituationReport> wrapper = new LambdaQueryWrapper<FireSituationReport>()
                .eq(FireSituationReport::getDeleted, 0);
        if (startDate != null) wrapper.ge(FireSituationReport::getReportDate, startDate);
        if (endDate != null) wrapper.le(FireSituationReport::getReportDate, endDate);
        if (area != null) wrapper.eq(FireSituationReport::getArea, area);
        wrapper.orderByDesc(FireSituationReport::getReportDate);
        return reportMapper.selectList(wrapper);
    }

    public void exportToExcel(String startDate, String endDate, String area, OutputStream outputStream) {
        List<FireSituationReport> reports = getReports(startDate, endDate, area);
        List<ReportExcelRow> rows = new ArrayList<>();
        for (FireSituationReport r : reports) {
            ReportExcelRow row = new ReportExcelRow();
            row.setReportDate(r.getReportDate());
            row.setArea(r.getArea());
            row.setTotalWarnings(r.getTotalWarnings());
            row.setLevel1Warnings(r.getLevel1Warnings());
            row.setLevel2Warnings(r.getLevel2Warnings());
            row.setLevel3Warnings(r.getLevel3Warnings());
            row.setLevel4Warnings(r.getLevel4Warnings());
            row.setEquipmentIntactRate(r.getEquipmentIntactRate());
            row.setInspectionCompletionRate(r.getInspectionCompletionRate());
            row.setRectificationTimelinessRate(r.getRectificationTimelinessRate());
            row.setTotalWorkOrders(r.getTotalWorkOrders());
            row.setCompletedWorkOrders(r.getCompletedWorkOrders());
            row.setPendingWorkOrders(r.getPendingWorkOrders());
            row.setLaneViolations(r.getLaneViolations());
            row.setEnforcedViolations(r.getEnforcedViolations());
            rows.add(row);
        }
        EasyExcel.write(outputStream, ReportExcelRow.class)
                .sheet("消防态势报告")
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .doWrite(rows);
        log.info("Fire situation report exported: {} rows", rows.size());
    }

    @Data
    public static class ReportExcelRow {
        @com.alibaba.excel.annotation.ExcelProperty("报告日期")
        private String reportDate;
        @com.alibaba.excel.annotation.ExcelProperty("区域")
        private String area;
        @com.alibaba.excel.annotation.ExcelProperty("预警总数")
        private Integer totalWarnings;
        @com.alibaba.excel.annotation.ExcelProperty("蓝色预警")
        private Integer level1Warnings;
        @com.alibaba.excel.annotation.ExcelProperty("黄色预警")
        private Integer level2Warnings;
        @com.alibaba.excel.annotation.ExcelProperty("橙色预警")
        private Integer level3Warnings;
        @com.alibaba.excel.annotation.ExcelProperty("红色预警")
        private Integer level4Warnings;
        @com.alibaba.excel.annotation.ExcelProperty("设备完好率(%)")
        private Double equipmentIntactRate;
        @com.alibaba.excel.annotation.ExcelProperty("巡检完成率(%)")
        private Double inspectionCompletionRate;
        @com.alibaba.excel.annotation.ExcelProperty("整改及时率(%)")
        private Double rectificationTimelinessRate;
        @com.alibaba.excel.annotation.ExcelProperty("工单总数")
        private Integer totalWorkOrders;
        @com.alibaba.excel.annotation.ExcelProperty("已完成工单")
        private Integer completedWorkOrders;
        @com.alibaba.excel.annotation.ExcelProperty("待处理工单")
        private Integer pendingWorkOrders;
        @com.alibaba.excel.annotation.ExcelProperty("通道违停数")
        private Integer laneViolations;
        @com.alibaba.excel.annotation.ExcelProperty("上报执法数")
        private Integer enforcedViolations;
    }
}
