package com.xianjin.spm.system.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.system.dto.ApiPermissionResponse;
import com.xianjin.spm.system.dto.ApiPermissionSaveRequest;
import com.xianjin.spm.system.dto.DataScopeConfigRequest;
import com.xianjin.spm.system.dto.DataScopeConfigResponse;
import com.xianjin.spm.system.dto.DictItemSaveRequest;
import com.xianjin.spm.system.dto.DictItemResponse;
import com.xianjin.spm.system.dto.EffectiveDataScopeResponse;
import com.xianjin.spm.system.dto.MenuSaveRequest;
import com.xianjin.spm.system.dto.MenuTreeResponse;
import com.xianjin.spm.system.dto.RoleApiAssignRequest;
import com.xianjin.spm.system.dto.RoleDataScopeAssignRequest;
import com.xianjin.spm.system.dto.RoleMenuAssignRequest;
import com.xianjin.spm.system.dto.RolePermissionIdsResponse;
import com.xianjin.spm.system.dto.SyncTaskResponse;
import com.xianjin.spm.system.dto.SysConfigResponse;
import com.xianjin.spm.system.dto.SysConfigSaveRequest;
import com.xianjin.spm.system.service.DataScopeService;
import com.xianjin.spm.system.service.SystemOrgService;
import com.xianjin.spm.system.service.SystemService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SystemController 契约测试，锁定统一响应结构与 X-User-Id 解析边界。
 */
class SystemControllerTest {
    private final SystemService systemService = mock(SystemService.class);
    private final DataScopeService dataScopeService = mock(DataScopeService.class);
    private final SystemOrgService systemOrgService = mock(SystemOrgService.class);
    private final SystemController controller = new SystemController(systemService, dataScopeService, systemOrgService);

    @Test
    void healthShouldReturnUp() {
        ApiResponse<?> response = controller.health();
        assertThat(response.code()).isZero();
        assertThat(response.data().toString()).contains("UP");
    }

    @Test
    void currentMenusShouldDelegateWithParsedUserId() {
        when(systemService.currentUserMenuTree(6L)).thenReturn(List.of(menu()));

        ApiResponse<List<MenuTreeResponse>> response = controller.currentMenus("6");

        assertThat(response.data()).hasSize(1);
        verify(systemService).currentUserMenuTree(6L);
    }

    @Test
    void currentMenusShouldFallbackToZeroWhenHeaderMissing() {
        when(systemService.currentUserMenuTree(0L)).thenReturn(List.of());

        ApiResponse<List<MenuTreeResponse>> response = controller.currentMenus(null);

        assertThat(response.data()).isEmpty();
        verify(systemService).currentUserMenuTree(0L);
    }

    @Test
    void currentMenusShouldFallbackToZeroWhenHeaderInvalid() {
        when(systemService.currentUserMenuTree(0L)).thenReturn(List.of());

        ApiResponse<List<MenuTreeResponse>> response = controller.currentMenus("not-a-number");

        assertThat(response.data()).isEmpty();
        verify(systemService).currentUserMenuTree(0L);
    }

    @Test
    void dictListShouldReturnApiResponse() {
        when(systemService.dictItems(null)).thenReturn(
                List.of(new DictItemResponse(1L, "approval_status", "审批状态", "PENDING", "待审核", 10, 1)));

        ApiResponse<List<DictItemResponse>> response = controller.dictList(null);

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
    }

    @Test
    void configByKeyShouldReturnApiResponse() {
        SysConfigResponse cfg = new SysConfigResponse(1L, "process.daily.deadline", "20:00", "工作日报截止时间", 1);
        when(systemService.configByKey("process.daily.deadline")).thenReturn(cfg);

        ApiResponse<SysConfigResponse> response = controller.configByKey("process.daily.deadline");

        assertThat(response.data()).isSameAs(cfg);
    }

    @Test
    void apiPermissionsShouldReturnApiResponse() {
        ApiPermissionResponse api = new ApiPermissionResponse(100L, "TARGET_MONTHLY_LIST", "查询月度目标列表",
                "GET", "/api/v1/target/monthly/list", "target:monthly:list", 1);
        when(systemService.apiPermissions("target")).thenReturn(List.of(api));

        ApiResponse<List<ApiPermissionResponse>> response = controller.apiPermissions("target");

        assertThat(response.data()).hasSize(1);
    }

    @Test
    void saveMenuShouldReturnId() {
        MenuSaveRequest request = new MenuSaveRequest(null, 0L, "TARGET", "指标目标", 1,
                "/target", "Layout", "icon", "target:view", 10, 1, 1);
        when(systemService.saveMenu(request)).thenReturn(10L);

        ApiResponse<Map<String, Long>> response = controller.saveMenu(request);

        assertThat(response.data()).containsEntry("id", 10L);
        verify(systemService).saveMenu(request);
    }

    @Test
    void deleteMenuShouldReturnSuccess() {
        when(systemService.deleteMenu(10L)).thenReturn(true);

        ApiResponse<Map<String, Boolean>> response = controller.deleteMenu(10L);

        assertThat(response.data()).containsEntry("success", true);
        verify(systemService).deleteMenu(10L);
    }

    @Test
    void saveDictItemShouldReturnId() {
        DictItemSaveRequest request = new DictItemSaveRequest(null, "approval_status", "PENDING", "待审核", 10, 1);
        when(systemService.saveDictItem(request)).thenReturn(20L);

        assertThat(controller.saveDictItem(request).data()).containsEntry("id", 20L);
        verify(systemService).saveDictItem(request);
    }

    @Test
    void saveConfigShouldReturnId() {
        SysConfigSaveRequest request = new SysConfigSaveRequest(null, "process.daily.deadline", "20:00", "日报截止时间", 1);
        when(systemService.saveConfig(request)).thenReturn(30L);

        assertThat(controller.saveConfig(request).data()).containsEntry("id", 30L);
        verify(systemService).saveConfig(request);
    }

    @Test
    void saveApiPermissionShouldReturnId() {
        ApiPermissionSaveRequest request = new ApiPermissionSaveRequest(null, "TARGET_LIST", "目标列表",
                "GET", "/api/v1/target/monthly/list", "target:list", 1);
        when(systemService.saveApiPermission(request)).thenReturn(40L);

        assertThat(controller.saveApiPermission(request).data()).containsEntry("id", 40L);
        verify(systemService).saveApiPermission(request);
    }

    @Test
    void roleMenusShouldReturnApiResponse() {
        when(systemService.roleMenus(3L)).thenReturn(new RolePermissionIdsResponse(3L, List.of(1L, 2L)));

        ApiResponse<RolePermissionIdsResponse> response = controller.roleMenus(3L);

        assertThat(response.data().ids()).containsExactly(1L, 2L);
        verify(systemService).roleMenus(3L);
    }

    @Test
    void assignRoleMenusShouldReturnSuccess() {
        RoleMenuAssignRequest request = new RoleMenuAssignRequest(3L, List.of(1L, 2L));
        when(systemService.assignRoleMenus(request)).thenReturn(true);

        assertThat(controller.assignRoleMenus(request).data()).containsEntry("success", true);
        verify(systemService).assignRoleMenus(request);
    }

    @Test
    void assignRoleApisShouldReturnSuccess() {
        RoleApiAssignRequest request = new RoleApiAssignRequest(3L, List.of(10L, 11L));
        when(systemService.assignRoleApis(request)).thenReturn(true);

        assertThat(controller.assignRoleApis(request).data()).containsEntry("success", true);
        verify(systemService).assignRoleApis(request);
    }

    @Test
    void assignRoleDataScopeShouldReturnSuccess() {
        RoleDataScopeAssignRequest request = new RoleDataScopeAssignRequest(3L, "CUSTOM", List.of(100L), List.of(6L));
        when(systemService.assignRoleDataScope(request)).thenReturn(true);

        assertThat(controller.assignRoleDataScope(request).data()).containsEntry("success", true);
        verify(systemService).assignRoleDataScope(request);
    }

    @Test
    void roleDataScopesShouldReturnApiResponse() {
        DataScopeConfigResponse item = new DataScopeConfigResponse(
                1L, 3L, null, "DEPT_AND_CHILDREN", 100L, "福建办事处", true,
                0L, null, true, null);
        when(dataScopeService.roleDataScopes(3L)).thenReturn(List.of(item));

        ApiResponse<List<DataScopeConfigResponse>> response = controller.roleDataScopes(3L);

        assertThat(response.data()).containsExactly(item);
        verify(dataScopeService).roleDataScopes(3L);
    }

    @Test
    void createUserDataScopeShouldReturnId() {
        DataScopeConfigRequest request = new DataScopeConfigRequest(
                null, 6L, "CUSTOM_USER", null, false, 7L, true, "test");
        when(dataScopeService.createUserDataScope(request)).thenReturn(1L);

        assertThat(controller.createUserDataScope(request).data()).containsEntry("id", 1L);
        verify(dataScopeService).createUserDataScope(request);
    }

    @Test
    void currentDataScopeShouldParseUserHeader() {
        EffectiveDataScopeResponse scope = new EffectiveDataScopeResponse(
                6L, false, List.of("SELF"), List.of(), List.of(6L));
        when(dataScopeService.getUserEffectiveDataScope(6L)).thenReturn(scope);

        assertThat(controller.currentDataScope("6").data()).isSameAs(scope);
        verify(dataScopeService).getUserEffectiveDataScope(6L);
    }

    @Test
    void syncFeishuOrgShouldReturnTask() {
        SyncTaskResponse task = new SyncTaskResponse(
                "FEISHU-1", "FEISHU_ORG", "PENDING", 0, 0, 0, 0, 0,
                "created", null, LocalDateTime.now(), null);
        when(systemOrgService.startFeishuSync(1L)).thenReturn(task);

        assertThat(controller.syncFeishuOrg("1").data()).isSameAs(task);
        verify(systemOrgService).startFeishuSync(1L);
    }

    private MenuTreeResponse menu() {
        return new MenuTreeResponse(10L, 0L, "TARGET", "指标目标", 1, "/target", "Layout",
                "ep-aim", "target:view", 10, 1, 1, List.of());
    }
}
