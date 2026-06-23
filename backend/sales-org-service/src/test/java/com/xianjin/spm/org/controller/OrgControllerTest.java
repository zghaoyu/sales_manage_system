package com.xianjin.spm.org.controller;

import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.org.dto.FeishuConfigStatusResponse;
import com.xianjin.spm.org.dto.FeishuOpenApiSyncResponse;
import com.xianjin.spm.org.dto.FeishuOrgSyncResponse;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.service.OrgService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrgControllerTest {
    private final OrgService orgService = mock(OrgService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new OrgController(orgService)).build();

    @Test
    void usersShouldPassDataPermissionHeadersToService() throws Exception {
        when(orgService.users(eq("张三"), isNull(), eq(1), any(DataPermission.class))).thenReturn(List.of(user()));

        mockMvc.perform(get("/api/v1/org/users")
                        .param("keyword", "张三")
                        .param("userStatus", "1")
                        .header("X-User-Id", "5")
                        .header("X-Data-Scope", "OFFICE")
                        .header("X-Division-Id", "10")
                        .header("X-Office-Id", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].id").value(6));

        ArgumentCaptor<DataPermission> captor = ArgumentCaptor.forClass(DataPermission.class);
        verify(orgService).users(eq("张三"), isNull(), eq(1), captor.capture());
        DataPermission permission = captor.getValue();
        org.assertj.core.api.Assertions.assertThat(permission.userId()).isEqualTo(5L);
        org.assertj.core.api.Assertions.assertThat(permission.scope().name()).isEqualTo("OFFICE");
        org.assertj.core.api.Assertions.assertThat(permission.divisionId()).isEqualTo(10L);
        org.assertj.core.api.Assertions.assertThat(permission.officeId()).isEqualTo(100L);
    }

    @Test
    void syncFeishuOrgShouldReturnUnifiedResponse() throws Exception {
        when(orgService.syncFeishuOrg(any())).thenReturn(new FeishuOrgSyncResponse(1, 2, 3, 4));

        mockMvc.perform(post("/api/v1/org/feishu/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "departments": [
                                    {"feishuDeptId":"od-it","deptCode":"IT_DEPT","deptName":"集成部门","deptType":2}
                                  ],
                                  "users": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.deptCreated").value(1))
                .andExpect(jsonPath("$.data.deptUpdated").value(2))
                .andExpect(jsonPath("$.data.userCreated").value(3))
                .andExpect(jsonPath("$.data.userUpdated").value(4));
    }

    @Test
    void feishuConfigStatusShouldReturnUnifiedResponse() throws Exception {
        when(orgService.feishuConfigStatus()).thenReturn(new FeishuConfigStatusResponse(
                "real", "https://open.feishu.cn", true, false));

        mockMvc.perform(get("/api/v1/org/feishu/config-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.mode").value("real"))
                .andExpect(jsonPath("$.data.endpoint").value("https://open.feishu.cn"))
                .andExpect(jsonPath("$.data.appIdConfigured").value(true))
                .andExpect(jsonPath("$.data.appSecretConfigured").value(false));
    }

    @Test
    void syncFeishuOrgFromOpenApiShouldReturnUnifiedResponse() throws Exception {
        when(orgService.syncFeishuOrgFromOpenApi()).thenReturn(new FeishuOpenApiSyncResponse(
                "real", 2, 3, 1, List.of("skip feishu user without employee_no: u1"),
                4, 5, 6, 7));

        mockMvc.perform(post("/api/v1/org/feishu/sync-from-openapi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.mode").value("real"))
                .andExpect(jsonPath("$.data.departmentsFetched").value(2))
                .andExpect(jsonPath("$.data.usersFetched").value(3))
                .andExpect(jsonPath("$.data.skippedUsers").value(1))
                .andExpect(jsonPath("$.data.failureReasons[0]").value("skip feishu user without employee_no: u1"))
                .andExpect(jsonPath("$.data.deptCreated").value(4))
                .andExpect(jsonPath("$.data.deptUpdated").value(5))
                .andExpect(jsonPath("$.data.userCreated").value(6))
                .andExpect(jsonPath("$.data.userUpdated").value(7));
    }

    private UserResponse user() {
        return new UserResponse(
                6L, "SD001", "销售主任张三", "13800000006", null, 0, "销售主任", "销售主任",
                100L, "佛山办事处", 10L, "夜经济事业一部", 100L, "佛山办事处",
                5L, "佛山办事处经理", "u-SD001", "ou-SD001", "on-SD001", null,
                1, List.of("ROLE_SALES_DIRECTOR"));
    }
}
