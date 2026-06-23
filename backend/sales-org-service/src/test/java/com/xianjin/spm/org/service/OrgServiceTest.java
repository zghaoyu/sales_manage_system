package com.xianjin.spm.org.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.org.dto.FeishuDeptSyncRequest;
import com.xianjin.spm.org.dto.FeishuOpenApiSyncResponse;
import com.xianjin.spm.org.dto.FeishuOrgSyncRequest;
import com.xianjin.spm.org.dto.FeishuOrgSyncResponse;
import com.xianjin.spm.org.dto.RoleResponse;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.feishu.FeishuContactAdapter;
import com.xianjin.spm.org.feishu.FeishuContactDepartment;
import com.xianjin.spm.org.feishu.FeishuContactFetchResult;
import com.xianjin.spm.org.feishu.FeishuContactUser;
import com.xianjin.spm.org.repository.OrgRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 组织用户服务测试。
 *
 * <p>WHY: 持久层迁移到 MyBatis-Plus 后，Service 契约不变；这里以 mock OrgRepository
 * 锁定 Service 的参数透传与缺失异常边界。</p>
 */
class OrgServiceTest {
    private final OrgRepository orgRepository = mock(OrgRepository.class);
    private final FeishuContactAdapter feishuContactAdapter = mock(FeishuContactAdapter.class);
    private OrgService orgService;

    @BeforeEach
    void setUp() {
        orgService = new OrgService(orgRepository, feishuContactAdapter);
    }

    /**
     * 验证 gateway 未透传用户 ID 时返回 401。
     */
    @Test
    void currentUserShouldThrowWhenHeaderMissing() {
        assertThatThrownBy(() -> orgService.currentUser(" "))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    /**
     * 验证用户不存在时返回 404。
     */
    @Test
    void userShouldThrowBusinessExceptionWhenMissing() {
        when(orgRepository.findUserById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orgService.user(404L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("user not found");
    }

    /**
     * 验证用户列表查询按条件透传到 Repository。
     */
    @Test
    void usersShouldDelegateFilterToRepository() {
        when(orgRepository.findUsers("张三", 100L, 1)).thenReturn(List.of(user()));

        List<UserResponse> users = orgService.users("张三", 100L, 1);

        assertThat(users).hasSize(1);
        verify(orgRepository).findUsers("张三", 100L, 1);
    }

    @Test
    void usersShouldDelegateDataPermissionToRepository() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(orgRepository.findUsers("张三", null, 1, permission)).thenReturn(List.of(user()));

        List<UserResponse> users = orgService.users("张三", null, 1, permission);

        assertThat(users).hasSize(1);
        verify(orgRepository).findUsers("张三", null, 1, permission);
    }

    @Test
    void userShouldRejectInvisibleUser() {
        when(orgRepository.findUserById(6L)).thenReturn(Optional.of(user()));

        assertThatThrownBy(() -> orgService.user(6L, new DataPermission(7L, DataScope.SELF, 0L, 0L, List.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessage("data permission denied");
    }

    @Test
    void userShouldAllowOfficeVisibleUser() {
        when(orgRepository.findUserById(6L)).thenReturn(Optional.of(user()));

        UserResponse response = orgService.user(6L, new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of()));

        assertThat(response.id()).isEqualTo(6L);
    }

    /**
     * 验证部门树与角色列表透传。
     */
    @Test
    void deptTreeAndRolesShouldDelegateToRepository() {
        when(orgRepository.findDeptTree()).thenReturn(List.of());
        when(orgRepository.findRoles()).thenReturn(List.of(role()));

        assertThat(orgService.deptTree()).isEmpty();
        assertThat(orgService.roles()).hasSize(1);
        verify(orgRepository).findDeptTree();
        verify(orgRepository).findRoles();
    }

    @Test
    void syncFeishuOrgShouldValidateAndDelegateToRepository() {
        FeishuOrgSyncRequest request = new FeishuOrgSyncRequest(
                List.of(new FeishuDeptSyncRequest("od-it", "IT_DEPT", "集成部门",
                        null, 0L, 2, 0L, 1, 1)),
                List.of());
        when(orgRepository.syncFeishuOrg(request)).thenReturn(new FeishuOrgSyncResponse(1, 0, 0, 0));

        FeishuOrgSyncResponse response = orgService.syncFeishuOrg(request);

        assertThat(response.deptCreated()).isEqualTo(1);
        verify(orgRepository).syncFeishuOrg(request);
    }

    @Test
    void syncFeishuOrgShouldRejectBlankDeptCode() {
        FeishuOrgSyncRequest request = new FeishuOrgSyncRequest(
                List.of(new FeishuDeptSyncRequest("od-it", " ", "集成部门",
                        null, 0L, 2, 0L, 1, 1)),
                List.of());

        assertThatThrownBy(() -> orgService.syncFeishuOrg(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("deptCode is required");
    }

    @Test
    void syncFeishuOrgFromOpenApiShouldSkipUsersWithoutEmployeeNo() {
        when(feishuContactAdapter.fetchContact()).thenReturn(new FeishuContactFetchResult(
                "real",
                List.of(department()),
                List.of(user("SD001", "销售主任张三"), user(null, "缺工号用户")),
                List.of()));
        when(orgRepository.syncFeishuOrg(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new FeishuOrgSyncResponse(1, 0, 1, 0));

        FeishuOpenApiSyncResponse response = orgService.syncFeishuOrgFromOpenApi();

        assertThat(response.usersFetched()).isEqualTo(2);
        assertThat(response.skippedUsers()).isEqualTo(1);
        assertThat(response.failureReasons()).contains("skip feishu user without employee_no: u-missing");
        ArgumentCaptor<FeishuOrgSyncRequest> captor = ArgumentCaptor.forClass(FeishuOrgSyncRequest.class);
        verify(orgRepository).syncFeishuOrg(captor.capture());
        assertThat(captor.getValue().users()).extracting(user -> user.employeeNo()).containsExactly("SD001");
    }

    @Test
    void syncFeishuOrgFromOpenApiShouldReturnFetchAndSyncResult() {
        when(feishuContactAdapter.fetchContact()).thenReturn(new FeishuContactFetchResult(
                "real",
                List.of(department()),
                List.of(user("SD001", "销售主任张三")),
                List.of("feishu permission denied")));
        when(orgRepository.syncFeishuOrg(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new FeishuOrgSyncResponse(1, 2, 3, 4));

        FeishuOpenApiSyncResponse response = orgService.syncFeishuOrgFromOpenApi();

        assertThat(response.mode()).isEqualTo("real");
        assertThat(response.departmentsFetched()).isEqualTo(1);
        assertThat(response.usersFetched()).isEqualTo(1);
        assertThat(response.failureReasons()).containsExactly("feishu permission denied");
        assertThat(response.deptCreated()).isEqualTo(1);
        assertThat(response.deptUpdated()).isEqualTo(2);
        assertThat(response.userCreated()).isEqualTo(3);
        assertThat(response.userUpdated()).isEqualTo(4);
    }

    private UserResponse user() {
        return new UserResponse(
                6L, "SD001", "销售主任张三", "13800000006", null, 0, "销售主任", "销售主任",
                100L, "佛山办事处", 10L, "夜经济事业一部", 100L, "佛山办事处",
                5L, "佛山办事处经理", "u-SD001", "ou-SD001", "on-SD001", null,
                1, List.of("ROLE_SALES_DIRECTOR"));
    }

    private RoleResponse role() {
        return new RoleResponse(6L, "ROLE_SALES_DIRECTOR", "销售主任", 2, 1, 1, "销售主任填报权限");
    }

    private FeishuContactDepartment department() {
        return new FeishuContactDepartment("od-sales", "D_SALES", "0", "销售部", null, false, 1);
    }

    private FeishuContactUser user(String employeeNo, String username) {
        String userId = employeeNo == null ? "u-missing" : "u-" + employeeNo;
        return new FeishuContactUser(
                userId, "ou-" + userId, "on-" + userId, username, "user@example.com", "13800000000",
                1, 1, List.of("od-sales"), null, employeeNo, "销售主任");
    }
}
