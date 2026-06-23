package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiAgentConfigSaveRequest;
import com.xianjin.spm.ai.dto.AiAgentConfigResponse;
import com.xianjin.spm.ai.repository.AiConfigRepository;
import com.xianjin.spm.common.BusinessException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * AI配置服务测试。
 */
class AiConfigServiceTest {
    private final AiConfigRepository aiConfigRepository = mock(AiConfigRepository.class);
    private final AiConfigService aiConfigService = new AiConfigService(aiConfigRepository);

    /**
     * 验证Agent列表查询按条件透传到Repository。
     */
    @Test
    void listAgentsShouldDelegateFilterToRepository() {
        when(aiConfigRepository.findAgents("BUSINESS_ANALYSIS", 1)).thenReturn(List.of(agent()));

        List<AiAgentConfigResponse> agents = aiConfigService.listAgents("BUSINESS_ANALYSIS", 1);

        assertThat(agents).hasSize(1);
        assertThat(agents.get(0).agentCode()).isEqualTo("BUSINESS_ANALYSIS_AGENT");
        verify(aiConfigRepository).findAgents("BUSINESS_ANALYSIS", 1);
    }

    /**
     * 验证Agent不存在时返回统一业务异常。
     */
    @Test
    void agentDetailShouldThrowBusinessExceptionWhenMissing() {
        when(aiConfigRepository.findAgentById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> aiConfigService.agentDetail(404L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("AI Agent配置不存在");
    }

    /**
     * 验证Agent保存委托Repository执行。
     */
    @Test
    void saveAgentShouldDelegateToRepository() {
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
        when(aiConfigRepository.saveAgent(request)).thenReturn(agent());

        AiAgentConfigResponse response = aiConfigService.saveAgent(request);

        assertThat(response.agentCode()).isEqualTo("BUSINESS_ANALYSIS_AGENT");
        verify(aiConfigRepository).saveAgent(request);
    }

    private AiAgentConfigResponse agent() {
        return new AiAgentConfigResponse(
                1L,
                "BUSINESS_ANALYSIS_AGENT",
                "经营分析Agent",
                "BUSINESS_ANALYSIS",
                "用于经营分析占位",
                "MOCK_MODEL",
                null,
                List.of(),
                60,
                3,
                1);
    }
}
