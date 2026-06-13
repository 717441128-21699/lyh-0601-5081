package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("fire_station")
public class FireStation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String stationCode;
    private String stationName;
    private String stationType;
    private String address;
    private String area;
    private Double longitude;
    private Double latitude;
    private Integer currentLoad;
    private Integer maxCapacity;
    private String contactPerson;
    private String contactPhone;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
