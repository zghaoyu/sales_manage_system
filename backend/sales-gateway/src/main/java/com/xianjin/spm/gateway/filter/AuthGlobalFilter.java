package com.xianjin.spm.gateway.filter;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.common.JwtTokenCodec;
import com.xianjin.spm.gateway.config.GatewayAuthProperties;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关统一鉴权过滤器。
 *
 * <p>WHY: 下游业务服务不直接解析 token，而是信任 gateway 透传的用户上下文。
 * 这样每个业务服务只需要读取 {@code X-User-Id} 和 {@code X-User-Role-Codes}。</p>
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TRACE_HEADER = "X-Trace-Id";
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String ROLE_CODES_HEADER = "X-User-Role-Codes";
    private static final String API_PERMISSIONS_HEADER = "X-Api-Permissions";

    private final GatewayAuthProperties authProperties;
    private final String jwtSecret;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public AuthGlobalFilter(
            GatewayAuthProperties authProperties,
            @Value("${auth.jwt-secret}") String jwtSecret) {
        this.authProperties = authProperties;
        this.jwtSecret = jwtSecret;
    }

    /**
     * 对非白名单请求做 token 校验，并将用户上下文透传给下游服务。
     * 边界: token 不存在、签名错误或过期时，网关直接返回 401，不再转发下游。
     *
     * @param exchange 当前网关请求上下文
     * @param chain 网关过滤器链
     * @return reactive 过滤器执行结果
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = traceId(exchange);
        String path = exchange.getRequest().getURI().getPath();
        if (HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod())) {
            return chain.filter(withTraceId(exchange, traceId));
        }
        if (isWhitelisted(path)) {
            return chain.filter(withTraceId(exchange, traceId));
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return unauthorized(exchange, traceId, "missing access token");
        }

        String token = authorization.substring(BEARER_PREFIX.length());
        try {
            JwtTokenCodec.TokenClaims claims = JwtTokenCodec.parseAccessToken(token, jwtSecret);
            if (isAuthenticatedUserContextRequest(exchange)) {
                return chain.filter(withUserContext(exchange, traceId, claims, path));
            }
            String requiredPermission = requiredPermission(exchange);
            if (requiredPermission == null) {
                return forbidden(exchange, traceId, "permission rule missing");
            }
            if (!hasPermission(claims, requiredPermission)) {
                return forbidden(exchange, traceId, "permission denied");
            }
            return chain.filter(withUserContext(exchange, traceId, claims, path));
        } catch (BusinessException ex) {
            return unauthorized(exchange, traceId, "invalid access token");
        }
    }

    /**
     * 设置过滤器顺序。
     *
     * @return 较高优先级，确保鉴权早于路由转发执行
     */
    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isWhitelisted(String path) {
        return authProperties.getWhitelist().stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private boolean isAuthenticatedUserContextRequest(ServerWebExchange exchange) {
        if (!HttpMethod.GET.equals(exchange.getRequest().getMethod())) {
            return false;
        }
        String path = exchange.getRequest().getURI().getPath();
        return "/api/v1/auth/current-user".equals(path)
                || "/api/v1/auth/permission-summary".equals(path);
    }

    private ServerWebExchange withTraceId(ServerWebExchange exchange, String traceId) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(TRACE_HEADER, traceId)
                .build();
        return exchange.mutate().request(request).build();
    }

    private ServerWebExchange withUserContext(ServerWebExchange exchange, String traceId,
                                              JwtTokenCodec.TokenClaims claims, String path) {
        // WHY: 下游服务只读请求头里的用户上下文，避免每个服务重复访问 Redis 解析 token。
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> {
                    removeUserContextHeaders(headers);
                    headers.set(TRACE_HEADER, traceId);
                    headers.set(USER_ID_HEADER, String.valueOf(claims.userId()));
                    headers.set(ROLE_CODES_HEADER, claims.roleCodes());
                    if (shouldForwardApiPermissions(path)) {
                        headers.set(API_PERMISSIONS_HEADER, claims.apiPermissions());
                    }
                    headers.set(DataPermission.DATA_SCOPE_HEADER, DataScope.from(claims.dataScope()).name());
                    headers.set(DataPermission.DIVISION_ID_HEADER, String.valueOf(claims.divisionId()));
                    headers.set(DataPermission.OFFICE_ID_HEADER, String.valueOf(claims.officeId()));
                    headers.set(DataPermission.CUSTOM_USER_IDS_HEADER, claims.customUserIds());
                }).build();
        return exchange.mutate().request(request).build();
    }

    private boolean shouldForwardApiPermissions(String path) {
        return pathMatcher.match("/api/v1/ai/**", path)
                || pathMatcher.match("/api/v1/ppt-generation/**", path);
    }

    private void removeUserContextHeaders(HttpHeaders headers) {
        headers.remove(TRACE_HEADER);
        headers.remove(USER_ID_HEADER);
        headers.remove(ROLE_CODES_HEADER);
        headers.remove(API_PERMISSIONS_HEADER);
        headers.remove(DataPermission.DATA_SCOPE_HEADER);
        headers.remove(DataPermission.DIVISION_ID_HEADER);
        headers.remove(DataPermission.OFFICE_ID_HEADER);
        headers.remove(DataPermission.CUSTOM_USER_IDS_HEADER);
    }

    private String requiredPermission(ServerWebExchange exchange) {
        String method = exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getPath();
        return authProperties.getPermissionRules().stream()
                .filter(rule -> method.equalsIgnoreCase(rule.getMethod()))
                .filter(rule -> pathMatcher.match(rule.getPath(), path))
                .map(GatewayAuthProperties.PermissionRule::getPermissionCode)
                .filter(code -> code != null && !code.isBlank())
                .findFirst()
                .orElse(null);
    }

    private boolean hasPermission(JwtTokenCodec.TokenClaims claims, String requiredPermission) {
        if (requiredPermission == null || requiredPermission.isBlank()) {
            return true;
        }
        if (csv(claims.roleCodes()).contains("ROLE_ADMIN")) {
            return true;
        }
        return csv(claims.apiPermissions()).contains(requiredPermission);
    }

    private Set<String> csv(String value) {
        if (value == null || value.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(v -> !v.isBlank())
                .collect(Collectors.toSet());
    }

    private String traceId(ServerWebExchange exchange) {
        String existingTraceId = exchange.getRequest().getHeaders().getFirst(TRACE_HEADER);
        return existingTraceId == null || existingTraceId.isBlank()
                ? UUID.randomUUID().toString().replace("-", "")
                : existingTraceId;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String traceId, String message) {
        return error(exchange, traceId, HttpStatus.UNAUTHORIZED, message);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String traceId, String message) {
        return error(exchange, traceId, HttpStatus.FORBIDDEN, message);
    }

    private Mono<Void> error(ServerWebExchange exchange, String traceId, HttpStatus status, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = ("{\"code\":" + status.value() + ",\"message\":\"" + message + "\",\"data\":null,\"traceId\":\"" + traceId + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

}
