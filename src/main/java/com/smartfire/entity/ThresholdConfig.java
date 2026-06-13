package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("threshold_config")
public class ThresholdConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String facilityType;
    private String parameterName;
    private Double level1Threshold;
    private Double level2Threshold;
    private Double level3Threshold;
    private Double level4Threshold;
    private String compareMode;
    private Boolean enabled;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
