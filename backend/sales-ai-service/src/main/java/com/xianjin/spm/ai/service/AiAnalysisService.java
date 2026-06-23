package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiChatRequest;
import com.xianjin.spm.ai.dto.AiChatResponse;
import com.xianjin.spm.ai.dto.AiMockAnalysisResponse;
import com.xianjin.spm.ai.dto.AiPlanResultCompareResponse;
import com.xianjin.spm.ai.dto.BusinessAnalysisRequest;
import com.xianjin.spm.ai.dto.EvaluationGenerateRequest;
import com.xianjin.spm.ai.dto.PlanResultAnalyzeRequest;
import com.xianjin.spm.ai.dto.ReportGenerateRequest;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * AI分析应用服务。
 *
 * <p>WHY: 技术架构已将AI日报、计划比对、风险预警排到二期；本服务当前只返回可联调
 * 的mock结果，保留Agent/模型/数据来源字段，避免前端和测试等到真实模型接入后才开始。</p>
 */
@Service
public class AiAnalysisService {
    private final String mockModelName;

    public AiAnalysisService(@Value("${ai.mock.model-name:MOCK_MODEL}") String mockModelName) {
        this.mockModelName = mockModelName;
    }

    /**
     * mock执行计划结果比对。
     *
     * @param request 计划结果比对请求
     * @return 计划结果比对响应
     */
    public AiPlanResultCompareResponse analyzePlanResult(PlanResultAnalyzeRequest request) {
        int matchRate = estimateTextOverlapRate(request.planText(), request.resultText());
        String riskLevel = matchRate >= 85 ? "GREEN" : matchRate >= 70 ? "YELLOW" : "ORANGE";
        return new AiPlanResultCompareResponse(
                matchRate,
                List.of("计划与结果均包含有效工作描述"),
                List.of("mock阶段未接入客户、地点、销量结构化字段"),
                List.of(),
                matchRate >= 85 ? List.of() : List.of("存在计划执行差距，需要补充原因"),
                riskLevel,
                "当前为mock比对结果，真实一致性判断将在AI二期接入计划/结果结构化数据后实现");
    }

    /**
     * mock生成每日评价。
     *
     * @param request 每日评价请求
     * @return mock分析响应
     */
    public AiMockAnalysisResponse generateEvaluation(EvaluationGenerateRequest request) {
        return mockAnalysis(
                "DAILY_EVALUATION",
                "DAILY_REPORT_AGENT",
                BigDecimal.valueOf(85),
                "当前日报评价为mock结果，已保留AI评分和建议输出结构",
                List.of("尚未接入真实计划、结果、目标和上级评价上下文"),
                List.of("后续需从process、target、evaluation服务聚合上下文后再调用模型"));
    }

    /**
     * mock生成周总结。
     *
     * @param request 周总结请求
     * @return mock分析响应
     */
    public AiMockAnalysisResponse generateWeekSummary(ReportGenerateRequest request) {
        return mockAnalysis(
                "WEEK_SUMMARY",
                "BUSINESS_ANALYSIS_AGENT",
                BigDecimal.valueOf(82),
                "当前周总结为mock结果，后续将聚合目标、过程、评价和风险数据",
                List.of("未接入周度达成率、日报提交率、重点项目进度"),
                List.of("先确认周报口径和数据权限，再进入真实AI周总结开发"));
    }

    /**
     * mock生成月度复盘。
     *
     * @param request 月度复盘请求
     * @return mock分析响应
     */
    public AiMockAnalysisResponse generateMonthlyReview(ReportGenerateRequest request) {
        return mockAnalysis(
                "MONTHLY_REVIEW",
                "BUSINESS_ANALYSIS_AGENT",
                BigDecimal.valueOf(80),
                "当前月度复盘为mock结果，保留经营总览、风险、建议的扩展位置",
                List.of("未接入BI、ERP、分销和财务实际值"),
                List.of("真实月度复盘需等待dashboard和actual-value同步口径稳定"));
    }

    /**
     * mock经营问答。
     *
     * @param request 经营问答请求
     * @return 经营问答响应
     */
    public AiChatResponse chat(AiChatRequest request) {
        return new AiChatResponse(
                request.question(),
                "当前为mock经营问答：系统已识别问题，但真实回答需在AI二期接入数据权限、RAG和模型后生成。",
                List.of("AI问数必须基于系统数据，当前未读取跨服务经营指标"),
                List.of("先通过经营驾驶舱确认目标达成、重点项目、风险预警三类数据口径"),
                List.of("target-service", "dashboard-service", "process-service", "evaluation-service"),
                mockModelName,
                true);
    }

    /**
     * mock经营分析。
     *
     * @param request 经营分析请求
     * @return mock分析响应
     */
    public AiMockAnalysisResponse businessAnalysis(BusinessAnalysisRequest request) {
        return mockAnalysis(
                request.analysisType(),
                "BUSINESS_ANALYSIS_AGENT",
                BigDecimal.valueOf(83),
                "当前经营分析为mock结果，保留AI总裁和董事长经营简报边界",
                List.of("董事长端、大屏、AI总裁是否共用同一经营分析数据服务仍需确认"),
                List.of("建议先统一经营总览、事业部PK、重点项目、风险中心四类指标口径"));
    }

    /**
     * mock董事长简报。
     *
     * @param request 简报请求
     * @return mock分析响应
     */
    public AiMockAnalysisResponse chairmanBriefing(BusinessAnalysisRequest request) {
        return mockAnalysis(
                "CHAIRMAN_BRIEFING",
                "CHAIRMAN_SECRETARY_AGENT",
                BigDecimal.valueOf(88),
                "董事长简报mock：今日重点关注目标达成、项目风险和事业部PK",
                List.of("尚未接入真实销售额、同比、环比和风险预警"),
                List.of("真实简报需人工确认后再推送飞书或生成PPT"));
    }

    private AiMockAnalysisResponse mockAnalysis(
            String taskType,
            String agentCode,
            BigDecimal score,
            String conclusion,
            List<String> problems,
            List<String> suggestions) {
        return new AiMockAnalysisResponse(taskType, agentCode, mockModelName, true, score, conclusion, problems, suggestions);
    }

    private int estimateTextOverlapRate(String planText, String resultText) {
        String normalizedPlan = planText == null ? "" : planText.trim();
        String normalizedResult = resultText == null ? "" : resultText.trim();
        if (normalizedPlan.isEmpty() || normalizedResult.isEmpty()) {
            return 0;
        }
        long matchedChars = normalizedPlan.chars()
                .filter(ch -> normalizedResult.indexOf(ch) >= 0)
                .count();
        int rate = (int) Math.round(matchedChars * 100.0 / normalizedPlan.length());
        return Math.max(50, Math.min(95, rate));
    }
}
