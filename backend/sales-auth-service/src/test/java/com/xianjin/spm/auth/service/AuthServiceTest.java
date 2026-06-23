package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.FeishuLoginRequest;
import com.xianjin.spm.auth.dto.LoginResponse;
import com.xianjin.spm.auth.dto.UserSummary;
import com.xianjin.spm.auth.repository.AuthUserRepository;
import com.xianjin.spm.common.AuditLogRecorder;
import com.xianjin.spm.common.JwtTokenCodec;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {
    private final AuthUserRepository userRepository = mock(AuthUserRepository.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<AuditLogRecorder> auditLogRecorder = mock(ObjectProvider.class);
    private final InMemoryStringRedisTemplate redisTemplate = new InMemoryStringRedisTemplate();
    private final TokenService tokenService = new TokenService(redisTemplate, 7200, "auth-service-test-secret");
    private final FeishuAuthClient feishuAuthClient = new MockFeishuAuthClient();
    private final SfaAuthClient sfaAuthClient = new MockSfaAuthClient();
    private final AuthService authService = new AuthService(
            userRepository, tokenService, redisTemplate, auditLogRecorder, feishuAuthClient, sfaAuthClient, 300);

    @Test
    void feishuLoginShouldResolveEmployeeNoFromCode() {
        UserSummary user = new UserSummary(6L, "SD001", "销售主任张三", "13800000006",
                100L, 10L, 100L);
        when(auditLogRecorder.getIfAvailable()).thenReturn(null);
        when(userRepository.findByEmployeeNo("SD001")).thenReturn(Optional.of(user));
        when(userRepository.findRoleCodes(6L)).thenReturn(List.of("ROLE_SALES_DIRECTOR"));
        when(userRepository.findApiPermissions(6L)).thenReturn(List.of("api:process:work-plan-my-list"));
        when(userRepository.findDataScope(6L)).thenReturn("SELF");

        LoginResponse response = authService.feishuLogin(new FeishuLoginRequest(
                "emp:SD001", "PC", null, null, null, null, null));

        assertThat(response.currentUser().employeeNo()).isEqualTo("SD001");
        assertThat(response.accessToken()).contains(".");
        verify(userRepository).updateFeishuLoginInfo(6L, null, null, null);
    }

    @Test
    void feishuLoginShouldResolveExplicitFeishuIdentity() {
        UserSummary user = new UserSummary(5L, "OM001", "佛山办事处经理", "13800000005",
                100L, 10L, 100L);
        when(auditLogRecorder.getIfAvailable()).thenReturn(null);
        when(userRepository.findByFeishuIdentity("ou_om", null, null)).thenReturn(Optional.of(user));
        when(userRepository.findRoleCodes(5L)).thenReturn(List.of("ROLE_OFFICE_MANAGER"));
        when(userRepository.findApiPermissions(5L)).thenReturn(List.of());
        when(userRepository.findDataScope(5L)).thenReturn("OFFICE");

        LoginResponse response = authService.feishuLogin(new FeishuLoginRequest(
                "fs:ou_om", "PC", null, null, null, null, null));

        assertThat(response.currentUser().id()).isEqualTo(5L);
        verify(userRepository).findByFeishuIdentity("ou_om", null, null);
        verify(userRepository).updateFeishuLoginInfo(5L, "ou_om", null, null);
    }

    @Test
    void feishuLoginShouldRejectOpaqueCodeInsteadOfFallingBackToAdministrator() {
        when(auditLogRecorder.getIfAvailable()).thenReturn(null);

        assertThatThrownBy(() -> authService.feishuLogin(new FeishuLoginRequest(
                "plain-code", "PC", null, null, null, null, null)))
                .isInstanceOf(com.xianjin.spm.common.BusinessException.class)
                .hasMessageContaining("AUTH_FEISHU_MODE");
    }

    @Test
    void sfaTokenExchangeShouldResolveEmployeeNoFromAdapter() {
        UserSummary user = new UserSummary(6L, "SD001", "销售主任张三", "13800000006",
                100L, 10L, 100L);
        when(auditLogRecorder.getIfAvailable()).thenReturn(null);
        when(userRepository.findByEmployeeNo("SD001")).thenReturn(Optional.of(user));
        when(userRepository.findRoleCodes(6L)).thenReturn(List.of("ROLE_SALES_DIRECTOR"));
        when(userRepository.findApiPermissions(6L)).thenReturn(List.of("api:process:work-plan-my-list"));
        when(userRepository.findDataScope(6L)).thenReturn("SELF");

        LoginResponse response = authService.sfaTokenExchange(
                new com.xianjin.spm.auth.dto.SfaTokenExchangeRequest("mock-sfa:SD001", "MOBILE"));

        assertThat(response.currentUser().employeeNo()).isEqualTo("SD001");
        assertThat(response.accessToken()).contains(".");
    }

    @Test
    void loginShouldPutCustomUserIdsIntoAccessTokenWhenDataScopeIsCustom() {
        UserSummary user = new UserSummary(8L, "CUSTOM001", "自定义权限用户", "13800000008",
                100L, 10L, 100L);
        when(auditLogRecorder.getIfAvailable()).thenReturn(null);
        when(userRepository.findByEmployeeNo("CUSTOM001")).thenReturn(Optional.of(user));
        when(userRepository.findRoleCodes(8L)).thenReturn(List.of("ROLE_CUSTOM"));
        when(userRepository.findApiPermissions(8L)).thenReturn(List.of("api:process:work-plan-my-list"));
        when(userRepository.findDataScope(8L)).thenReturn("CUSTOM");
        when(userRepository.findCustomUserIds(8L)).thenReturn(List.of(6L, 7L));

        LoginResponse response = authService.feishuLogin(new FeishuLoginRequest(
                "emp:CUSTOM001", "PC", null, null, null, null, null));

        JwtTokenCodec.TokenClaims claims = JwtTokenCodec.parseAccessToken(
                response.accessToken(), "auth-service-test-secret");
        assertThat(claims.dataScope()).isEqualTo("CUSTOM");
        assertThat(claims.customUserIds()).isEqualTo("6,7");
    }

    private static class InMemoryStringRedisTemplate extends StringRedisTemplate {
        private final Map<String, String> values = new ConcurrentHashMap<>();
        private final ValueOperations<String, String> valueOperations = valueOperationsProxy(values);

        @Override
        public ValueOperations<String, String> opsForValue() {
            return valueOperations;
        }
    }

    @SuppressWarnings("unchecked")
    private static ValueOperations<String, String> valueOperationsProxy(Map<String, String> values) {
        return (ValueOperations<String, String>) Proxy.newProxyInstance(
                AuthServiceTest.class.getClassLoader(),
                new Class<?>[]{ValueOperations.class},
                (proxy, method, args) -> {
                    if ("set".equals(method.getName()) && args.length >= 2) {
                        values.put((String) args[0], (String) args[1]);
                        return null;
                    }
                    if ("get".equals(method.getName()) && args.length == 1) {
                        return values.get(args[0]);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
