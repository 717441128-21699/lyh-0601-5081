package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("warning")
public class Warning {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String warningCode;
    private Long facilityId;
    private Long buildingId;
    private String area;
    private Integer warningLevel;
    private String warningType;
    private String warningSource;
    private String description;
    private Double thresholdValue;
    private Double actualValue;
    private String status;
    private LocalDateTime triggerTime;
    private LocalDateTime acknowledgedTime;
    private LocalDateTime resolvedTime;
    private Boolean isEscalated;
    private LocalDateTime escalatedTime;
    private String escalateReason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
