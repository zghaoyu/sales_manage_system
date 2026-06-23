package com.xianjin.spm.common;

/**
 * 当前请求操作人上下文。
 *
 * <p>WHY: MetaObjectHandler 自动填充 create_by/update_by 需要当前用户 ID；
 * gateway 鉴权后通过 X-User-Id 透传，由 UserContextFilter 写入 ThreadLocal。</p>
 */
public final class UserContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private UserContext() {
    }

    public static Long currentUserId() {
        Long userId = USER_ID.get();
        return userId == null ? 0L : userId;
    }

    static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    static void clear() {
        USER_ID.remove();
    }
}
