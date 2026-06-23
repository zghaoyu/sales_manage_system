package com.xianjin.spm.gateway.filter;

import com.xianjin.spm.common.JwtTokenCodec;
import com.xianjin.spm.gateway.config.GatewayAuthProperties;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AuthGlobalFilter 单元测试，锁定 JWT 鉴权和用户上下文透传。
 */
class AuthGlobalFilterTest {
    private static final String SECRET = "test-jwt-secret";

    private final GatewayAuthProperties authProperties = new GatewayAuthProperties();
    private final AuthGlobalFilter filter = new AuthGlobalFilter(authProperties, SECRET);

    @Test
    void whitelistRequestShouldPassWithoutToken() {
        authProperties.setWhitelist(List.of("/api/v1/auth/sms/**"));
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/auth/sms/login").build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Trace-Id")).isNotBlank();
    }

    @Test
    void feishuCallbackWhitelistShouldPassWithoutToken() {
        authProperties.setWhitelist(List.of("/api/v1/auth/feishu/callback"));
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/auth/feishu/callback").build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Trace-Id")).isNotBlank();
    }

    @Test
    void divisionDirectorRequestShouldRequireConfiguredPermission() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("GET", "/api/v1/division-director/h5-dashboard",
                "api:division-director:h5-dashboard")));
        String token = JwtTokenCodec.createAccessToken(10L, "ROLE_DIVISION_DIRECTOR",
                "api:division-director:h5-dashboard", "DIVISION", 10L, 0L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/division-director/h5-dashboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Data-Scope")).isEqualTo("DIVISION");
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Division-Id")).isEqualTo("10");
    }

    @Test
    void protectedRequestWithoutTokenShouldReturn401() {
        authProperties.setWhitelist(List.of());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-plan/my").build());

        filter.filter(exchange, ignored -> Mono.error(new AssertionError("chain should not run"))).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void optionsPreflightShouldPassWithoutToken() {
        authProperties.setWhitelist(List.of());
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.OPTIONS, "/api/v1/auth/sms/login")
                        .header("Origin", "http://127.0.0.1:5188")
                        .header("Access-Control-Request-Method", "POST")
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Trace-Id")).isNotBlank();
    }

    @Test
    void protectedRequestWithValidJwtShouldPassUserContext() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("GET", "/api/v1/work-plan/my-list", "api:process:work-plan-my-list")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES,ROLE_MANAGER",
                "api:process:work-plan-my-list", "OFFICE", 10L, 100L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-plan/my-list")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("6");
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-User-Role-Codes"))
                .isEqualTo("ROLE_SALES,ROLE_MANAGER");
        assertThat(capturedExchange.get().getRequest().getHeaders().containsKey("X-Api-Permissions")).isFalse();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Data-Scope")).isEqualTo("OFFICE");
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Division-Id")).isEqualTo("10");
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Office-Id")).isEqualTo("100");
    }

    @Test
    void protectedRequestWithoutPermissionRuleShouldReturn403() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("GET", "/api/v1/work-plan/my-list", "api:process:work-plan-my-list")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES", "api:process:work-plan-my-list",
                "SELF", 10L, 100L, "", SECRET, 7200);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-plan/not-registered")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, ignored -> Mono.error(new AssertionError("chain should not run"))).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void authenticatedUserShouldReadOwnContextWithoutAssignedRole() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of());
        String token = JwtTokenCodec.createAccessToken(231L, "", "",
                "SELF", 0L, 0L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/auth/current-user")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-User-Id")).isEqualTo("231");
    }

    @Test
    void protectedWriteRequestWithoutRequiredPermissionShouldReturn403() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("POST", "/api/v1/work-plan/save", "api:process:work-plan-save")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES", "api:process:work-plan-my-list",
                "SELF", 10L, 100L, "", SECRET, 7200);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/work-plan/save")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, ignored -> Mono.error(new AssertionError("chain should not run"))).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void protectedWriteRequestWithRequiredPermissionShouldPass() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("POST", "/api/v1/work-plan/save", "api:process:work-plan-save")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES", "api:process:work-plan-save",
                "SELF", 10L, 100L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/work-plan/save")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().containsKey("X-Api-Permissions")).isFalse();
    }

    @Test
    void roleAuthorizationRequestWithRequiredPermissionShouldPass() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(
                rule("POST", "/api/v1/role/assign-menus", "api:system:role-assign-menus")));
        String token = JwtTokenCodec.createAccessToken(1L, "ROLE_SALES_MANAGEMENT",
                "api:system:role-assign-menus", "ALL", 0L, 0L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/role/assign-menus")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Data-Scope")).isEqualTo("ALL");
    }

    @Test
    void aiRequestShouldForwardApiPermissionsForToolAuthorization() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("POST", "/api/v1/ai/tools/invoke", "api:ai:tool-invoke")));
        String token = JwtTokenCodec.createAccessToken(1L, "ROLE_ADMIN",
                "api:ai:tool-invoke,api:target:monthly-my", "ALL", 0L, 0L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/v1/ai/tools/invoke")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().getFirst("X-Api-Permissions"))
                .isEqualTo("api:ai:tool-invoke,api:target:monthly-my");
    }

    @Test
    void spoofedUserContextHeadersShouldBeReplacedByTokenClaims() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("GET", "/api/v1/work-result/my-list", "api:process:work-result-my-list")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES", "api:process:work-result-my-list",
                "office", 10L, 100L, "", SECRET, 7200);
        AtomicReference<ServerWebExchange> capturedExchange = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-result/my-list")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .header("X-User-Id", "999")
                        .header("X-User-Role-Codes", "ROLE_ADMIN")
                        .header("X-Api-Permissions", "api:*")
                        .header("X-Data-Scope", "ALL")
                        .header("X-Division-Id", "999")
                        .header("X-Office-Id", "999")
                        .build());

        filter.filter(exchange, captureChain(capturedExchange)).block();

        assertThat(capturedExchange.get()).isNotNull();
        assertThat(capturedExchange.get().getRequest().getHeaders().get("X-User-Id")).containsExactly("6");
        assertThat(capturedExchange.get().getRequest().getHeaders().get("X-User-Role-Codes")).containsExactly("ROLE_SALES");
        assertThat(capturedExchange.get().getRequest().getHeaders().containsKey("X-Api-Permissions")).isFalse();
        assertThat(capturedExchange.get().getRequest().getHeaders().get("X-Data-Scope")).containsExactly("OFFICE");
        assertThat(capturedExchange.get().getRequest().getHeaders().get("X-Division-Id")).containsExactly("10");
        assertThat(capturedExchange.get().getRequest().getHeaders().get("X-Office-Id")).containsExactly("100");
    }

    @Test
    void protectedRequestWithoutRequiredPermissionShouldReturn403() {
        authProperties.setWhitelist(List.of());
        authProperties.setPermissionRules(List.of(rule("GET", "/api/v1/work-plan/my-list", "api:process:work-plan-my-list")));
        String token = JwtTokenCodec.createAccessToken(6L, "ROLE_SALES", "api:evaluation:my-list",
                "SELF", 10L, 100L, "", SECRET, 7200);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-plan/my-list")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build());

        filter.filter(exchange, ignored -> Mono.error(new AssertionError("chain should not run"))).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void protectedRequestWithInvalidJwtShouldReturn401() {
        authProperties.setWhitelist(List.of());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/work-plan/my")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer bad-token")
                        .build());

        filter.filter(exchange, ignored -> Mono.error(new AssertionError("chain should not run"))).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private GatewayFilterChain captureChain(AtomicReference<ServerWebExchange> capturedExchange) {
        return filteredExchange -> {
            capturedExchange.set(filteredExchange);
            return Mono.empty();
        };
    }

    private GatewayAuthProperties.PermissionRule rule(String method, String path, String permissionCode) {
        GatewayAuthProperties.PermissionRule rule = new GatewayAuthProperties.PermissionRule();
        rule.setMethod(method);
        rule.setPath(path);
        rule.setPermissionCode(permissionCode);
        return rule;
    }
}
