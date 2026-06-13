package com.smartfire.common;

public enum WorkOrderType {
    EMERGENCY_RESPONSE("emergency_response", "应急处置"),
    LANE_VIOLATION("lane_violation", "消防通道违停"),
    RECTIFICATION("rectification", "整改工单"),
    EQUIPMENT_MAINTENANCE("equipment_maintenance", "设备维修更换");

    private final String code;
    private final String name;

    WorkOrderType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
