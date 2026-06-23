package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiAgentConfigSaveRequest;
import com.xianjin.spm.ai.dto.AiAgentConfigResponse;
import com.xianjin.spm.ai.dto.AiModelConfigResponse;
import com.xianjin.spm.ai.dto.AiPromptTemplateResponse;
import com.xianjin.spm.ai.dto.AiScoreRuleConfigResponse;
import com.xianjin.spm.ai.dto.AiSkillConfigResponse;
import com.xianjin.spm.ai.service.AiConfigService;
import com.xianjin.spm.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI配置中心只读接口。
 *
 * <p>边界: 本轮只做配置读取，新增、修改、启停接口在权限、审计、变更流程明确后开发。</p>
 */
@Tag(name = "AI分析中心", description = "AI Agent、Skill、Prompt、模型和评分规则配置查询接口")
@Validated
@RestController
@RequestMapping("/api/v1")
public class AiConfigController {
    private final AiConfigService aiConfigService;

    public AiConfigController(AiConfigService aiConfigService) {
        this.aiConfigService = aiConfigService;
    }

    /**
     * 查询AI Agent列表。
     *
     * @param agentType Agent类型
     * @param agentStatus Agent状态
     * @return AI Agent配置列表
     */
    @Operation(summary = "查询AI Agent列表", description = "按Agent类型和状态查询AI Agent配置，只读返回，不执行真实模型调用")
    @GetMapping("/ai-agent/list")
    public ApiResponse<List<AiAgentConfigResponse>> listAgents(
            @RequestParam(value = "agentType", required = false) String agentType,
            @RequestParam(value = "agentStatus", required = false) Integer agentStatus) {
        return ApiResponse.success(aiConfigService.listAgents(agentType, agentStatus));
    }

    /**
     * 查询AI Agent详情。
     *
     * @param id Agent配置ID
     * @return AI Agent配置详情
     */
    @Operation(summary = "查询AI Agent详情", description = "按配置ID查询AI Agent详情，包括默认模型、Prompt模板和Skill编码")
    @GetMapping("/ai-agent/{id}")
    public ApiResponse<AiAgentConfigResponse> agentDetail(@PathVariable("id") Long id) {
        return ApiResponse.success(aiConfigService.agentDetail(id));
    }

    /**
     * 保存AI Agent配置。
     *
     * @param request Agent保存请求
     * @return 保存后的Agent配置
     */
    @Operation(summary = "保存AI Agent配置", description = "新增或更新AI Agent配置，不直接触发真实模型调用")
    @PostMapping("/ai-agent/save")
    public ApiResponse<AiAgentConfigResponse> saveAgent(@Valid @RequestBody AiAgentConfigSaveRequest request) {
        return ApiResponse.success(aiConfigService.saveAgent(request));
    }

    /**
     * 查询AI Skill列表。
     *
     * @param skillType Skill类型
     * @param skillStatus Skill状态
     * @return AI Skill配置列表
     */
    @Operation(summary = "查询AI Skill列表", description = "按Skill类型和状态查询AI Skill配置")
    @GetMapping("/ai-skill/list")
    public ApiResponse<List<AiSkillConfigResponse>> listSkills(
            @RequestParam(value = "skillType", required = false) String skillType,
            @RequestParam(value = "skillStatus", required = false) Integer skillStatus) {
        return ApiResponse.success(aiConfigService.listSkills(skillType, skillStatus));
    }

    /**
     * 查询AI Prompt模板列表。
     *
     * @param templateType 模板类型
     * @param templateStatus 模板状态
     * @return AI Prompt模板列表
     */
    @Operation(summary = "查询AI Prompt模板列表", description = "按模板类型和状态查询Prompt模板配置")
    @GetMapping("/ai-prompt-template/list")
    public ApiResponse<List<AiPromptTemplateResponse>> listPromptTemplates(
            @RequestParam(value = "templateType", required = false) String templateType,
            @RequestParam(value = "templateStatus", required = false) Integer templateStatus) {
        return ApiResponse.success(aiConfigService.listPromptTemplates(templateType, templateStatus));
    }

    /**
     * 查询AI Prompt模板详情。
     *
     * @param id Prompt模板ID
     * @return AI Prompt模板详情
     */
    @Operation(summary = "查询AI Prompt模板详情", description = "按配置ID查询Prompt模板内容、输入Schema和输出Schema")
    @GetMapping("/ai-prompt-template/{id}")
    public ApiResponse<AiPromptTemplateResponse> promptTemplateDetail(@PathVariable("id") Long id) {
        return ApiResponse.success(aiConfigService.promptTemplateDetail(id));
    }

    /**
     * 查询AI模型配置列表。
     *
     * @param provider 模型供应商
     * @param modelStatus 模型状态
     * @return AI模型配置列表
     */
    @Operation(summary = "查询AI模型配置列表", description = "按供应商和状态查询模型配置，API Key只返回密钥引用")
    @GetMapping("/ai-model-config/list")
    public ApiResponse<List<AiModelConfigResponse>> listModels(
            @RequestParam(value = "provider", required = false) String provider,
            @RequestParam(value = "modelStatus", required = false) Integer modelStatus) {
        return ApiResponse.success(aiConfigService.listModels(provider, modelStatus));
    }

    /**
     * 查询AI评分规则列表。
     *
     * @param sceneType 场景类型
     * @param ruleStatus 规则状态
     * @return AI评分规则配置列表
     */
    @Operation(summary = "查询AI评分规则列表", description = "按场景和状态查询AI评分规则配置")
    @GetMapping("/ai-score-rule/list")
    public ApiResponse<List<AiScoreRuleConfigResponse>> listScoreRules(
            @RequestParam(value = "sceneType", required = false) String sceneType,
            @RequestParam(value = "ruleStatus", required = false) Integer ruleStatus) {
        return ApiResponse.success(aiConfigService.listScoreRules(sceneType, ruleStatus));
    }
}
