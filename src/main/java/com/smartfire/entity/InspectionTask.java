package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task")
public class InspectionTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskCode;
    private Long buildingId;
    private String buildingName;
    private String area;
    private Long facilityId;
    private String facilityType;
    private Long inspectorId;
    private String inspectorName;
    private LocalDateTime scheduledDate;
    private String status;
    private LocalDateTime completedTime;
    private String result;
    private Boolean isQualified;
    private String unqualifiedItems;
    private Long rectificationOrderId;
    private LocalDateTime deadline;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
