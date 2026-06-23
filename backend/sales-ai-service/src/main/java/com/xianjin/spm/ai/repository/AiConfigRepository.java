package com.xianjin.spm.ai.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.ai.dto.AiAgentConfigSaveRequest;
import com.xianjin.spm.ai.dto.AiAgentConfigResponse;
import com.xianjin.spm.ai.dto.AiModelConfigResponse;
import com.xianjin.spm.ai.dto.AiPromptTemplateResponse;
import com.xianjin.spm.ai.dto.AiScoreRuleConfigResponse;
import com.xianjin.spm.ai.dto.AiSkillConfigResponse;
import com.xianjin.spm.ai.entity.AiAgentConfig;
import com.xianjin.spm.ai.entity.AiModelConfig;
import com.xianjin.spm.ai.entity.AiPromptTemplate;
import com.xianjin.spm.ai.entity.AiScoreRuleConfig;
import com.xianjin.spm.ai.entity.AiSkillConfig;
import com.xianjin.spm.ai.mapper.AiAgentConfigMapper;
import com.xianjin.spm.ai.mapper.AiModelConfigMapper;
import com.xianjin.spm.ai.mapper.AiPromptTemplateMapper;
import com.xianjin.spm.ai.mapper.AiScoreRuleConfigMapper;
import com.xianjin.spm.ai.mapper.AiSkillConfigMapper;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * AI配置中心只读数据访问层。
 *
 * <p>WHY: 持久层已迁移到 MyBatis-Plus；本类作为适配层，用 LambdaQueryWrapper 做单表过滤查询，
 * 并将实体转换为 DTO（skill_codes CSV 拆分、JSON 字段透传），向上保持与 AiConfigService 的
 * 原方法契约不变。</p>
 */
@Repository
public class AiConfigRepository {
    private final AiAgentConfigMapper aiAgentConfigMapper;
    private final AiSkillConfigMapper aiSkillConfigMapper;
    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiModelConfigMapper aiModelConfigMapper;
    private final AiScoreRuleConfigMapper aiScoreRuleConfigMapper;

    public AiConfigRepository(AiAgentConfigMapper aiAgentConfigMapper,
                              AiSkillConfigMapper aiSkillConfigMapper,
                              AiPromptTemplateMapper aiPromptTemplateMapper,
                              AiModelConfigMapper aiModelConfigMapper,
                              AiScoreRuleConfigMapper aiScoreRuleConfigMapper) {
        this.aiAgentConfigMapper = aiAgentConfigMapper;
        this.aiSkillConfigMapper = aiSkillConfigMapper;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.aiModelConfigMapper = aiModelConfigMapper;
        this.aiScoreRuleConfigMapper = aiScoreRuleConfigMapper;
    }

    /**
     * 查询Agent配置列表。
     *
     * @param agentType Agent类型
     * @param agentStatus Agent状态
     * @return Agent配置列表
     */
    public List<AiAgentConfigResponse> findAgents(String agentType, Integer agentStatus) {
        LambdaQueryWrapper<AiAgentConfig> wrapper = new LambdaQueryWrapper<AiAgentConfig>()
                .eq(agentType != null, AiAgentConfig::getAgentType, agentType)
                .eq(agentStatus != null, AiAgentConfig::getAgentStatus, agentStatus)
                .orderByAsc(AiAgentConfig::getAgentType)
                .orderByAsc(AiAgentConfig::getId);
        return aiAgentConfigMapper.selectList(wrapper).stream().map(this::toAgentResponse).toList();
    }

    /**
     * 按ID查询Agent配置。
     *
     * @param id Agent配置ID
     * @return Agent配置；不存在时为空
     */
    public Optional<AiAgentConfigResponse> findAgentById(Long id) {
        return Optional.ofNullable(aiAgentConfigMapper.selectById(id)).map(this::toAgentResponse);
    }

    /**
     * 保存Agent配置。
     *
     * <p>有ID时按ID更新；无ID但agentCode已存在时更新已有配置；否则新增。</p>
     *
     * @param request Agent保存请求
     * @return 保存后的Agent配置
     */
    public AiAgentConfigResponse saveAgent(AiAgentConfigSaveRequest request) {
        AiAgentConfig agent = request.id() == null ? findAgentEntityByCode(request.agentCode()) : aiAgentConfigMapper.selectById(request.id());
        if (agent == null) {
            agent = new AiAgentConfig();
        }
        applyAgentRequest(agent, request);
        if (agent.getId() == null) {
            aiAgentConfigMapper.insert(agent);
        } else {
            aiAgentConfigMapper.updateById(agent);
        }
        return toAgentResponse(agent);
    }

    /**
     * 查询Skill配置列表。
     *
     * @param skillType Skill类型
     * @param skillStatus Skill状态
     * @return Skill配置列表
     */
    public List<AiSkillConfigResponse> findSkills(String skillType, Integer skillStatus) {
        LambdaQueryWrapper<AiSkillConfig> wrapper = new LambdaQueryWrapper<AiSkillConfig>()
                .eq(skillType != null, AiSkillConfig::getSkillType, skillType)
                .eq(skillStatus != null, AiSkillConfig::getSkillStatus, skillStatus)
                .orderByAsc(AiSkillConfig::getSkillType)
                .orderByAsc(AiSkillConfig::getId);
        return aiSkillConfigMapper.selectList(wrapper).stream().map(this::toSkillResponse).toList();
    }

    /**
     * 查询Prompt模板列表。
     *
     * @param templateType 模板类型
     * @param templateStatus 模板状态
     * @return Prompt模板列表
     */
    public List<AiPromptTemplateResponse> findPromptTemplates(String templateType, Integer templateStatus) {
        LambdaQueryWrapper<AiPromptTemplate> wrapper = new LambdaQueryWrapper<AiPromptTemplate>()
                .eq(templateType != null, AiPromptTemplate::getTemplateType, templateType)
                .eq(templateStatus != null, AiPromptTemplate::getTemplateStatus, templateStatus)
                .orderByAsc(AiPromptTemplate::getTemplateType)
                .orderByAsc(AiPromptTemplate::getTemplateCode)
                .orderByDesc(AiPromptTemplate::getVersionNo);
        return aiPromptTemplateMapper.selectList(wrapper).stream().map(this::toPromptTemplateResponse).toList();
    }

    /**
     * 按ID查询Prompt模板。
     *
     * @param id Prompt模板ID
     * @return Prompt模板；不存在时为空
     */
    public Optional<AiPromptTemplateResponse> findPromptTemplateById(Long id) {
        return Optional.ofNullable(aiPromptTemplateMapper.selectById(id)).map(this::toPromptTemplateResponse);
    }

    /**
     * 查询模型配置列表。
     *
     * @param provider 模型供应商
     * @param modelStatus 模型状态
     * @return 模型配置列表
     */
    public List<AiModelConfigResponse> findModels(String provider, Integer modelStatus) {
        LambdaQueryWrapper<AiModelConfig> wrapper = new LambdaQueryWrapper<AiModelConfig>()
                .eq(provider != null, AiModelConfig::getProvider, provider)
                .eq(modelStatus != null, AiModelConfig::getModelStatus, modelStatus)
                .orderByAsc(AiModelConfig::getProvider)
                .orderByAsc(AiModelConfig::getId);
        return aiModelConfigMapper.selectList(wrapper).stream().map(this::toModelResponse).toList();
    }

    /**
     * 查询评分规则配置列表。
     *
     * @param sceneType 场景类型
     * @param ruleStatus 规则状态
     * @return 评分规则配置列表
     */
    public List<AiScoreRuleConfigResponse> findScoreRules(String sceneType, Integer ruleStatus) {
        LambdaQueryWrapper<AiScoreRuleConfig> wrapper = new LambdaQueryWrapper<AiScoreRuleConfig>()
                .eq(sceneType != null, AiScoreRuleConfig::getSceneType, sceneType)
                .eq(ruleStatus != null, AiScoreRuleConfig::getRuleStatus, ruleStatus)
                .orderByAsc(AiScoreRuleConfig::getSceneType)
                .orderByAsc(AiScoreRuleConfig::getId);
        return aiScoreRuleConfigMapper.selectList(wrapper).stream().map(this::toScoreRuleResponse).toList();
    }

    private AiAgentConfigResponse toAgentResponse(AiAgentConfig agent) {
        return new AiAgentConfigResponse(
                agent.getId(), agent.getAgentCode(), agent.getAgentName(), agent.getAgentType(),
                agent.getDescription(), agent.getModelCode(), agent.getPromptTemplateCode(),
                splitCsv(agent.getSkillCodes()), agent.getTimeoutSeconds(),
                agent.getMaxRetryCount(), agent.getAgentStatus());
    }

    private AiAgentConfig findAgentEntityByCode(String agentCode) {
        LambdaQueryWrapper<AiAgentConfig> wrapper = new LambdaQueryWrapper<AiAgentConfig>()
                .eq(AiAgentConfig::getAgentCode, agentCode)
                .last("limit 1");
        return aiAgentConfigMapper.selectOne(wrapper);
    }

    private void applyAgentRequest(AiAgentConfig agent, AiAgentConfigSaveRequest request) {
        agent.setAgentCode(request.agentCode());
        agent.setAgentName(request.agentName());
        agent.setAgentType(request.agentType());
        agent.setDescription(request.description());
        agent.setModelCode(request.modelCode());
        agent.setPromptTemplateCode(request.promptTemplateCode());
        agent.setSkillCodes(joinCsv(request.skillCodes()));
        agent.setTimeoutSeconds(request.timeoutSeconds() == null ? 60 : request.timeoutSeconds());
        agent.setMaxRetryCount(request.maxRetryCount() == null ? 3 : request.maxRetryCount());
        agent.setAgentStatus(request.agentStatus() == null ? 1 : request.agentStatus());
    }

    private AiSkillConfigResponse toSkillResponse(AiSkillConfig skill) {
        return new AiSkillConfigResponse(
                skill.getId(), skill.getSkillCode(), skill.getSkillName(), skill.getSkillType(),
                skill.getDescription(), skill.getHandlerClass(), skill.getConfigJson(), skill.getSkillStatus());
    }

    private AiPromptTemplateResponse toPromptTemplateResponse(AiPromptTemplate template) {
        return new AiPromptTemplateResponse(
                template.getId(), template.getTemplateCode(), template.getTemplateName(), template.getTemplateType(),
                template.getTemplateContent(), template.getInputSchema(), template.getOutputSchema(),
                template.getVersionNo(), template.getTemplateStatus(), template.getRemark());
    }

    private AiModelConfigResponse toModelResponse(AiModelConfig model) {
        return new AiModelConfigResponse(
                model.getId(), model.getModelCode(), model.getModelName(), model.getProvider(),
                model.getApiBaseUrl(), model.getApiKeySecretRef(), model.getModelVersion(),
                model.getTemperature(), model.getMaxTokens(), model.getModelStatus());
    }

    private AiScoreRuleConfigResponse toScoreRuleResponse(AiScoreRuleConfig rule) {
        return new AiScoreRuleConfigResponse(
                rule.getId(), rule.getRuleCode(), rule.getRuleName(), rule.getSceneType(),
                rule.getDimensionCode(), rule.getDimensionName(), rule.getWeight(),
                rule.getScoreStandard(), rule.getDeductRule(), rule.getRuleStatus());
    }

    private List<String> splitCsv(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private String joinCsv(List<String> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        String joined = values.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(String::trim)
                .reduce((left, right) -> left + "," + right)
                .orElse(null);
        return joined == null || joined.isBlank() ? null : joined;
    }
}
