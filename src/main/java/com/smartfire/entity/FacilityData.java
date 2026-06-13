package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("facility_data")
public class FacilityData {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long facilityId;
    private String facilityType;
    private Double sprinklerPressure;
    private Boolean sprinklerActive;
    private Double smokeConcentration;
    private Boolean smokeAlarmTriggered;
    private Double electricalCurrent;
    private Double electricalVoltage;
    private Double electricalTemperature;
    private Boolean electricalAlarmTriggered;
    private String rawData;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime collectTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
