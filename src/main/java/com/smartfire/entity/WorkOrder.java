package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderCode;
    private String orderType;
    private Long warningId;
    private Long facilityId;
    private Long buildingId;
    private String title;
    private String description;
    private Integer priority;
    private String status;
    private Long assignedStationId;
    private Long assignedUserId;
    private String assignedUserName;
    private LocalDateTime assignedTime;
    private LocalDateTime deadline;
    private LocalDateTime completedTime;
    private String result;
    private Double longitude;
    private Double latitude;
    private String area;
    private Long maintenanceUnitId;
    private String maintenanceUnitName;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
