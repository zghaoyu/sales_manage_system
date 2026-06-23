package com.xianjin.spm.auth.controller;

import com.xianjin.spm.auth.dto.FeishuLoginRequest;
import com.xianjin.spm.auth.dto.LoginResponse;
import com.xianjin.spm.auth.dto.PermissionSummaryResponse;
import com.xianjin.spm.auth.dto.RefreshTokenRequest;
import com.xianjin.spm.auth.dto.SmsLoginRequest;
import com.xianjin.spm.auth.dto.SmsSendCodeRequest;
import com.xianjin.spm.auth.dto.SmsSendCodeResponse;
import com.xianjin.spm.auth.dto.SfaTokenExchangeRequest;
import com.xianjin.spm.auth.dto.UserSummary;
import com.xianjin.spm.auth.service.AuthService;
import com.xianjin.spm.auth.service.FeishuCallbackService;
import com.xianjin.spm.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证与权限接口。
 *
 * <p>边界: 该 Controller 只做 HTTP 入参出参转换，不直接访问数据库或 Redis；
 * 登录、token、权限聚合规则全部放在 {@link AuthService}。</p>
 */
@Tag(name = "认证登录", description = "飞书登录、手机号验证码登录、token刷新、当前用户和权限摘要接口")
@Validated
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final FeishuCallbackService feishuCallbackService;

    public AuthController(AuthService authService, FeishuCallbackService feishuCallbackService) {
        this.authService = authService;
        this.feishuCallbackService = feishuCallbackService;
    }

    /**
     * 飞书登录入口。
     *
     * @param request 飞书登录参数
     * @return 登录成功后的 token 和当前用户摘要
     */
    @Operation(summary = "飞书登录", description = "使用飞书授权 code 登录；支持真实飞书 Adapter 与隔离 mock Adapter，统一按 employee_no 映射本系统用户")
    @PostMapping("/feishu/login")
    public ApiResponse<LoginResponse> feishuLogin(@Valid @RequestBody FeishuLoginRequest request) {
        return ApiResponse.success(authService.feishuLogin(request));
    }

    @Operation(summary = "飞书事件回调", description = "校验飞书 Verification Token；URL 校验按飞书协议返回 challenge")
    @PostMapping("/feishu/callback")
    public Object feishuCallback(@RequestBody java.util.Map<String, Object> payload) {
        return feishuCallbackService.handleCallback(payload);
    }

    @Operation(summary = "SFA token 换取登录态", description = "SFA 入口 token 经 Adapter 校验后按 employee_no 映射本系统用户，移动端不得直接信任 URL employee_no")
    @PostMapping("/sfa/token-exchange")
    public ApiResponse<LoginResponse> sfaTokenExchange(@Valid @RequestBody SfaTokenExchangeRequest request) {
        return ApiResponse.success(authService.sfaTokenExchange(request));
    }

    /**
     * 发送手机号验证码。
     *
     * @param request 手机号和验证码场景
     * @return 发送结果和验证码有效期
     */
    @Operation(summary = "发送手机号验证码", description = "向指定手机号发送登录验证码；当前 MVP 使用固定验证码写入 Redis")
    @PostMapping("/sms/send-code")
    public ApiResponse<SmsSendCodeResponse> sendSmsCode(@Valid @RequestBody SmsSendCodeRequest request) {
        return ApiResponse.success(authService.sendSmsCode(request));
    }

    /**
     * 手机号验证码登录。
     *
     * @param request 手机号、验证码和设备类型
     * @return 登录成功后的 token 和当前用户摘要
     */
    @Operation(summary = "手机号验证码登录", description = "使用手机号和验证码登录，成功后返回 accessToken、refreshToken 和当前用户摘要")
    @PostMapping("/sms/login")
    public ApiResponse<LoginResponse> smsLogin(@Valid @RequestBody SmsLoginRequest request) {
        return ApiResponse.success(authService.smsLogin(request));
    }

    /**
     * 使用 refreshToken 换取新的登录态。
     *
     * @param request refreshToken 请求体
     * @return 新的 token 和当前用户摘要
     */
    @Operation(summary = "刷新登录态", description = "使用 refreshToken 换取新的 accessToken 和 refreshToken")
    @PostMapping("/refresh-token")
    public ApiResponse<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refreshToken(request));
    }

    /**
     * 查询当前登录用户。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 当前用户摘要
     */
    @Operation(summary = "查询当前用户", description = "根据 Authorization Bearer token 查询当前登录用户摘要")
    @GetMapping("/current-user")
    public ApiResponse<UserSummary> currentUser(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        return ApiResponse.success(authService.currentUser(authorizationHeader));
    }

    /**
     * 查询当前用户的角色、菜单、接口权限和数据范围。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 权限摘要
     */
    @Operation(summary = "查询权限摘要", description = "查询当前用户角色、菜单、按钮、接口权限和数据权限范围")
    @GetMapping("/permission-summary")
    public ApiResponse<PermissionSummaryResponse> permissionSummary(
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        return ApiResponse.success(authService.permissionSummary(authorizationHeader));
    }

    /**
     * 退出登录。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 是否退出成功
     */
    @Operation(summary = "退出登录", description = "注销当前 accessToken，后续请求需重新登录")
    @PostMapping("/logout")
    public ApiResponse<Boolean> logout(@RequestHeader(name = "Authorization", required = false) String authorizationHeader) {
        authService.logout(authorizationHeader);
        return ApiResponse.success(true);
    }
}
