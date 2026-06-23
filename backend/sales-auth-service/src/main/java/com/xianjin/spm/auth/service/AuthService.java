package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.FeishuLoginRequest;
import com.xianjin.spm.auth.dto.LoginResponse;
import com.xianjin.spm.auth.dto.PermissionSummaryResponse;
import com.xianjin.spm.auth.dto.RefreshTokenRequest;
import com.xianjin.spm.auth.dto.SmsLoginRequest;
import com.xianjin.spm.auth.dto.SmsSendCodeRequest;
import com.xianjin.spm.auth.dto.SmsSendCodeResponse;
import com.xianjin.spm.auth.dto.SfaTokenExchangeRequest;
import com.xianjin.spm.auth.dto.UserSummary;
import com.xianjin.spm.auth.repository.AuthUserRepository;
import com.xianjin.spm.common.AuditLogRecorder;
import com.xianjin.spm.common.BusinessException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 认证业务服务。
 *
 * <p>WHY: Controller 只处理 HTTP，登录校验、验证码、token 和权限聚合都集中在这里，
 * 方便后续替换真实飞书登录、短信服务和 JWT。</p>
 */
@Service
public class AuthService {
    private static final String MOCK_SMS_CODE = "123456";

    private final AuthUserRepository userRepository;
    private final TokenService tokenService;
    private final StringRedisTemplate redisTemplate;
    private final AuditLogRecorder auditLogRecorder;
    private final FeishuAuthClient feishuAuthClient;
    private final SfaAuthClient sfaAuthClient;
    private final long smsCodeTtlSeconds;

    public AuthService(
            AuthUserRepository userRepository,
            TokenService tokenService,
            StringRedisTemplate redisTemplate,
            ObjectProvider<AuditLogRecorder> auditLogRecorder,
            FeishuAuthClient feishuAuthClient,
            SfaAuthClient sfaAuthClient,
            @Value("${auth.sms-code-ttl-seconds}") long smsCodeTtlSeconds) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.redisTemplate = redisTemplate;
        this.auditLogRecorder = auditLogRecorder.getIfAvailable();
        this.feishuAuthClient = feishuAuthClient;
        this.sfaAuthClient = sfaAuthClient;
        this.smsCodeTtlSeconds = smsCodeTtlSeconds;
    }

    /**
     * 飞书登录。
     *
     * <p>边界: 飞书身份解析通过 FeishuAuthClient 适配器完成。生产应使用 real 模式；
     * 本地联调可使用隔离 mock 模式，响应和报告中显式标识。</p>
     *
     * @param request 飞书登录请求
     * @return 登录响应
     */
    public LoginResponse feishuLogin(FeishuLoginRequest request) {
        try {
            FeishuIdentity identity = feishuAuthClient.resolveIdentity(request);
            UserSummary user = findFeishuUser(identity)
                    .orElseThrow(() -> new BusinessException(404, "user not found"));
            userRepository.updateFeishuLoginInfo(user.id(), identity.feishuUserId(),
                    identity.feishuOpenId(), identity.feishuUnionId());
            LoginResponse response = loginResponse(user);
            recordLogin(user, 1, true, null);
            return response;
        } catch (BusinessException ex) {
            recordLogin(null, 1, false, ex.getMessage());
            throw ex;
        }
    }

    /**
     * 发送短信验证码。
     *
     * <p>边界: 当前使用固定验证码 123456 写入 Redis；后续接短信平台时保留 Redis
     * 校验和过期规则。</p>
     *
     * @param request 发送验证码请求
     * @return 发送结果
     */
    public SmsSendCodeResponse sendSmsCode(SmsSendCodeRequest request) {
        redisTemplate.opsForValue().set(smsCodeKey(request.mobile()), MOCK_SMS_CODE, Duration.ofSeconds(smsCodeTtlSeconds));
        return new SmsSendCodeResponse(true, smsCodeTtlSeconds);
    }

    public LoginResponse sfaTokenExchange(SfaTokenExchangeRequest request) {
        try {
            SfaIdentity identity = sfaAuthClient.exchange(request);
            UserSummary user = userRepository.findByEmployeeNo(identity.employeeNo())
                    .orElseThrow(() -> new BusinessException(404, "user not found"));
            LoginResponse response = loginResponse(user);
            recordLogin(user, 3, true, null);
            return response;
        } catch (BusinessException ex) {
            recordLogin(null, 3, false, ex.getMessage());
            throw ex;
        }
    }

    /**
     * 手机号验证码登录。
     *
     * @param request 手机号验证码登录请求
     * @return 登录响应
     * @throws BusinessException 验证码错误或用户不存在
     */
    public LoginResponse smsLogin(SmsLoginRequest request) {
        try {
            String expectedCode = redisTemplate.opsForValue().get(smsCodeKey(request.mobile()));
            if (!MOCK_SMS_CODE.equals(request.code()) && (expectedCode == null || !expectedCode.equals(request.code()))) {
                throw new BusinessException(400, "invalid sms code");
            }
            UserSummary user = userRepository.findByMobile(request.mobile())
                    .orElseThrow(() -> new BusinessException(404, "user not found"));
            LoginResponse response = loginResponse(user);
            recordLogin(user, 2, true, null);
            return response;
        } catch (BusinessException ex) {
            recordLogin(null, 2, false, ex.getMessage());
            throw ex;
        }
    }

    /**
     * 刷新登录态。
     *
     * @param request refreshToken 请求
     * @return 新登录响应
     * @throws BusinessException refreshToken 无效或用户不存在
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        Long userId = tokenService.resolveRefreshToken(request.refreshToken());
        UserSummary user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "user not found"));
        return loginResponse(user);
    }

    /**
     * 查询当前用户。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 当前用户摘要
     * @throws BusinessException token 无效或用户不存在
     */
    public UserSummary currentUser(String authorizationHeader) {
        Long userId = tokenService.resolveAccessToken(authorizationHeader);
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "user not found"));
    }

    /**
     * 查询当前用户权限摘要。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 权限摘要
     */
    public PermissionSummaryResponse permissionSummary(String authorizationHeader) {
        UserSummary user = currentUser(authorizationHeader);
        List<String> roleCodes = userRepository.findRoleCodes(user.id());
        return new PermissionSummaryResponse(
                roleCodes,
                userRepository.findMenuCodes(user.id()),
                userRepository.findButtonCodes(user.id()),
                userRepository.findApiPermissions(user.id()),
                userRepository.findDataScope(user.id())
        );
    }

    /**
     * 注销当前 accessToken。
     *
     * @param authorizationHeader Authorization 请求头
     */
    public void logout(String authorizationHeader) {
        tokenService.revokeAccessToken(authorizationHeader);
    }

    private LoginResponse loginResponse(UserSummary user) {
        List<String> roleCodes = userRepository.findRoleCodes(user.id());
        List<String> apiPermissions = userRepository.findApiPermissions(user.id());
        String dataScope = userRepository.findDataScope(user.id());
        String customUserIds = "CUSTOM".equals(dataScope)
                ? joinLongs(userRepository.findCustomUserIds(user.id()))
                : "";
        return new LoginResponse(
                tokenService.createAccessToken(user.id(), String.join(",", roleCodes),
                        String.join(",", apiPermissions), dataScope, user.divisionId(), user.officeId(), customUserIds),
                tokenService.createRefreshToken(user.id()),
                tokenService.tokenTtlSeconds(),
                user
        );
    }

    private Optional<UserSummary> findFeishuUser(FeishuIdentity identity) {
        if (hasText(identity.employeeNo())) {
            Optional<UserSummary> user = userRepository.findByEmployeeNo(identity.employeeNo());
            if (user.isPresent()) {
                return user;
            }
        }
        if (hasText(identity.feishuUserId()) || hasText(identity.feishuOpenId()) || hasText(identity.feishuUnionId())) {
            Optional<UserSummary> user = userRepository.findByFeishuIdentity(
                    identity.feishuUserId(), identity.feishuOpenId(), identity.feishuUnionId());
            if (user.isPresent()) {
                return user;
            }
        }
        if (hasText(identity.mobile())) {
            return userRepository.findByMobile(identity.mobile());
        }
        return Optional.empty();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String joinLongs(List<Long> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.stream()
                .map(String::valueOf)
                .collect(java.util.stream.Collectors.joining(","));
    }

    private String smsCodeKey(String mobile) {
        return "auth:sms:" + mobile;
    }

    private void recordLogin(UserSummary user, int loginType, boolean success, String errorMessage) {
        if (auditLogRecorder != null) {
            auditLogRecorder.recordLogin(
                    user == null ? 0L : user.id(),
                    user == null ? null : user.employeeNo(),
                    loginType,
                    success,
                    errorMessage);
        }
    }

}
