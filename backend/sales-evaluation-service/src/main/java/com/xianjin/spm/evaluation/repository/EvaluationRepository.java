package com.xianjin.spm.evaluation.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.evaluation.dto.EvaluationCreateRequest;
import com.xianjin.spm.evaluation.dto.EvaluationResponse;
import com.xianjin.spm.evaluation.dto.ScoreResponse;
import com.xianjin.spm.evaluation.dto.ScoreRuleResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.dto.ScoreSubmitRequest;
import com.xianjin.spm.evaluation.entity.ScoreRule;
import com.xianjin.spm.evaluation.entity.SysUserSnapshot;
import com.xianjin.spm.evaluation.entity.WorkEvaluation;
import com.xianjin.spm.evaluation.entity.WorkResultSnapshot;
import com.xianjin.spm.evaluation.entity.WorkScore;
import com.xianjin.spm.evaluation.mapper.ScoreRuleMapper;
import com.xianjin.spm.evaluation.mapper.SysUserSnapshotMapper;
import com.xianjin.spm.evaluation.mapper.WorkEvaluationMapper;
import com.xianjin.spm.evaluation.mapper.WorkResultSnapshotMapper;
import com.xianjin.spm.evaluation.mapper.WorkScoreMapper;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 评价评分只读数据访问层。
 *
 * <p>WHY: P1 只做读查询；写入（创建评价/提交评分）放后续轮次与权限、操作日志绑定。</p>
 */
@Repository
public class EvaluationRepository {
    private final WorkEvaluationMapper workEvaluationMapper;
    private final WorkScoreMapper workScoreMapper;
    private final ScoreRuleMapper scoreRuleMapper;
    private final WorkResultSnapshotMapper workResultSnapshotMapper;
    private final SysUserSnapshotMapper sysUserSnapshotMapper;

    public EvaluationRepository(WorkEvaluationMapper workEvaluationMapper,
                                WorkScoreMapper workScoreMapper,
                                ScoreRuleMapper scoreRuleMapper,
                                WorkResultSnapshotMapper workResultSnapshotMapper,
                                SysUserSnapshotMapper sysUserSnapshotMapper) {
        this.workEvaluationMapper = workEvaluationMapper;
        this.workScoreMapper = workScoreMapper;
        this.scoreRuleMapper = scoreRuleMapper;
        this.workResultSnapshotMapper = workResultSnapshotMapper;
        this.sysUserSnapshotMapper = sysUserSnapshotMapper;
    }

    /**
     * 查询用户每日评价列表（按评价日期倒序，最多 100 条）。
     *
     * @param evaluatedUserId 被评价人用户 ID
     * @return 评价列表
     */
    public List<EvaluationResponse> findEvaluationsByUser(Long evaluatedUserId) {
        return findEvaluationsByScope(DataPermission.self(evaluatedUserId));
    }

    public List<EvaluationResponse> findEvaluationsByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkEvaluation> wrapper = new LambdaQueryWrapper<WorkEvaluation>()
                .eq(WorkEvaluation::getEvaluationStatus, 1)
                .orderByDesc(WorkEvaluation::getEvaluationDate)
                .last("limit 100");
        if (!applyEvaluationScope(wrapper, permission)) {
            return List.of();
        }
        return workEvaluationMapper.selectList(wrapper).stream().map(this::toEvaluationResponse).toList();
    }

    /**
     * 查询用户最新评分（周/月各自取最新一条）。
     *
     * @param userId 被评分人用户 ID
     * @return 评分列表，按周期编码倒序
     */
    public List<ScoreResponse> findScoresByUser(Long userId) {
        return findScoresByScope(DataPermission.self(userId));
    }

    public List<ScoreResponse> findScoresByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkScore> wrapper = new LambdaQueryWrapper<WorkScore>()
                .orderByDesc(WorkScore::getPeriodCode)
                .last("limit 50");
        if (!applyScoreScope(wrapper, permission)) {
            return List.of();
        }
        return workScoreMapper.selectList(wrapper).stream().map(this::toScoreResponse).toList();
    }

    /**
     * 查询启用评分规则列表。
     *
     * @param ruleType 规则类型，null 返回全部启用规则
     * @return 评分规则列表
     */
    public List<ScoreRuleResponse> findEnabledScoreRules(Integer ruleType) {
        LambdaQueryWrapper<ScoreRule> wrapper = new LambdaQueryWrapper<ScoreRule>()
                .eq(ScoreRule::getRuleStatus, 1)
                .eq(ruleType != null, ScoreRule::getRuleType, ruleType)
                .orderByAsc(ScoreRule::getRuleType)
                .orderByAsc(ScoreRule::getId);
        return scoreRuleMapper.selectList(wrapper).stream().map(this::toScoreRuleResponse).toList();
    }

    public WorkResultSnapshot findWorkResultSnapshot(Long resultId) {
        if (resultId == null || resultId <= 0) {
            return null;
        }
        return workResultSnapshotMapper.selectById(resultId);
    }

    public boolean hasActiveEvaluation(Long resultId) {
        if (resultId == null || resultId <= 0) {
            return false;
        }
        Long count = workEvaluationMapper.selectCount(new LambdaQueryWrapper<WorkEvaluation>()
                .eq(WorkEvaluation::getResultId, resultId)
                .eq(WorkEvaluation::getEvaluationStatus, 1));
        return count != null && count > 0;
    }

    public SysUserSnapshot findUserSnapshot(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }
        return sysUserSnapshotMapper.selectById(userId);
    }

    public Long createEvaluation(EvaluationCreateRequest request, WorkResultSnapshot result) {
        WorkEvaluation entity = new WorkEvaluation();
        entity.setResultId(result.getId());
        entity.setPlanId(defaultLong(result.getPlanId()));
        entity.setEvaluatedUserId(result.getUserId());
        entity.setEvaluatorUserId(request.evaluatorUserId());
        entity.setDivisionId(defaultLong(result.getDivisionId()));
        entity.setOfficeId(defaultLong(result.getOfficeId()));
        entity.setEvaluationDate(request.evaluationDate());
        entity.setAdvantage(request.advantage());
        entity.setProblem(request.problem());
        entity.setSuggestion(request.suggestion());
        entity.setTomorrowRequirement(request.tomorrowRequirement());
        entity.setEvaluationContent(request.evaluationContent());
        entity.setAiGenerated(defaultInt(request.aiGenerated(), 0));
        entity.setEvaluationStatus(1);
        workEvaluationMapper.insert(entity);
        return entity.getId();
    }

    public ScoreSubmission submitScore(ScoreSubmitRequest request, SysUserSnapshot userSnapshot) {
        WorkScore existing = workScoreMapper.selectOne(new LambdaQueryWrapper<WorkScore>()
                .eq(WorkScore::getScorePeriod, request.scorePeriod())
                .eq(WorkScore::getPeriodCode, request.periodCode())
                .eq(WorkScore::getUserId, request.userId())
                .last("limit 1"));
        if (existing != null) {
            return toSubmission(existing, false);
        }
        WorkScore entity = new WorkScore();
        entity.setScorePeriod(request.scorePeriod());
        entity.setPeriodCode(request.periodCode());
        entity.setUserId(request.userId());
        entity.setEvaluatorUserId(defaultLong(request.evaluatorUserId()));
        entity.setDivisionId(userSnapshot == null ? 0L : defaultLong(userSnapshot.getDivisionId()));
        entity.setOfficeId(userSnapshot == null ? 0L : defaultLong(userSnapshot.getOfficeId()));
        entity.setPlanScore(defaultDecimal(request.planScore()));
        entity.setResultScore(defaultDecimal(request.resultScore()));
        entity.setTargetScore(defaultDecimal(request.targetScore()));
        entity.setProjectScore(defaultDecimal(request.projectScore()));
        entity.setAttitudeScore(defaultDecimal(request.attitudeScore()));
        entity.setCollaborationScore(defaultDecimal(request.collaborationScore()));
        entity.setTotalScore(defaultDecimal(request.totalScore()));
        entity.setManagerAdjustScore(defaultDecimal(request.managerAdjustScore()));
        entity.setFinalScore(defaultDecimal(request.finalScore()));
        entity.setScoreComment(request.scoreComment());
        entity.setScoreStatus(1);
        workScoreMapper.insert(entity);
        return toSubmission(entity, true);
    }

    private EvaluationResponse toEvaluationResponse(WorkEvaluation e) {
        return new EvaluationResponse(
                e.getId(), e.getPlanId(), e.getResultId(), e.getEvaluatedUserId(), e.getEvaluatorUserId(),
                e.getEvaluationDate(), e.getAdvantage(), e.getProblem(), e.getSuggestion(),
                e.getTomorrowRequirement(), e.getEvaluationContent(), e.getAiGenerated(), e.getEvaluationStatus());
    }

    private ScoreResponse toScoreResponse(WorkScore s) {
        return new ScoreResponse(
                s.getId(), s.getScorePeriod(), s.getPeriodCode(), s.getUserId(),
                s.getPlanScore(), s.getResultScore(), s.getTargetScore(), s.getProjectScore(),
                s.getTotalScore(), s.getFinalScore(), s.getScoreStatus());
    }

    private ScoreRuleResponse toScoreRuleResponse(ScoreRule r) {
        return new ScoreRuleResponse(
                r.getId(), r.getRuleCode(), r.getRuleName(), r.getRuleType(), r.getWeight(),
                r.getFormula(), r.getRuleStatus(), r.getEffectiveStart(), r.getEffectiveEnd());
    }

    private ScoreSubmission toSubmission(WorkScore score, boolean created) {
        return new ScoreSubmission(score.getId(), score.getScorePeriod(), score.getPeriodCode(), score.getUserId(),
                findEmployeeNo(score.getUserId()), score.getDivisionId(), score.getOfficeId(), score.getFinalScore(), created);
    }

    private String findEmployeeNo(Long userId) {
        SysUserSnapshot user = findUserSnapshot(userId);
        if (user == null || user.getEmployeeNo() == null || user.getEmployeeNo().isBlank()) {
            throw new BusinessException(400, "employeeNo is required");
        }
        return user.getEmployeeNo();
    }

    private boolean applyEvaluationScope(LambdaQueryWrapper<WorkEvaluation> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            wrapper.eq(WorkEvaluation::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            wrapper.eq(WorkEvaluation::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(WorkEvaluation::getEvaluatedUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(WorkEvaluation::getEvaluatedUserId, p.userId());
        return true;
    }

    private boolean applyScoreScope(LambdaQueryWrapper<WorkScore> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            wrapper.eq(WorkScore::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            wrapper.eq(WorkScore::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(WorkScore::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(WorkScore::getUserId, p.userId());
        return true;
    }

    private DataPermission safePermission(DataPermission permission) {
        return permission == null ? DataPermission.self(0L) : permission;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    private java.math.BigDecimal defaultDecimal(java.math.BigDecimal value) {
        return value == null ? java.math.BigDecimal.ZERO : value;
    }
}
