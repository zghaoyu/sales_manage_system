package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiChatRequest;
import com.xianjin.spm.ai.dto.AiChatResponse;
import com.xianjin.spm.ai.dto.AiMockAnalysisResponse;
import com.xianjin.spm.ai.dto.AiPlanResultCompareResponse;
import com.xianjin.spm.ai.dto.BusinessAnalysisRequest;
import com.xianjin.spm.ai.dto.EvaluationGenerateRequest;
import com.xianjin.spm.ai.dto.PlanResultAnalyzeRequest;
import com.xianjin.spm.ai.dto.ReportGenerateRequest;
import com.xianjin.spm.ai.service.AiAnalysisService;
import com.xianjin.spm.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI分析mock接口。
 *
 * <p>WHY: AI日报、计划比对、风险预警已被技术架构归入二期；当前接口只提供稳定契约，
 * 方便AI总裁、董事长端和后续前端提前联调。</p>
 */
@Tag(name = "AI分析中心", description = "AI计划结果比对、评价生成、经营问答和董事长简报mock接口")
@Validated
@RestController
@RequestMapping("/api/v1/ai")
public class AiAnalysisController {
    private final AiAnalysisService aiAnalysisService;

    public AiAnalysisController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    /**
     * AI计划结果比对。
     *
     * @param request 计划结果比对请求
     * @return 计划结果比对结果
     */
    @Operation(summary = "AI计划结果比对", description = "mock比对销售主任计划和结果，返回匹配率、差异项和风险等级")
    @PostMapping("/analyze-plan-result")
    public ApiResponse<AiPlanResultCompareResponse> analyzePlanResult(
            @Valid @RequestBody PlanResultAnalyzeRequest request) {
        return ApiResponse.success(aiAnalysisService.analyzePlanResult(request));
    }

    /**
     * AI生成每日评价。
     *
     * @param request 每日评价请求
     * @return mock评价结果
     */
    @Operation(summary = "AI生成每日评价", description = "mock生成每日评价结果，真实评分将在AI二期接入上下文和模型")
    @PostMapping("/generate-evaluation")
    public ApiResponse<AiMockAnalysisResponse> generateEvaluation(
            @Valid @RequestBody EvaluationGenerateRequest request) {
        return ApiResponse.success(aiAnalysisService.generateEvaluation(request));
    }

    /**
     * AI生成周总结。
     *
     * @param request 周总结请求
     * @return mock周总结结果
     */
    @Operation(summary = "AI生成周总结", description = "mock生成周总结，保留周度复盘输出结构")
    @PostMapping("/generate-week-summary")
    public ApiResponse<AiMockAnalysisResponse> generateWeekSummary(
            @Valid @RequestBody ReportGenerateRequest request) {
        return ApiResponse.success(aiAnalysisService.generateWeekSummary(request));
    }

    /**
     * AI生成月度复盘。
     *
     * @param request 月度复盘请求
     * @return mock月度复盘结果
     */
    @Operation(summary = "AI生成月度复盘", description = "mock生成月度复盘，保留经营总览、问题和建议输出结构")
    @PostMapping("/generate-monthly-review")
    public ApiResponse<AiMockAnalysisResponse> generateMonthlyReview(
            @Valid @RequestBody ReportGenerateRequest request) {
        return ApiResponse.success(aiAnalysisService.generateMonthlyReview(request));
    }

    /**
     * AI经营问答。
     *
     * @param request 经营问答请求
     * @return mock问答结果
     */
    @Operation(summary = "AI经营问答", description = "mock回答经营问题，真实问数需要接入数据权限、RAG和模型")
    @PostMapping("/chat")
    public ApiResponse<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        return ApiResponse.success(aiAnalysisService.chat(request));
    }

    /**
     * AI经营分析。
     *
     * @param request 经营分析请求
     * @return mock经营分析结果
     */
    @Operation(summary = "AI经营分析", description = "mock生成经营分析，保留AI总裁、事业部经营层和销售管理部分析边界")
    @PostMapping("/business-analysis")
    public ApiResponse<AiMockAnalysisResponse> businessAnalysis(
            @Valid @RequestBody BusinessAnalysisRequest request) {
        return ApiResponse.success(aiAnalysisService.businessAnalysis(request));
    }

    /**
     * AI董事长简报。
     *
     * @param request 董事长简报请求
     * @return mock董事长简报
     */
    @Operation(summary = "AI董事长简报", description = "mock生成董事长简报，真实推送和PPT导出需人工确认后接入")
    @PostMapping("/chairman-briefing")
    public ApiResponse<AiMockAnalysisResponse> chairmanBriefing(
            @Valid @RequestBody BusinessAnalysisRequest request) {
        return ApiResponse.success(aiAnalysisService.chairmanBriefing(request));
    }
}
