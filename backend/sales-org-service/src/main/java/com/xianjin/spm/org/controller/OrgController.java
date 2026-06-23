package com.xianjin.spm.org.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
import com.xianjin.spm.org.dto.DeptNodeResponse;
import com.xianjin.spm.org.dto.FeishuConfigStatusResponse;
import com.xianjin.spm.org.dto.FeishuOpenApiSyncResponse;
import com.xianjin.spm.org.dto.FeishuOrgSyncRequest;
import com.xianjin.spm.org.dto.FeishuOrgSyncResponse;
import com.xianjin.spm.org.dto.RoleResponse;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.service.OrgService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 组织、用户、角色查询接口。
 *
 * <p>边界: 当前阶段只提供只读接口，组织同步、用户新增修改、角色授权放到后续系统管理能力。</p>
 */
@Tag(name = "组织用户", description = "组织架构、用户信息和角色基础查询接口")
@Validated
@RestController
@RequestMapping("/api/v1/org")
public class OrgController {
    private final OrgService orgService;

    public OrgController(OrgService orgService) {
        this.orgService = orgService;
    }

    /**
     * 查询当前登录用户的组织信息。
     *
     * <p>WHY: 用户身份由 gateway 鉴权后写入 {@code X-User-Id}，org-service 不重复解析 token。</p>
     *
     * @param userId gateway 透传的用户 ID
     * @return 当前用户信息
     */
    @Operation(summary = "查询当前用户组织信息", description = "根据 gateway 透传的 X-User-Id 查询当前用户、部门、上级和角色信息")
    @GetMapping("/users/current")
    public ApiResponse<UserResponse> currentUser(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(orgService.currentUser(userId));
    }

    /**
     * 查询指定用户详情。
     *
     * @param id 用户 ID
     * @return 用户详情
     */
    @Operation(summary = "查询用户详情", description = "按用户 ID 查询用户基础信息、组织归属、直属上级和角色编码")
    @DataPermissionRequired
    @GetMapping("/users/{id}")
    public ApiResponse<UserResponse> user(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(orgService.user(id, permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询用户列表。
     *
     * @param keyword 用户名、工号或手机号关键字
     * @param deptId 部门 ID
     * @param userStatus 用户状态：0 禁用，1 正常，2 离职
     * @return 用户列表，最多返回 1000 条
     */
    @Operation(summary = "查询用户列表", description = "按关键字、部门和用户状态查询用户列表，当前最多返回 1000 条")
    @DataPermissionRequired
    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> users(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "userStatus", required = false) Integer userStatus,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(orgService.users(
                keyword, deptId, userStatus, permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询部门树。
     *
     * @return 从集团到事业部、办事处的组织树
     */
    @Operation(summary = "查询部门树", description = "查询集团、事业部、办事处等组织结构树")
    @DataPermissionRequired
    @GetMapping("/depts/tree")
    public ApiResponse<List<DeptNodeResponse>> deptTree(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(orgService.deptTree(permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询下级部门", description = "按父级部门 ID 懒加载直接下级部门；parentId=0 返回根部门")
    @DataPermissionRequired
    @GetMapping("/depts/children")
    public ApiResponse<List<DeptNodeResponse>> deptChildren(
            @RequestParam(value = "parentId", required = false, defaultValue = "0") Long parentId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(orgService.deptChildren(
                parentId, permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询角色列表。
     *
     * @return 系统角色列表
     */
    @Operation(summary = "查询角色列表", description = "查询系统内已配置的角色及数据权限范围")
    @GetMapping("/roles")
    public ApiResponse<List<RoleResponse>> roles() {
        return ApiResponse.success(orgService.roles());
    }

    @Operation(summary = "同步飞书组织", description = "按飞书部门和用户数据 upsert 本系统组织与用户")
    @PostMapping("/feishu/sync")
    public ApiResponse<FeishuOrgSyncResponse> syncFeishuOrg(@RequestBody FeishuOrgSyncRequest request) {
        return ApiResponse.success(orgService.syncFeishuOrg(request));
    }

    @Operation(summary = "查询飞书通讯录同步配置状态", description = "返回飞书开放平台地址、同步模式和 AppID/AppSecret 是否已配置，不返回密钥明文")
    @GetMapping("/feishu/config-status")
    public ApiResponse<FeishuConfigStatusResponse> feishuConfigStatus() {
        return ApiResponse.success(orgService.feishuConfigStatus());
    }

    @Operation(summary = "从飞书开放平台同步通讯录", description = "使用 tenant_access_token 拉取飞书部门和用户，按 employee_no 同步到系统组织与用户")
    @PostMapping("/feishu/sync-from-openapi")
    public ApiResponse<FeishuOpenApiSyncResponse> syncFeishuOrgFromOpenApi() {
        return ApiResponse.success(orgService.syncFeishuOrgFromOpenApi());
    }

    private DataPermission permission(
            String userId,
            String dataScope,
            String divisionId,
            String officeId,
            String customUserIds) {
        return DataPermission.fromHeaders(parseLong(userId), dataScope, divisionId, officeId, customUserIds);
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
