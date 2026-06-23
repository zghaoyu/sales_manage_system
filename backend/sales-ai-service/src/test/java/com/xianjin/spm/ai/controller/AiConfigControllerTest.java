package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiAgentConfigSaveRequest;
import com.xianjin.spm.ai.dto.AiAgentConfigResponse;
import com.xianjin.spm.ai.service.AiConfigService;
import com.xianjin.spm.common.ApiResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * AI配置Controller契约测试。
 */
class AiConfigControllerTest {
    private final AiConfigService aiConfigService = mock(AiConfigService.class);
    private final AiConfigController aiConfigController = new AiConfigController(aiConfigService);

    /**
     * 验证Agent保存Controller返回统一响应。
     */
    @Test
    void saveAgentShouldReturnApiResponse() {
        AiAgentConfigSaveRequest request = new AiAgentConfigSaveRequest(
                null,
                "BUSINESS_ANALYSIS_AGENT",
                "经营分析Agent",
                "BUSINESS_ANALYSIS",
                "用于经营分析",
                "MOCK_MODEL",
                "TPL_BUSINESS_ANALYSIS",
                List.of("SKILL_QUERY_INDICATOR"),
                60,
                3,
                1);
        AiAgentConfigResponse serviceResponse = new AiAgentConfigResponse(
                1L,
                request.agentCode(),
                request.agentName(),
                request.agentType(),
                request.description(),
                request.modelCode(),
                request.promptTemplateCode(),
                request.skillCodes(),
                request.timeoutSeconds(),
                request.maxRetryCount(),
                request.agentStatus());
        when(aiConfigService.saveAgent(request)).thenReturn(serviceResponse);

        ApiResponse<AiAgentConfigResponse> response = aiConfigController.saveAgent(request);

        assertThat(response.code()).isZero();
        assertThat(response.data().agentCode()).isEqualTo("BUSINESS_ANALYSIS_AGENT");
        assertThat(response.data().skillCodes()).containsExactly("SKILL_QUERY_INDICATOR");
    }
}
