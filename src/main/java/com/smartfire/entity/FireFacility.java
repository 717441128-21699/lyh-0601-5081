package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fire_facility")
public class FireFacility {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String facilityCode;
    private String facilityName;
    private String facilityType;
    private Long buildingId;
    private String location;
    private String area;
    private Double longitude;
    private Double latitude;
    private String status;
    private LocalDateTime installDate;
    private LocalDateTime lastMaintenanceDate;
    private LocalDateTime nextMaintenanceDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
