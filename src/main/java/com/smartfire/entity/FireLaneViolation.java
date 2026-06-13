package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fire_lane_violation")
public class FireLaneViolation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String violationCode;
    private Long cameraId;
    private String cameraLocation;
    private String laneArea;
    private String plateNumber;
    private String vehicleType;
    private String imageUrl;
    private String videoClipUrl;
    private LocalDateTime violationTime;
    private String status;
    private Boolean ownerNotified;
    private LocalDateTime ownerNotifyTime;
    private Boolean propertyNotified;
    private LocalDateTime propertyNotifyTime;
    private Boolean enforced;
    private LocalDateTime enforceTime;
    private Long workOrderId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
