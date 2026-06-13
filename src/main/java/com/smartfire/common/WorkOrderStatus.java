package com.smartfire.common;

public enum WorkOrderStatus {
    PENDING("pending", "待处理"),
    ASSIGNED("assigned", "已分配"),
    PROCESSING("processing", "处理中"),
    COMPLETED("completed", "已完成"),
    ESCALATED("escalated", "已升级"),
    ENFORCED("enforced", "已上报执法"),
    CLOSED("closed", "已关闭");

    private final String code;
    private final String name;

    WorkOrderStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
