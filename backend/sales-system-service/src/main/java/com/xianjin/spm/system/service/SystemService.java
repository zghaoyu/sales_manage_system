package com.xianjin.spm.system.service;

import com.xianjin.spm.common.AuditLog;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.OperationLog;
import com.xianjin.spm.system.dto.ApiPermissionResponse;
import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.dto.ButtonApiMappingResponse;
import com.xianjin.spm.system.dto.ButtonResponse;
import com.xianjin.spm.system.dto.ButtonSaveRequest;
import com.xianjin.spm.system.dto.DictItemSaveRequest;
import com.xianjin.spm.system.dto.DictItemResponse;
import com.xianjin.spm.system.dto.MenuSaveRequest;
import com.xianjin.spm.system.dto.MenuTreeResponse;
import com.xianjin.spm.system.dto.RoleApiAssignRequest;
import com.xianjin.spm.system.dto.RoleButtonAssignRequest;
import com.xianjin.spm.system.dto.RoleDataScopeAssignRequest;
import com.xianjin.spm.system.dto.RoleMenuAssignRequest;
import com.xianjin.spm.system.dto.RolePermissionIdsResponse;
import com.xianjin.spm.system.dto.RoleSaveRequest;
import com.xianjin.spm.system.dto.SysConfigResponse;
import com.xianjin.spm.system.dto.SysConfigSaveRequest;
import com.xianjin.spm.system.dto.UserDataScopeAssignRequest;
import com.xianjin.spm.system.dto.UserDataScopeResponse;
import com.xianjin.spm.system.dto.UserRoleAssignRequest;
import com.xianjin.spm.system.repository.SystemRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统服务应用层。
 *
 * <p>WHY: 把"未登录回退到全量菜单"等业务规则放在 Service，Repository 保持纯查询。</p>
 */
@Service
public class SystemService {
    private final SystemRepository systemRepository;

    public SystemService(SystemRepository systemRepository) {
        this.systemRepository = systemRepository;
    }

    /**
     * 查询全部启用菜单树（系统后台管理用）。
     *
     * @return 菜单树
     */
    public List<MenuTreeResponse> menuTree() {
        return systemRepository.findAllEnabledMenuTree();
    }

    /**
     * 查询当前用户菜单树。
     *
     * <p>边界: 用户未登录或未授权菜单时返回空列表，避免暴露非授权菜单；
     * 由前端根据空结果展示登录提示。</p>
     *
     * @param userId gateway 透传的用户 ID
     * @return 菜单树
     */
    public List<MenuTreeResponse> currentUserMenuTree(Long userId) {
        return systemRepository.findUserMenuTree(userId);
    }

    /**
     * 查询字典项。
     *
     * @param dictCode 字典类型编码，可为空
     * @return 字典项列表
     */
    public List<DictItemResponse> dictItems(String dictCode) {
        return systemRepository.findDictItems(dictCode);
    }

    /**
     * 查询全部启用系统参数。
     *
     * @return 系统参数列表
     */
    public List<SysConfigResponse> configs() {
        return systemRepository.findEnabledConfigs();
    }

    /**
     * 按 key 查询单个系统参数。
     *
     * @param configKey 参数键
     * @return 参数
     * @throws BusinessException 参数不存在或被禁用
     */
    public SysConfigResponse configByKey(String configKey) {
        return systemRepository.findConfigByKey(configKey)
                .orElseThrow(() -> new BusinessException(404, "config not found"));
    }

    /**
     * 查询接口权限列表。
     *
     * @param keyword 关键字
     * @return 接口权限列表
     */
    public List<ApiPermissionResponse> apiPermissions(String keyword) {
        return systemRepository.findApiPermissions(keyword);
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 1, content = "save menu")
    @AuditLog(auditType = 3, bizType = 1)
    public Long saveMenu(MenuSaveRequest request) {
        requireText(request.menuCode(), "menuCode is required");
        requireText(request.menuName(), "menuName is required");
        return systemRepository.saveMenu(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 1, content = "delete menu")
    @AuditLog(auditType = 3, bizType = 1)
    public boolean deleteMenu(Long id) {
        return systemRepository.deleteMenu(requireId(id));
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 2, content = "save dict item")
    public Long saveDictItem(DictItemSaveRequest request) {
        requireText(request.dictCode(), "dictCode is required");
        requireText(request.itemCode(), "itemCode is required");
        requireText(request.itemName(), "itemName is required");
        return systemRepository.saveDictItem(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 2, content = "delete dict item")
    @AuditLog(auditType = 4, bizType = 2)
    public boolean deleteDictItem(Long id) {
        return systemRepository.deleteDictItem(requireId(id));
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 3, content = "save config")
    @AuditLog(auditType = 3, bizType = 3)
    public Long saveConfig(SysConfigSaveRequest request) {
        requireText(request.configKey(), "configKey is required");
        return systemRepository.saveConfig(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 3, content = "delete config")
    @AuditLog(auditType = 4, bizType = 3)
    public boolean deleteConfig(Long id) {
        return systemRepository.deleteConfig(requireId(id));
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 4, content = "save api permission")
    @AuditLog(auditType = 3, bizType = 4)
    public Long saveApiPermission(ApiPermissionSaveRequest request) {
        requireText(request.apiCode(), "apiCode is required");
        requireText(request.apiPath(), "apiPath is required");
        return systemRepository.saveApiPermission(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 4, content = "delete api permission")
    @AuditLog(auditType = 3, bizType = 4)
    public boolean deleteApiPermission(Long id) {
        return systemRepository.deleteApiPermission(requireId(id));
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 5, content = "save role")
    @AuditLog(auditType = 3, bizType = 5)
    public Long saveRole(RoleSaveRequest request) {
        requireText(request.roleCode(), "roleCode is required");
        requireText(request.roleName(), "roleName is required");
        return systemRepository.saveRole(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 5, content = "delete role")
    @AuditLog(auditType = 3, bizType = 5)
    public boolean deleteRole(Long id) {
        Long roleId = requireId(id);
        if (!systemRepository.roleExists(roleId)) {
            throw new BusinessException(404, "role not found");
        }
        return systemRepository.deleteRole(roleId);
    }

    public RolePermissionIdsResponse roleMenus(Long roleId) {
        Long rid = requireExistingRole(roleId);
        return new RolePermissionIdsResponse(rid, systemRepository.findRoleMenuIds(rid));
    }

    public RolePermissionIdsResponse roleApis(Long roleId) {
        Long rid = requireExistingRole(roleId);
        return new RolePermissionIdsResponse(rid, systemRepository.findRoleApiIds(rid));
    }

    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 5, content = "assign role menus")
    @AuditLog(auditType = 3, bizType = 5)
    public boolean assignRoleMenus(RoleMenuAssignRequest request) {
        Long roleId = requireExistingRole(request.roleId());
        systemRepository.replaceRoleMenus(roleId, request.menuIds());
        return true;
    }

    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 6, content = "assign role apis")
    @AuditLog(auditType = 3, bizType = 6)
    public boolean assignRoleApis(RoleApiAssignRequest request) {
        Long roleId = requireExistingRole(request.roleId());
        systemRepository.replaceRoleApis(roleId, request.apiIds());
        return true;
    }

    /**
     * 查询菜单下的按钮列表。
     *
     * @param menuId 父菜单 ID，为空时返回全部按钮
     * @return 按钮列表
     */
    public List<ButtonResponse> buttons(Long menuId) {
        return systemRepository.findButtonsByMenuId(menuId);
    }

    @OperationLog(moduleName = "system", operationType = 2, bizType = 8, content = "save button")
    @AuditLog(auditType = 3, bizType = 8)
    public Long saveButton(ButtonSaveRequest request) {
        requireText(request.menuCode(), "menuCode is required");
        requireText(request.menuName(), "menuName is required");
        requireText(request.permissionCode(), "permissionCode is required");
        if (request.parentId() == null || request.parentId() <= 0) {
            throw new BusinessException(400, "parentId is required");
        }
        return systemRepository.saveButton(request);
    }

    @OperationLog(moduleName = "system", operationType = 3, bizType = 8, content = "delete button")
    @AuditLog(auditType = 3, bizType = 8)
    public boolean deleteButton(Long id) {
        return systemRepository.deleteButton(requireId(id));
    }

    public RolePermissionIdsResponse roleButtons(Long roleId) {
        Long rid = requireExistingRole(roleId);
        return new RolePermissionIdsResponse(rid, systemRepository.findRoleButtonIds(rid));
    }

    /**
     * 配置角色按钮授权，同时自动关联对应的 API 权限。
     *
     * <p>WHY: 按钮权限控制前端显隐（体验层），API 权限控制后端接口调用（安全层）。
     * 角色授权按钮时，必须同时授予按钮背后的 API 权限，否则按钮可见但接口不可用。
     * 通过 btn_button_api_mapping 表自动查找按钮对应的 API 权限 ID 并追加到角色 API 授权中。</p>
     *
     * @param request 角色按钮授权请求
     * @return true
     */
    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 8, content = "assign role buttons with auto api association")
    @AuditLog(auditType = 3, bizType = 8)
    public boolean assignRoleButtons(RoleButtonAssignRequest request) {
        Long roleId = requireExistingRole(request.roleId());

        // 1. Write button permissions to sys_role_menu (reuse existing mechanism)
        systemRepository.replaceRoleMenus(roleId, request.buttonIds());

        // 2. Auto-associate corresponding API permissions via btn_button_api_mapping
        List<Long> autoApiIds = systemRepository.findApiIdsByButtonMenuIds(request.buttonIds());
        if (!autoApiIds.isEmpty()) {
            // Merge auto-APIs with existing role APIs (additive, not replacing)
            List<Long> existingApiIds = systemRepository.findRoleApiIds(roleId);
            Set<Long> mergedApiIds = new java.util.LinkedHashSet<>(existingApiIds);
            mergedApiIds.addAll(autoApiIds);
            systemRepository.replaceRoleApis(roleId, List.copyOf(mergedApiIds));
        }

        return true;
    }

    /**
     * 查询全部按钮-API映射关系。
     *
     * @return 映射关系列表
     */
    public List<ButtonApiMappingResponse> buttonApiMappings() {
        return systemRepository.findAllButtonApiMappings();
    }

    /**
     * 批量初始化按钮。
     *
     * <p>WHY: V25 Flyway migration already inserted all 37 buttons with correct permission_codes.
     * This endpoint is a no-op safety check - if buttons already exist, it returns count and skips.
     * It also grants all buttons to ROLE_ADMIN via btn_button_api_mapping.</p>
     *
     * @return 已有按钮数量
     */
    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 8, content = "batch init buttons")
    @AuditLog(auditType = 3, bizType = 8)
    public Map<String, Object> batchInitButtons() {
        int count = systemRepository.countExistingButtons();
        return Map.of("existingButtonCount", count, "status", "buttons already initialized via V25 migration");
    }

    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 7, content = "assign role data scope")
    @AuditLog(auditType = 3, bizType = 7)
    public boolean assignRoleDataScope(RoleDataScopeAssignRequest request) {
        Long roleId = requireExistingRole(request.roleId());
        int dataScope = dataScopeValue(request.dataScope());
        if (dataScope == 5 && isEmpty(request.deptIds()) && isEmpty(request.userIds())) {
            throw new BusinessException(400, "custom data scope requires deptIds or userIds");
        }
        systemRepository.assignRoleDataScope(roleId, dataScope, request.deptIds(), request.userIds());
        return true;
    }

    public UserDataScopeResponse userDataScope(Long userId) {
        Long id = requireExistingUser(userId);
        return systemRepository.findUserDataScope(id);
    }

    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 7, content = "assign user data scope")
    @AuditLog(auditType = 3, bizType = 7)
    public boolean assignUserDataScope(UserDataScopeAssignRequest request) {
        Long userId = requireExistingUser(request.userId());
        systemRepository.replaceUserDataScope(userId, request.deptIds(), request.userIds());
        return true;
    }

    @Transactional
    @OperationLog(moduleName = "system", operationType = 2, bizType = 7, content = "assign user roles")
    @AuditLog(auditType = 3, bizType = 7)
    public boolean assignUserRoles(UserRoleAssignRequest request) {
        Long userId = requireExistingUser(request.userId());
        if (isEmpty(request.roleIds())) {
            throw new BusinessException(400, "roleIds is required");
        }
        systemRepository.replaceUserRoles(userId, request.roleIds());
        return true;
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(400, message);
        }
    }

    private Long requireId(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "id is required");
        }
        return id;
    }

    private Long requireExistingRole(Long roleId) {
        Long id = requireId(roleId);
        if (!systemRepository.roleExists(id)) {
            throw new BusinessException(404, "role not found");
        }
        return id;
    }

    private Long requireExistingUser(Long userId) {
        Long id = requireId(userId);
        if (!systemRepository.userExists(id)) {
            throw new BusinessException(404, "user not found");
        }
        return id;
    }

    private int dataScopeValue(String dataScope) {
        if (dataScope == null || dataScope.isBlank()) {
            throw new BusinessException(400, "dataScope is required");
        }
        return switch (dataScope.trim().toUpperCase()) {
            case "1", "SELF" -> 1;
            case "2", "OFFICE" -> 2;
            case "3", "DIVISION" -> 3;
            case "4", "ALL" -> 4;
            case "5", "CUSTOM" -> 5;
            case "6", "MARKETING" -> 6;
            default -> throw new BusinessException(400, "invalid dataScope");
        };
    }

    private boolean isEmpty(List<Long> values) {
        return values == null || values.stream().noneMatch(v -> v != null && v > 0);
    }
}
