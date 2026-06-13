package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("electronic_tag")
public class ElectronicTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tagCode;
    private Long facilityId;
    private String facilityType;
    private String facilityName;
    private Long buildingId;
    private String location;
    private String area;
    private Double pressure;
    private Double pressureThreshold;
    private LocalDateTime expiryDate;
    private LocalDateTime lastMaintenanceDate;
    private LocalDateTime nextMaintenanceDate;
    private Long maintenanceUnitId;
    private String maintenanceUnitName;
    private String status;
    private Boolean isAbnormal;
    private String abnormalType;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
