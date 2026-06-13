package com.smartfire.scheduler;

import com.smartfire.service.FireLaneViolationService;
import com.smartfire.service.FireSituationReportService;
import com.smartfire.service.InspectionService;
import com.smartfire.service.WarningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class FireSystemScheduler {

    @Resource
    private WarningService warningService;

    @Resource
    private FireLaneViolationService laneViolationService;

    @Resource
    private InspectionService inspectionService;

    @Resource
    private FireSituationReportService reportService;

    @Scheduled(fixedRate = 60000)
    public void checkWarningTimeout() {
        log.debug("Checking warning timeout...");
        warningService.checkAndEscalateTimeoutWarnings();
    }

    @Scheduled(fixedRate = 60000)
    public void checkLaneViolationTimeout() {
        log.debug("Checking lane violation timeout...");
        laneViolationService.checkTimeoutViolations();
    }

    @Scheduled(cron = "${fire.inspection.auto-generate-cron:0 0 0 ? * MON}")
    public void generateWeeklyInspectionTasks() {
        log.info("Generating weekly inspection tasks...");
        inspectionService.generateWeeklyTasks();
    }

    @Scheduled(cron = "${fire.report.daily-generate-cron:0 0 0 * * ?}")
    public void generateDailyReport() {
        log.info("Generating daily fire situation report...");
        reportService.generateDailyReport(null);
    }
}
