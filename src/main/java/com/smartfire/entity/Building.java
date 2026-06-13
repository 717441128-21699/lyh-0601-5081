package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("building")
public class Building {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String buildingCode;
    private String buildingName;
    private String address;
    private String area;
    private Double longitude;
    private Double latitude;
    private Integer floors;
    private String propertyManager;
    private String propertyPhone;
    private Boolean isKeyUnit;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
