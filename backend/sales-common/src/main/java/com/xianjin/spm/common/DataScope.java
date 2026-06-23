package com.xianjin.spm.common;

/**
 * 数据权限范围。
 */
public enum DataScope {
    SELF,
    OFFICE,
    DIVISION,
    MARKETING,
    ALL,
    CUSTOM;

    public static DataScope from(String value) {
        if (value == null || value.isBlank()) {
            return SELF;
        }
        try {
            return DataScope.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return SELF;
        }
    }
}
