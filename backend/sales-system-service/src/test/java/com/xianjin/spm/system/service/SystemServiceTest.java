package com.xianjin.spm.system.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.system.dto.ApiPermissionResponse;
import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.dto.DictItemSaveRequest;
import com.xianjin.spm.system.dto.DictItemResponse;
import com.xianjin.spm.system.dto.MenuSaveRequest;
import com.xianjin.spm.system.dto.MenuTreeResponse;
import com.xianjin.spm.system.dto.RoleApiAssignRequest;
import com.xianjin.spm.system.dto.RoleDataScopeAssignRequest;
import com.xianjin.spm.system.dto.RoleMenuAssignRequest;
import com.xianjin.spm.system.dto.SysConfigResponse;
import com.xianjin.spm.system.dto.SysConfigSaveRequest;
import com.xianjin.spm.system.dto.UserRoleAssignRequest;
import com.xianjin.spm.system.repository.SystemRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 系统服务单元测试。
 *
 * <p>WHY: 锁定 Service 层契约（参数透传、未登录回退、配置缺失抛 404），
 * Repository 走 mock，不依赖 MySQL。</p>
 */
class SystemServiceTest {
    private final SystemRepository repository = mock(SystemRepository.class);
    private final SystemService service = new SystemService(repository);

    @Test
    void menuTreeShouldDelegateToRepository() {
        when(repository.findAllEnabledMenuTree()).thenReturn(List.of(menu()));
        assertThat(service.menuTree()).hasSize(1);
        verify(repository).findAllEnabledMenuTree();
    }

    @Test
    void currentUserMenuTreeShouldDelegateToRepository() {
        when(repository.findUserMenuTree(6L)).thenReturn(List.of(menu()));
        assertThat(service.currentUserMenuTree(6L)).hasSize(1);
        verify(repository).findUserMenuTree(6L);
    }

    @Test
    void dictItemsShouldPassFilter() {
        when(repository.findDictItems("approval_status")).thenReturn(
                List.of(new DictItemResponse(1L, "approval_status", "审批状态", "PENDING", "待审核", 10, 1)));

        List<DictItemResponse> items = service.dictItems("approval_status");

        assertThat(items).hasSize(1);
        assertThat(items.get(0).itemCode()).isEqualTo("PENDING");
        verify(repository).findDictItems("approval_status");
    }

    @Test
    void configByKeyShouldThrowWhenMissing() {
        when(repository.findConfigByKey("missing.key")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.configByKey("missing.key"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("config not found");
    }

    @Test
    void configByKeyShouldReturnWhenPresent() {
        SysConfigResponse cfg = new SysConfigResponse(1L, "process.daily.deadline", "20:00", "工作日报截止时间", 1);
        when(repository.findConfigByKey("process.daily.deadline")).thenReturn(Optional.of(cfg));

        assertThat(service.configByKey("process.daily.deadline")).isSameAs(cfg);
    }

    @Test
    void apiPermissionsShouldPassKeyword() {
        when(repository.findApiPermissions("target")).thenReturn(List.of(api()));
        List<ApiPermissionResponse> apis = service.apiPermissions("target");
        assertThat(apis).hasSize(1);
        verify(repository).findApiPermissions("target");
    }

    @Test
    void saveMenuShouldValidateAndDelegate() {
        MenuSaveRequest request = new MenuSaveRequest(null, 0L, "TARGET", "指标目标", 1,
                "/target", "Layout", "icon", "target:view", 10, 1, 1);
        when(repository.saveMenu(request)).thenReturn(10L);

        assertThat(service.saveMenu(request)).isEqualTo(10L);
        verify(repository).saveMenu(request);
    }

    @Test
    void saveMenuShouldRejectMissingCode() {
        MenuSaveRequest request = new MenuSaveRequest(null, 0L, "", "指标目标", 1,
                "/target", "Layout", "icon", "target:view", 10, 1, 1);

        assertThatThrownBy(() -> service.saveMenu(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("menuCode is required");
    }

    @Test
    void saveDictItemShouldDelegate() {
        DictItemSaveRequest request = new DictItemSaveRequest(null, "approval_status", "PENDING", "待审核", 10, 1);
        when(repository.saveDictItem(request)).thenReturn(20L);

        assertThat(service.saveDictItem(request)).isEqualTo(20L);
        verify(repository).saveDictItem(request);
    }

    @Test
    void saveConfigShouldDelegate() {
        SysConfigSaveRequest request = new SysConfigSaveRequest(null, "process.daily.deadline", "20:00", "日报截止时间", 1);
        when(repository.saveConfig(request)).thenReturn(30L);

        assertThat(service.saveConfig(request)).isEqualTo(30L);
        verify(repository).saveConfig(request);
    }

    @Test
    void saveApiPermissionShouldDelegate() {
        ApiPermissionSaveRequest request = new ApiPermissionSaveRequest(null, "TARGET_LIST", "目标列表",
                "GET", "/api/v1/target/monthly/list", "target:list", 1);
        when(repository.saveApiPermission(request)).thenReturn(40L);

        assertThat(service.saveApiPermission(request)).isEqualTo(40L);
        verify(repository).saveApiPermission(request);
    }

    @Test
    void deleteMenuShouldRejectInvalidId() {
        assertThatThrownBy(() -> service.deleteMenu(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("id is required");
    }

    @Test
    void deleteConfigShouldDelegate() {
        when(repository.deleteConfig(30L)).thenReturn(true);

        assertThat(service.deleteConfig(30L)).isTrue();
        verify(repository).deleteConfig(30L);
    }

    @Test
    void roleMenusShouldReturnAuthorizedIds() {
        when(repository.roleExists(3L)).thenReturn(true);
        when(repository.findRoleMenuIds(3L)).thenReturn(List.of(1L, 2L));

        assertThat(service.roleMenus(3L).ids()).containsExactly(1L, 2L);
        verify(repository).findRoleMenuIds(3L);
    }

    @Test
    void assignRoleMenusShouldValidateRoleAndDelegate() {
        when(repository.roleExists(3L)).thenReturn(true);
        RoleMenuAssignRequest request = new RoleMenuAssignRequest(3L, List.of(1L, 2L));

        assertThat(service.assignRoleMenus(request)).isTrue();
        verify(repository).replaceRoleMenus(3L, List.of(1L, 2L));
    }

    @Test
    void assignRoleApisShouldValidateRoleAndDelegate() {
        when(repository.roleExists(3L)).thenReturn(true);
        RoleApiAssignRequest request = new RoleApiAssignRequest(3L, List.of(10L, 11L));

        assertThat(service.assignRoleApis(request)).isTrue();
        verify(repository).replaceRoleApis(3L, List.of(10L, 11L));
    }

    @Test
    void assignRoleDataScopeShouldRejectCustomWithoutTargets() {
        when(repository.roleExists(3L)).thenReturn(true);
        RoleDataScopeAssignRequest request = new RoleDataScopeAssignRequest(3L, "CUSTOM", List.of(), List.of());

        assertThatThrownBy(() -> service.assignRoleDataScope(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("custom data scope requires deptIds or userIds");
    }

    @Test
    void assignRoleDataScopeShouldNormalizeAndDelegate() {
        when(repository.roleExists(3L)).thenReturn(true);
        RoleDataScopeAssignRequest request = new RoleDataScopeAssignRequest(3L, "CUSTOM", List.of(100L), List.of(6L));

        assertThat(service.assignRoleDataScope(request)).isTrue();
        verify(repository).assignRoleDataScope(3L, 5, List.of(100L), List.of(6L));
    }

    @Test
    void roleAuthorizationShouldRejectMissingRole() {
        when(repository.roleExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.roleApis(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("role not found");
    }

    @Test
    void assignUserRolesShouldRejectEmptyRoles() {
        when(repository.userExists(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.assignUserRoles(new UserRoleAssignRequest(1L, List.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessage("roleIds is required");
    }

    private MenuTreeResponse menu() {
        return new MenuTreeResponse(10L, 0L, "TARGET", "指标目标", 1, "/target", "Layout",
                "ep-aim", "target:view", 10, 1, 1, List.of());
    }

    private ApiPermissionResponse api() {
        return new ApiPermissionResponse(100L, "TARGET_MONTHLY_LIST", "查询月度目标列表",
                "GET", "/api/v1/target/monthly/list", "target:monthly:list", 1);
    }
}
