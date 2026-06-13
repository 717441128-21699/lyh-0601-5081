package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fire_situation_report")
public class FireSituationReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportDate;
    private String area;
    private Integer totalWarnings;
    private Integer level1Warnings;
    private Integer level2Warnings;
    private Integer level3Warnings;
    private Integer level4Warnings;
    private Double equipmentIntactRate;
    private Double inspectionCompletionRate;
    private Double rectificationTimelinessRate;
    private Integer totalWorkOrders;
    private Integer completedWorkOrders;
    private Integer pendingWorkOrders;
    private Integer escalatedWarnings;
    private Integer laneViolations;
    private Integer enforcedViolations;
    private Integer totalInspections;
    private Integer qualifiedInspections;
    private Integer unqualifiedInspections;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
