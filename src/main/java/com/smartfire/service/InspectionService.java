package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.Building;
import com.smartfire.entity.FireFacility;
import com.smartfire.entity.InspectionTask;
import com.smartfire.mapper.BuildingMapper;
import com.smartfire.mapper.FireFacilityMapper;
import com.smartfire.mapper.InspectionTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InspectionService {

    @Resource
    private InspectionTaskMapper inspectionTaskMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Resource
    private FireFacilityMapper fireFacilityMapper;

    @Resource
    private WorkOrderService workOrderService;

    private static final AtomicInteger TASK_SEQ = new AtomicInteger(0);

    public List<InspectionTask> generateWeeklyTasks() {
        LocalDate nextMonday = LocalDate.now().plusDays(
                8 - LocalDate.now().getDayOfWeek().getValue());

        List<Building> keyUnits = buildingMapper.selectList(
                new LambdaQueryWrapper<Building>()
                        .eq(Building::getIsKeyUnit, true)
                        .eq(Building::getDeleted, 0));

        List<InspectionTask> tasks = new ArrayList<>();
        for (Building building : keyUnits) {
            List<FireFacility> facilities = fireFacilityMapper.selectList(
                    new LambdaQueryWrapper<FireFacility>()
                            .eq(FireFacility::getBuildingId, building.getId())
                            .eq(FireFacility::getDeleted, 0));

            Map<String, List<FireFacility>> grouped = facilities.stream()
                    .collect(Collectors.groupingBy(f ->
                            f.getArea() != null ? f.getArea() : "default"));

            for (Map.Entry<String, List<FireFacility>> entry : grouped.entrySet()) {
                Map<String, List<FireFacility>> byType = entry.getValue().stream()
                        .collect(Collectors.groupingBy(FireFacility::getFacilityType));

                for (Map.Entry<String, List<FireFacility>> typeEntry : byType.entrySet()) {
                    InspectionTask task = new InspectionTask();
                    task.setTaskCode(generateTaskCode());
                    task.setBuildingId(building.getId());
                    task.setBuildingName(building.getBuildingName());
                    task.setArea(entry.getKey());
                    task.setFacilityType(typeEntry.getKey());
                    task.setScheduledDate(nextMonday);
                    task.setStatus("pending");
                    task.setIsQualified(null);
                    inspectionTaskMapper.insert(task);
                    tasks.add(task);
                }
            }
        }

        log.info("Weekly inspection tasks generated: {} tasks for {} key units", tasks.size(), keyUnits.size());
        return tasks;
    }

    public InspectionTask submitInspectionResult(Long taskId, String result,
                                                   Boolean isQualified, String unqualifiedItems) {
        InspectionTask task = inspectionTaskMapper.selectById(taskId);
        if (task == null) return null;

        task.setCompletedTime(LocalDateTime.now());
        task.setResult(result);
        task.setIsQualified(isQualified);
        task.setUnqualifiedItems(unqualifiedItems);
        task.setStatus("completed");

        if (!isQualified) {
            workOrderService.createRectificationWorkOrder(task);
            log.warn("Inspection unqualified: task={}, building={}, items={}",
                    task.getTaskCode(), task.getBuildingName(), unqualifiedItems);
        }

        inspectionTaskMapper.updateById(task);
        return task;
    }

    public void assignTask(Long taskId, Long inspectorId, String inspectorName) {
        InspectionTask task = inspectionTaskMapper.selectById(taskId);
        if (task != null) {
            task.setInspectorId(inspectorId);
            task.setInspectorName(inspectorName);
            task.setStatus("assigned");
            inspectionTaskMapper.updateById(task);
        }
    }

    public List<InspectionTask> getTasksByInspector(Long inspectorId) {
        return inspectionTaskMapper.selectList(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getInspectorId, inspectorId)
                        .eq(InspectionTask::getDeleted, 0)
                        .orderByAsc(InspectionTask::getScheduledDate));
    }

    public List<InspectionTask> getTasksByDate(LocalDate date) {
        return inspectionTaskMapper.selectList(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getScheduledDate, date)
                        .eq(InspectionTask::getDeleted, 0));
    }

    private String generateTaskCode() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int seq = TASK_SEQ.incrementAndGet() % 10000;
        return String.format("INS-%s-%04d", datePart, seq);
    }

    public long countByDate(LocalDate date) {
        return inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getScheduledDate, date)
                        .eq(InspectionTask::getDeleted, 0));
    }

    public long countCompletedByDate(LocalDate date) {
        return inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getScheduledDate, date)
                        .eq(InspectionTask::getStatus, "completed")
                        .eq(InspectionTask::getDeleted, 0));
    }

    public long countQualifiedByDate(LocalDate date) {
        return inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getScheduledDate, date)
                        .eq(InspectionTask::getIsQualified, true)
                        .eq(InspectionTask::getDeleted, 0));
    }

    public long countUnqualifiedByDate(LocalDate date) {
        return inspectionTaskMapper.selectCount(
                new LambdaQueryWrapper<InspectionTask>()
                        .eq(InspectionTask::getScheduledDate, date)
                        .eq(InspectionTask::getIsQualified, false)
                        .eq(InspectionTask::getDeleted, 0));
    }
}
