package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.service.AiAuditService;
import com.xianjin.spm.ai.service.AiToolService;
import com.xianjin.spm.ai.service.ChairmanAiService;
import com.xianjin.spm.ai.service.Nl2SqlService;
import com.xianjin.spm.ai.service.RagService;
import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiGovernanceControllerTest {
    private final AiToolService aiToolService = mock(AiToolService.class);
    private final RagService ragService = mock(RagService.class);
    private final Nl2SqlService nl2SqlService = mock(Nl2SqlService.class);
    private final AiAuditService aiAuditService = mock(AiAuditService.class);
    private final ChairmanAiService chairmanAiService = mock(ChairmanAiService.class);
    private final AiGovernanceController controller = new AiGovernanceController(
            aiToolService, ragService, nl2SqlService, aiAuditService, chairmanAiService);

    @Test
    void toolsShouldReturnApiResponse() {
        when(aiToolService.listTools()).thenReturn(List.of(Map.of("toolCode", "TARGET_READ")));

        ApiResponse<List<Map<String, Object>>> response = controller.tools();

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
    }

    @Test
    void invokeToolShouldPassPermissionContext() {
        DataPermission permission = new DataPermission(6L, DataScope.OFFICE, 10L, 100L, List.of());
        when(aiToolService.invoke("t1", "TARGET_READ", Map.of("periodCode", "202606"),
                permission, Set.of("api:target:monthly-my")))
                .thenReturn(Map.of("toolCode", "TARGET_READ"));

        ApiResponse<Map<String, Object>> response = controller.invokeTool(
                new AiGovernanceController.ToolInvokeRequest("TARGET_READ", Map.of("periodCode", "202606")),
                "t1", "api:target:monthly-my", "6", "OFFICE", "10", "100", null);

        assertThat(response.data()).containsEntry("toolCode", "TARGET_READ");
        verify(aiToolService).invoke("t1", "TARGET_READ", Map.of("periodCode", "202606"),
                permission, Set.of("api:target:monthly-my"));
    }

    @Test
    void ragSearchShouldReturnMockMarkedResult() {
        DataPermission permission = DataPermission.self(6L);
        when(ragService.search("t2", "制度", permission)).thenReturn(Map.of("mock", true));

        ApiResponse<Map<String, Object>> response = controller.ragSearch(
                new AiGovernanceController.RagSearchRequest("制度"),
                "t2", "6", null, null, null, null);

        assertThat(response.data()).containsEntry("mock", true);
    }

    @Test
    void nl2sqlShouldReturnReadOnlySql() {
        DataPermission permission = new DataPermission(5L, DataScope.DIVISION, 10L, 0L, List.of());
        when(nl2SqlService.query("t3", "查询计划", permission)).thenReturn(Map.of("readOnly", true));

        ApiResponse<Map<String, Object>> response = controller.nl2sql(
                new AiGovernanceController.Nl2SqlRequest("查询计划"),
                "t3", "5", "DIVISION", "10", null, null);

        assertThat(response.data()).containsEntry("readOnly", true);
    }

    @Test
    void auditListShouldReturnApiResponse() {
        when(aiAuditService.list("NL2SQL", 6L)).thenReturn(List.of(Map.of("scene_type", "NL2SQL")));

        ApiResponse<List<Map<String, Object>>> response = controller.auditList("NL2SQL", 6L);

        assertThat(response.data()).hasSize(1);
    }

    @Test
    void chairmanOverviewShouldExposeDataMode() {
        DataPermission permission = DataPermission.self(6L);
        when(chairmanAiService.overview("t4", permission)).thenReturn(Map.of("dataMode", "EXPLICIT_MOCK"));

        ApiResponse<Map<String, Object>> response = controller.chairmanOverview(
                "t4", "6", null, null, null, null);

        assertThat(response.data()).containsEntry("dataMode", "EXPLICIT_MOCK");
    }
}
