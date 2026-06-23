package com.xianjin.spm.common;

import java.util.Arrays;
import java.util.List;

/**
 * gateway 透传给业务服务的数据权限上下文。
 */
public record DataPermission(
        Long userId,
        DataScope scope,
        Long divisionId,
        Long officeId,
        List<Long> customUserIds
) {
    public static final String DATA_SCOPE_HEADER = "X-Data-Scope";
    public static final String DIVISION_ID_HEADER = "X-Division-Id";
    public static final String OFFICE_ID_HEADER = "X-Office-Id";
    public static final String CUSTOM_USER_IDS_HEADER = "X-Custom-User-Ids";

    public static DataPermission self(Long userId) {
        return new DataPermission(userId, DataScope.SELF, 0L, 0L, List.of());
    }

    public static DataPermission fromHeaders(
            Long userId,
            String dataScope,
            String divisionId,
            String officeId,
            String customUserIds) {
        return new DataPermission(
                userId,
                DataScope.from(dataScope),
                parseLong(divisionId),
                parseLong(officeId),
                parseLongList(customUserIds)
        );
    }

    public boolean hasCustomUsers() {
        return customUserIds != null && !customUserIds.isEmpty();
    }

    private static Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static List<Long> parseLongList(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(v -> !v.isBlank())
                .map(DataPermission::parseLong)
                .filter(v -> v > 0)
                .toList();
    }
}
