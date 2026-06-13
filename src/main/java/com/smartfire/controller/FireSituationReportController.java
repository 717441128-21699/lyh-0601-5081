package com.smartfire.controller;

import com.smartfire.common.Result;
import com.smartfire.entity.FireSituationReport;
import com.smartfire.service.FireSituationReportService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/api/report")
public class FireSituationReportController {

    @Resource
    private FireSituationReportService reportService;

    @PostMapping("/generate")
    public Result<FireSituationReport> generateReport(
            @RequestParam(required = false) String date) {
        return Result.ok(reportService.generateDailyReport(date));
    }

    @GetMapping("/list")
    public Result<List<FireSituationReport>> listReports(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String area) {
        return Result.ok(reportService.getReports(startDate, endDate, area));
    }

    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String area,
            HttpServletResponse response) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("消防态势报告_" + (startDate != null ? startDate : "all"), "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        reportService.exportToExcel(startDate, endDate, area, response.getOutputStream());
    }
}
