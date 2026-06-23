package com.xianjin.spm.system.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.system.dto.ApiPermissionResponse;
import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.dto.ButtonApiMappingResponse;
import com.xianjin.spm.system.dto.ButtonResponse;
import com.xianjin.spm.system.dto.ButtonSaveRequest;
import com.xianjin.spm.system.dto.DataScopeConfigRequest;
import com.xianjin.spm.system.dto.DataScopeConfigResponse;
import com.xianjin.spm.system.dto.DictItemSaveRequest;
import com.xianjin.spm.system.dto.DictItemResponse;
import com.xianjin.spm.system.dto.EffectiveDataScopeResponse;
import com.xianjin.spm.system.dto.MenuSaveRequest;
import com.xianjin.spm.system.dto.MenuTreeResponse;
import com.xianjin.spm.system.dto.RoleApiAssignRequest;
import com.xianjin.spm.system.dto.RoleButtonAssignRequest;
import com.xianjin.spm.system.dto.RoleDataScopeAssignRequest;
import com.xianjin.spm.system.dto.RoleMenuAssignRequest;
import com.xianjin.spm.system.dto.RolePermissionIdsResponse;
import com.xianjin.spm.system.dto.RoleSaveRequest;
import com.xianjin.spm.system.dto.SyncTaskResponse;
import com.xianjin.spm.system.dto.SysConfigResponse;
import com.xianjin.spm.system.dto.SysConfigSaveRequest;
import com.xianjin.spm.system.dto.SystemOrgDeptResponse;
import com.xianjin.spm.system.dto.SystemOrgUserResponse;
import com.xianjin.spm.system.dto.UserDataScopeAssignRequest;
import com.xianjin.spm.system.dto.UserDataScopeResponse;
import com.xianjin.spm.system.dto.UserRoleAssignRequest;
import com.xianjin.spm.system.service.DataScopeService;
import com.xianjin.spm.system.service.SystemOrgService;
import com.xianjin.spm.system.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统后台只读查询接口：菜单、字典、系统参数、接口权限。
 *
 * <p>边界: P1 只交付 DB 查询，写操作（菜单/接口权限/字典项 CRUD）放到 P1 后续轮次和权限校验绑定。</p>
 */
@Tag(name = "系统后台", description = "菜单、字典、系统参数、接口权限只读查询接口")
@Validated
@RestController
@RequestMapping("/api/v1")
public class SystemController {

    private final SystemService systemService;
    private final DataScopeService dataScopeService;
    private final SystemOrgService systemOrgService;

    public SystemController(SystemService systemService,
                            DataScopeService dataScopeService,
                            SystemOrgService systemOrgService) {
        this.systemService = systemService;
        this.dataScopeService = dataScopeService;
        this.systemOrgService = systemOrgService;
    }

    /**
     * 系统健康检查。
     *
     * @return 健康状态
     */
    @Operation(summary = "系统健康检查", description = "返回系统服务状态，用于网关健康探活")
    @GetMapping("/system/health")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success(Map.of("status", "UP", "service", "sales-system-service"));
    }

    /**
     * 查询当前用户菜单树。
     *
     * @param userId gateway 透传的用户 ID
     * @return 菜单树
     */
    @Operation(summary = "查询当前用户菜单", description = "按 X-User-Id 关联角色查询当前用户菜单树，未登录或无菜单返回空")
    @GetMapping("/menu/current")
    public ApiResponse<List<MenuTreeResponse>> currentMenus(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        Long uid = parseUserId(userId);
        return ApiResponse.success(systemService.currentUserMenuTree(uid));
    }

    /**
     * 查询全部启用菜单树（系统后台管理用）。
     *
     * @return 菜单树
     */
    @Operation(summary = "查询菜单树", description = "返回全部启用菜单的层级结构，用于系统后台菜单管理")
    @GetMapping("/menu/tree")
    public ApiResponse<List<MenuTreeResponse>> menuTree() {
        return ApiResponse.success(systemService.menuTree());
    }

    /**
     * 查询字典项。
     *
     * @param dictCode 字典类型编码，可为空
     * @return 字典项列表
     */
    @Operation(summary = "查询字典项", description = "按字典类型编码查询字典项，dictCode 为空返回全部启用字典项")
    @GetMapping("/dict/list")
    public ApiResponse<List<DictItemResponse>> dictList(
            @RequestParam(value = "dictCode", required = false) String dictCode) {
        return ApiResponse.success(systemService.dictItems(dictCode));
    }

    /**
     * 查询系统参数列表。
     *
     * @return 参数列表
     */
    @Operation(summary = "查询系统参数列表", description = "返回全部启用系统参数")
    @GetMapping("/config/list")
    public ApiResponse<List<SysConfigResponse>> configList() {
        return ApiResponse.success(systemService.configs());
    }

    /**
     * 按 key 查询系统参数。
     *
     * @param configKey 参数键
     * @return 参数
     */
    @Operation(summary = "查询系统参数", description = "按 configKey 精确查询系统参数")
    @GetMapping("/config/by-key")
    public ApiResponse<SysConfigResponse> configByKey(
            @RequestParam("configKey") String configKey) {
        return ApiResponse.success(systemService.configByKey(configKey));
    }

    /**
     * 查询接口权限列表。
     *
     * @param keyword 模糊关键字
     * @return 接口权限列表
     */
    @Operation(summary = "查询接口权限列表", description = "按关键字（接口编码/路径/名称）查询接口权限，用于角色授权配置")
    @GetMapping("/api-permission/list")
    public ApiResponse<List<ApiPermissionResponse>> apiPermissions(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResponse.success(systemService.apiPermissions(keyword));
    }

    @Operation(summary = "保存菜单", description = "创建或更新菜单，id 为空时创建")
    @PostMapping("/menu/save")
    public ApiResponse<Map<String, Long>> saveMenu(@RequestBody MenuSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveMenu(request)));
    }

    @Operation(summary = "删除菜单", description = "按菜单 ID 逻辑删除菜单")
    @DeleteMapping("/menu/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteMenu(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteMenu(id)));
    }

    @Operation(summary = "保存字典项", description = "创建或更新字典项，id 为空时创建")
    @PostMapping("/dict-item/save")
    public ApiResponse<Map<String, Long>> saveDictItem(@RequestBody DictItemSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveDictItem(request)));
    }

    @Operation(summary = "删除字典项", description = "按字典项 ID 逻辑删除")
    @DeleteMapping("/dict-item/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteDictItem(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteDictItem(id)));
    }

    @Operation(summary = "保存系统参数", description = "创建或更新系统参数，id 为空时创建")
    @PostMapping("/config/save")
    public ApiResponse<Map<String, Long>> saveConfig(@RequestBody SysConfigSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveConfig(request)));
    }

    @Operation(summary = "删除系统参数", description = "按系统参数 ID 逻辑删除")
    @DeleteMapping("/config/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteConfig(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteConfig(id)));
    }

    @Operation(summary = "保存接口权限", description = "创建或更新接口权限，id 为空时创建")
    @PostMapping("/api-permission/save")
    public ApiResponse<Map<String, Long>> saveApiPermission(@RequestBody ApiPermissionSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveApiPermission(request)));
    }

    @Operation(summary = "删除接口权限", description = "按接口权限 ID 逻辑删除")
    @DeleteMapping("/api-permission/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteApiPermission(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteApiPermission(id)));
    }

    @Operation(summary = "保存角色", description = "创建或更新系统角色，id 为空时创建")
    @PostMapping("/role/save")
    public ApiResponse<Map<String, Long>> saveRole(@RequestBody RoleSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveRole(request)));
    }

    @Operation(summary = "删除角色", description = "按角色 ID 逻辑删除角色")
    @DeleteMapping("/role/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteRole(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteRole(id)));
    }

    @Operation(summary = "查询角色已授权菜单", description = "按角色 ID 查询 sys_role_menu 中当前有效菜单授权")
    @GetMapping("/role/{id}/menus")
    public ApiResponse<RolePermissionIdsResponse> roleMenus(@PathVariable("id") Long id) {
        return ApiResponse.success(systemService.roleMenus(id));
    }

    @Operation(summary = "配置角色菜单授权", description = "覆盖式保存角色菜单和按钮授权，按钮按 sys_menu.menu_type=3 生效")
    @PostMapping("/role/assign-menus")
    public ApiResponse<Map<String, Boolean>> assignRoleMenus(@RequestBody RoleMenuAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignRoleMenus(request)));
    }

    @Operation(summary = "查询角色已授权接口", description = "按角色 ID 查询 sys_role_api 中当前有效接口授权")
    @GetMapping("/role/{id}/apis")
    public ApiResponse<RolePermissionIdsResponse> roleApis(@PathVariable("id") Long id) {
        return ApiResponse.success(systemService.roleApis(id));
    }

    @Operation(summary = "配置角色接口授权", description = "覆盖式保存角色接口权限授权，用于网关鉴权 permission-code 匹配")
    @PostMapping("/role/assign-apis")
    public ApiResponse<Map<String, Boolean>> assignRoleApis(@RequestBody RoleApiAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignRoleApis(request)));
    }

    @Operation(summary = "查询按钮列表", description = "按菜单 ID 查询按钮列表，menuId 为空返回全部启用按钮")
    @GetMapping("/button/list")
    public ApiResponse<List<ButtonResponse>> buttons(
            @RequestParam(value = "menuId", required = false) Long menuId) {
        return ApiResponse.success(systemService.buttons(menuId));
    }

    @Operation(summary = "保存按钮", description = "创建或更新按钮，id 为空时创建；按钮自动作为 sys_menu.menu_type=3 存储")
    @PostMapping("/button/save")
    public ApiResponse<Map<String, Long>> saveButton(@RequestBody ButtonSaveRequest request) {
        return ApiResponse.success(Map.of("id", systemService.saveButton(request)));
    }

    @Operation(summary = "删除按钮", description = "按按钮 ID 逻辑删除按钮")
    @DeleteMapping("/button/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteButton(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", systemService.deleteButton(id)));
    }

    @Operation(summary = "查询角色已授权按钮", description = "按角色 ID 查询 sys_role_menu 中当前有效按钮授权")
    @GetMapping("/role/{id}/buttons")
    public ApiResponse<RolePermissionIdsResponse> roleButtons(@PathVariable("id") Long id) {
        return ApiResponse.success(systemService.roleButtons(id));
    }

    @Operation(summary = "配置角色按钮授权", description = "覆盖式保存角色按钮授权，同时自动关联对应的API权限，按钮按 sys_menu.menu_type=3 生效")
    @PostMapping("/role/assign-buttons")
    public ApiResponse<Map<String, Boolean>> assignRoleButtons(@RequestBody RoleButtonAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignRoleButtons(request)));
    }

    @Operation(summary = "查询按钮与API权限映射", description = "查询全部按钮-API权限映射关系，用于角色授权时展示按钮对应的API权限")
    @GetMapping("/button/api-mappings")
    public ApiResponse<List<ButtonApiMappingResponse>> buttonApiMappings() {
        return ApiResponse.success(systemService.buttonApiMappings());
    }

    @Operation(summary = "批量初始化按钮", description = "一键初始化所有标准按钮权限（按钮种子数据已通过V25迁移插入，此接口做幂等检查）")
    @PostMapping("/button/batch-init")
    public ApiResponse<Map<String, Object>> batchInitButtons() {
        return ApiResponse.success(systemService.batchInitButtons());
    }

    @Operation(summary = "配置角色数据权限", description = "配置 SELF/OFFICE/DIVISION/ALL/CUSTOM 数据权限，CUSTOM 写入 sys_data_scope")
    @PostMapping("/role/assign-data-scope")
    public ApiResponse<Map<String, Boolean>> assignRoleDataScope(@RequestBody RoleDataScopeAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignRoleDataScope(request)));
    }

    @Operation(summary = "查询人员数据权限", description = "查询指定人员的自定义数据权限，以及按直属上级关系默认可见的下级")
    @GetMapping("/role/user-data-scope/{id}")
    public ApiResponse<UserDataScopeResponse> userDataScope(@PathVariable("id") Long id) {
        return ApiResponse.success(systemService.userDataScope(id));
    }

    @Operation(summary = "配置人员数据权限", description = "为指定人员配置额外可见部门和人员；默认上级查看下级不需要配置")
    @PostMapping("/role/assign-user-data-scope")
    public ApiResponse<Map<String, Boolean>> assignUserDataScope(@RequestBody UserDataScopeAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignUserDataScope(request)));
    }

    @Operation(summary = "配置人员角色", description = "覆盖式保存指定人员的角色授权")
    @PostMapping("/role/assign-user-roles")
    public ApiResponse<Map<String, Boolean>> assignUserRoles(@RequestBody UserRoleAssignRequest request) {
        return ApiResponse.success(Map.of("success", systemService.assignUserRoles(request)));
    }

    @Operation(summary = "查询角色数据权限", description = "查询角色细粒度数据权限配置")
    @GetMapping("/system/data-scope/role/{roleId}")
    public ApiResponse<List<DataScopeConfigResponse>> roleDataScopes(@PathVariable("roleId") Long roleId) {
        return ApiResponse.success(dataScopeService.roleDataScopes(roleId));
    }

    @Operation(summary = "新增角色数据权限", description = "为角色新增一条数据权限配置")
    @PostMapping("/system/data-scope/role")
    public ApiResponse<Map<String, Long>> createRoleDataScope(@RequestBody DataScopeConfigRequest request) {
        return ApiResponse.success(Map.of("id", dataScopeService.createRoleDataScope(request)));
    }

    @Operation(summary = "修改角色数据权限", description = "修改角色数据权限配置")
    @PutMapping("/system/data-scope/role/{id}")
    public ApiResponse<Map<String, Boolean>> updateRoleDataScope(
            @PathVariable("id") Long id,
            @RequestBody DataScopeConfigRequest request) {
        return ApiResponse.success(Map.of("success", dataScopeService.updateRoleDataScope(id, request)));
    }

    @Operation(summary = "删除角色数据权限", description = "逻辑删除角色数据权限配置")
    @DeleteMapping("/system/data-scope/role/{id}")
    public ApiResponse<Map<String, Boolean>> deleteRoleDataScope(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", dataScopeService.deleteRoleDataScope(id)));
    }

    @Operation(summary = "查询用户个人数据权限", description = "查询用户个人额外数据权限配置")
    @GetMapping("/system/data-scope/user/{userId}")
    public ApiResponse<List<DataScopeConfigResponse>> userDataScopes(@PathVariable("userId") Long userId) {
        return ApiResponse.success(dataScopeService.userDataScopes(userId));
    }

    @Operation(summary = "新增用户个人数据权限", description = "为用户新增个人额外数据权限")
    @PostMapping("/system/data-scope/user")
    public ApiResponse<Map<String, Long>> createUserDataScope(@RequestBody DataScopeConfigRequest request) {
        return ApiResponse.success(Map.of("id", dataScopeService.createUserDataScope(request)));
    }

    @Operation(summary = "修改用户个人数据权限", description = "修改用户个人额外数据权限")
    @PutMapping("/system/data-scope/user/{id}")
    public ApiResponse<Map<String, Boolean>> updateUserDataScope(
            @PathVariable("id") Long id,
            @RequestBody DataScopeConfigRequest request) {
        return ApiResponse.success(Map.of("success", dataScopeService.updateUserDataScope(id, request)));
    }

    @Operation(summary = "删除用户个人数据权限", description = "逻辑删除用户个人额外数据权限")
    @DeleteMapping("/system/data-scope/user/{id}")
    public ApiResponse<Map<String, Boolean>> deleteUserDataScope(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", dataScopeService.deleteUserDataScope(id)));
    }

    @Operation(summary = "查询当前有效数据权限", description = "按 X-User-Id 计算当前登录用户有效数据权限")
    @GetMapping("/system/data-scope/current")
    public ApiResponse<EffectiveDataScopeResponse> currentDataScope(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(dataScopeService.getUserEffectiveDataScope(parseUserId(userId)));
    }

    @Operation(summary = "查询可见部门", description = "按当前用户有效数据权限返回可见部门 ID")
    @GetMapping("/system/data-scope/visible-depts")
    public ApiResponse<List<Long>> visibleDeptIds(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(dataScopeService.getVisibleDeptIds(parseUserId(userId)));
    }

    @Operation(summary = "查询可见人员", description = "按当前用户有效数据权限返回可见用户 ID")
    @GetMapping("/system/data-scope/visible-users")
    public ApiResponse<List<Long>> visibleUserIds(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(dataScopeService.getVisibleUserIds(parseUserId(userId)));
    }

    @Operation(summary = "查询系统组织树", description = "只读展示飞书同步后的组织树，系统后台不允许手工增删改组织")
    @GetMapping("/system/org/tree")
    public ApiResponse<List<SystemOrgDeptResponse>> systemOrgTree() {
        return ApiResponse.success(systemOrgService.orgTree());
    }

    @Operation(summary = "查询系统组织人员", description = "只读展示组织人员信息和角色")
    @GetMapping("/system/org/users")
    public ApiResponse<List<SystemOrgUserResponse>> systemOrgUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "userStatus", required = false) Integer userStatus) {
        return ApiResponse.success(systemOrgService.orgUsers(keyword, deptId, userStatus));
    }

    @Operation(summary = "异步同步飞书组织架构", description = "创建后台同步任务并立即返回任务号，前端通过任务查询接口轮询进度")
    @PostMapping("/system/org/sync-feishu")
    public ApiResponse<SyncTaskResponse> syncFeishuOrg(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(systemOrgService.startFeishuSync(parseUserId(userId)));
    }

    @Operation(summary = "查询组织同步任务", description = "查询飞书组织异步同步进度")
    @GetMapping("/system/org/sync-task/{taskNo}")
    public ApiResponse<SyncTaskResponse> syncTask(@PathVariable("taskNo") String taskNo) {
        return ApiResponse.success(systemOrgService.syncTask(taskNo));
    }

    private Long parseUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(userId.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
