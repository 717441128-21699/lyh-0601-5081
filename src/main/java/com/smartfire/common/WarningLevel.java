package com.smartfire.common;

public enum WarningLevel {
    LEVEL_1(1, "蓝色预警", "提示性预警"),
    LEVEL_2(2, "黄色预警", "一般性预警"),
    LEVEL_3(3, "橙色预警", "较重预警"),
    LEVEL_4(4, "红色预警", "严重火警");

    private final int level;
    private final String name;
    private final String description;

    WarningLevel(int level, String name, String description) {
        this.level = level;
        this.name = name;
        this.description = description;
    }

    public int getLevel() { return level; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    public static WarningLevel fromLevel(int level) {
        for (WarningLevel wl : values()) {
            if (wl.level == level) return wl;
        }
        throw new IllegalArgumentException("Invalid warning level: " + level);
    }
}
