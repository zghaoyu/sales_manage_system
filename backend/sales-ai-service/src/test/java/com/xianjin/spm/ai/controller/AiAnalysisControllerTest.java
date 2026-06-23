package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiChatRequest;
import com.xianjin.spm.ai.dto.AiChatResponse;
import com.xianjin.spm.ai.dto.AiPlanResultCompareResponse;
import com.xianjin.spm.ai.dto.PlanResultAnalyzeRequest;
import com.xianjin.spm.ai.service.AiAnalysisService;
import com.xianjin.spm.common.ApiResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * AI分析Controller契约测试。
 */
class AiAnalysisControllerTest {
    private final AiAnalysisService aiAnalysisService = mock(AiAnalysisService.class);
    private final AiAnalysisController aiAnalysisController = new AiAnalysisController(aiAnalysisService);

    /**
     * 验证计划结果比对Controller返回统一响应。
     */
    @Test
    void analyzePlanResultShouldReturnApiResponse() {
        PlanResultAnalyzeRequest request = new PlanResultAnalyzeRequest(1001L, 2001L, "计划", "结果");
        AiPlanResultCompareResponse serviceResponse = new AiPlanResultCompareResponse(
                86,
                List.of("计划"),
                List.of(),
                List.of(),
                List.of(),
                "YELLOW",
                "mock");
        when(aiAnalysisService.analyzePlanResult(request)).thenReturn(serviceResponse);

        ApiResponse<AiPlanResultCompareResponse> response = aiAnalysisController.analyzePlanResult(request);

        assertThat(response.code()).isZero();
        assertThat(response.message()).isEqualTo("success");
        assertThat(response.data()).isSameAs(serviceResponse);
    }

    /**
     * 验证经营问答Controller返回统一响应。
     */
    @Test
    void chatShouldReturnApiResponse() {
        AiChatRequest request = new AiChatRequest("为什么事业二部落后？", "ALL", 0L);
        AiChatResponse serviceResponse = new AiChatResponse(
                request.question(),
                "mock经营问答",
                List.of("原因"),
                List.of("建议"),
                List.of("target-service"),
                "MOCK_MODEL",
                true);
        when(aiAnalysisService.chat(request)).thenReturn(serviceResponse);

        ApiResponse<AiChatResponse> response = aiAnalysisController.chat(request);

        assertThat(response.code()).isZero();
        assertThat(response.data().mock()).isTrue();
        assertThat(response.data().modelName()).isEqualTo("MOCK_MODEL");
    }
}
