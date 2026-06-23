package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiAgentConfigSaveRequest;
import com.xianjin.spm.ai.dto.AiAgentConfigResponse;
import com.xianjin.spm.ai.dto.AiModelConfigResponse;
import com.xianjin.spm.ai.dto.AiPromptTemplateResponse;
import com.xianjin.spm.ai.dto.AiScoreRuleConfigResponse;
import com.xianjin.spm.ai.dto.AiSkillConfigResponse;
import com.xianjin.spm.ai.repository.AiConfigRepository;
import com.xianjin.spm.common.BusinessException;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * AI配置中心应用服务。
 *
 * <p>边界: 当前只提供读取能力；新增、修改、启停需要等系统权限和审计策略明确后再做。</p>
 */
@Service
public class AiConfigService {
    private final AiConfigRepository aiConfigRepository;

    public AiConfigService(AiConfigRepository aiConfigRepository) {
        this.aiConfigRepository = aiConfigRepository;
    }

    /**
     * 查询Agent配置列表。
     *
     * @param agentType Agent类型
     * @param agentStatus Agent状态
     * @return Agent配置列表
     */
    public List<AiAgentConfigResponse> listAgents(String agentType, Integer agentStatus) {
        return aiConfigRepository.findAgents(agentType, agentStatus);
    }

    /**
     * 查询Agent详情。
     *
     * @param id Agent配置ID
     * @return Agent详情
     * @throws BusinessException Agent不存在时抛出
     */
    public AiAgentConfigResponse agentDetail(Long id) {
        return aiConfigRepository.findAgentById(id)
                .orElseThrow(() -> new BusinessException(404, "AI Agent配置不存在"));
    }

    /**
     * 保存Agent配置。
     *
     * @param request Agent保存请求
     * @return 保存后的Agent配置
     */
    public AiAgentConfigResponse saveAgent(AiAgentConfigSaveRequest request) {
        return aiConfigRepository.saveAgent(request);
    }

    /**
     * 查询Skill配置列表。
     *
     * @param skillType Skill类型
     * @param skillStatus Skill状态
     * @return Skill配置列表
     */
    public List<AiSkillConfigResponse> listSkills(String skillType, Integer skillStatus) {
        return aiConfigRepository.findSkills(skillType, skillStatus);
    }

    /**
     * 查询Prompt模板列表。
     *
     * @param templateType 模板类型
     * @param templateStatus 模板状态
     * @return Prompt模板列表
     */
    public List<AiPromptTemplateResponse> listPromptTemplates(String templateType, Integer templateStatus) {
        return aiConfigRepository.findPromptTemplates(templateType, templateStatus);
    }

    /**
     * 查询Prompt模板详情。
     *
     * @param id Prompt模板ID
     * @return Prompt模板详情
     * @throws BusinessException Prompt模板不存在时抛出
     */
    public AiPromptTemplateResponse promptTemplateDetail(Long id) {
        return aiConfigRepository.findPromptTemplateById(id)
                .orElseThrow(() -> new BusinessException(404, "AI Prompt模板不存在"));
    }

    /**
     * 查询模型配置列表。
     *
     * @param provider 模型供应商
     * @param modelStatus 模型状态
     * @return 模型配置列表
     */
    public List<AiModelConfigResponse> listModels(String provider, Integer modelStatus) {
        return aiConfigRepository.findModels(provider, modelStatus);
    }

    /**
     * 查询评分规则配置列表。
     *
     * @param sceneType 场景类型
     * @param ruleStatus 规则状态
     * @return 评分规则配置列表
     */
    public List<AiScoreRuleConfigResponse> listScoreRules(String sceneType, Integer ruleStatus) {
        return aiConfigRepository.findScoreRules(sceneType, ruleStatus);
    }
}
