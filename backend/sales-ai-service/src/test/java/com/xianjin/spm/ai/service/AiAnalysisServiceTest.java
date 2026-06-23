package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiChatRequest;
import com.xianjin.spm.ai.dto.AiChatResponse;
import com.xianjin.spm.ai.dto.AiPlanResultCompareResponse;
import com.xianjin.spm.ai.dto.BusinessAnalysisRequest;
import com.xianjin.spm.ai.dto.PlanResultAnalyzeRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AI mock分析服务测试。
 */
class AiAnalysisServiceTest {
    private final AiAnalysisService aiAnalysisService = new AiAnalysisService("MOCK_MODEL");

    /**
     * 验证计划结果比对保留稳定契约。
     */
    @Test
    void analyzePlanResultShouldReturnMockCompareContract() {
        PlanResultAnalyzeRequest request = new PlanResultAnalyzeRequest(
                1001L,
                2001L,
                "拜访10家终端客户，完成龙涎陈列检查",
                "实际拜访8家终端客户，完成6家陈列检查");

        AiPlanResultCompareResponse response = aiAnalysisService.analyzePlanResult(request);

        assertThat(response.matchRate()).isBetween(50, 95);
        assertThat(response.riskLevel()).isIn("GREEN", "YELLOW", "ORANGE");
        assertThat(response.comment()).contains("mock");
    }

    /**
     * 验证经营问答不会伪造真实数据来源。
     */
    @Test
    void chatShouldMarkResultAsMockAndExposeFutureDataSources() {
        AiChatRequest request = new AiChatRequest("为什么事业二部落后？", "ALL", 0L);

        AiChatResponse response = aiAnalysisService.chat(request);

        assertThat(response.mock()).isTrue();
        assertThat(response.modelName()).isEqualTo("MOCK_MODEL");
        assertThat(response.answer()).contains("mock经营问答");
        assertThat(response.dataSources()).contains("target-service", "dashboard-service");
    }

    /**
     * 验证董事长简报边界保留人工确认提示。
     */
    @Test
    void chairmanBriefingShouldKeepManualConfirmationBoundary() {
        BusinessAnalysisRequest request = new BusinessAnalysisRequest(
                "CHAIRMAN_BRIEFING",
                "2026-06",
                "ALL",
                0L);

        var response = aiAnalysisService.chairmanBriefing(request);

        assertThat(response.agentCode()).isEqualTo("CHAIRMAN_SECRETARY_AGENT");
        assertThat(response.mock()).isTrue();
        assertThat(response.suggestions()).anyMatch(item -> item.contains("人工确认"));
    }
}
