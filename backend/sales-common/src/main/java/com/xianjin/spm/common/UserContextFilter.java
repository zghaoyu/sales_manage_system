package com.xianjin.spm.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 从 gateway 透传的 X-User-Id 解析当前操作人，写入 UserContext。
 *
 * <p>WHY: 写操作经 MyBatis-Plus 自动填充 create_by/update_by 时统一从这里取用户 ID，
 * 非法或缺失的用户 ID 保持 0，不阻断请求。</p>
 */
@Component
public class UserContextFilter extends OncePerRequestFilter {
    public static final String USER_ID_HEADER = "X-User-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String userId = request.getHeader(USER_ID_HEADER);
        if (userId != null && !userId.isBlank()) {
            try {
                UserContext.setUserId(Long.valueOf(userId.trim()));
            } catch (NumberFormatException ignored) {
                // 非法用户 ID 不写入，保持 0。
            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
