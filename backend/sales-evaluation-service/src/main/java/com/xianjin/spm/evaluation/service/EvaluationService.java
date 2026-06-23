package com.xianjin.spm.evaluation.service;

import com.xianjin.spm.common.AuditLog;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.OperationLog;
import com.xianjin.spm.evaluation.dto.EvaluationCreateRequest;
import com.xianjin.spm.evaluation.dto.EvaluationResponse;
import com.xianjin.spm.evaluation.dto.ScoreResponse;
import com.xianjin.spm.evaluation.dto.ScoreRuleResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.dto.ScoreSubmitRequest;
import com.xianjin.spm.evaluation.entity.SysUserSnapshot;
import com.xianjin.spm.evaluation.entity.WorkResultSnapshot;
import com.xianjin.spm.evaluation.repository.EvaluationRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 评价评分应用层。
 */
@Service
public class EvaluationService {
    private final EvaluationRepository evaluationRepository;
    private final PointService pointService;

    public EvaluationService(EvaluationRepository evaluationRepository, PointService pointService) {
        this.evaluationRepository = evaluationRepository;
        this.pointService = pointService;
    }

    /**
     * 查询用户每日评价列表。
     *
     * @param userId 被评价人用户 ID
     * @return 评价列表
     */
    public List<EvaluationResponse> myEvaluations(Long userId) {
        assertUserId(userId);
        return myEvaluations(DataPermission.self(userId));
    }

    public List<EvaluationResponse> myEvaluations(DataPermission permission) {
        DataPermission safe = safePermission(permission);
        assertUserId(safe.userId());
        return evaluationRepository.findEvaluationsByScope(safe);
    }

    /**
     * 查询用户评分列表。
     *
     * @param userId 被评分人用户 ID
     * @return 评分列表
     */
    public List<ScoreResponse> myScores(Long userId) {
        assertUserId(userId);
        return myScores(DataPermission.self(userId));
    }

    public List<ScoreResponse> myScores(DataPermission permission) {
        DataPermission safe = safePermission(permission);
        assertUserId(safe.userId());
        return evaluationRepository.findScoresByScope(safe);
    }

    /**
     * 查询启用评分规则。
     *
     * @param ruleType 规则类型
     * @return 评分规则列表
     */
    public List<ScoreRuleResponse> scoreRules(Integer ruleType) {
        return evaluationRepository.findEnabledScoreRules(ruleType);
    }

    @OperationLog(moduleName = "evaluation", operationType = 1, bizType = 20, content = "create evaluation")
    public Long createEvaluation(EvaluationCreateRequest request) {
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        return createEvaluation(request, DataPermission.self(request.evaluatorUserId()));
    }

    @OperationLog(moduleName = "evaluation", operationType = 1, bizType = 20, content = "create evaluation")
    public Long createEvaluation(EvaluationCreateRequest request, DataPermission permission) {
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        if (request.resultId() == null || request.resultId() <= 0) {
            throw new BusinessException(400, "resultId is required");
        }
        assertUserId(request.evaluatedUserId());
        assertUserId(request.evaluatorUserId());
        if (request.evaluationDate() == null) {
            throw new BusinessException(400, "evaluationDate is required");
        }
        WorkResultSnapshot result = evaluationRepository.findWorkResultSnapshot(request.resultId());
        if (result == null) {
            throw new BusinessException(404, "workResult not found");
        }
        if (!Integer.valueOf(1).equals(result.getAuditStatus())) {
            throw new BusinessException(400, "workResult is not approved");
        }
        if (!request.evaluatedUserId().equals(result.getUserId())) {
            throw new BusinessException(400, "evaluatedUserId does not match workResult");
        }
        if (evaluationRepository.hasActiveEvaluation(request.resultId())) {
            throw new BusinessException(409, "workResult already evaluated");
        }
        assertDataPermission(safePermission(permission), result.getUserId(), result.getDivisionId(), result.getOfficeId());
        return evaluationRepository.createEvaluation(request, result);
    }

    @OperationLog(moduleName = "evaluation", operationType = 2, bizType = 21, content = "submit score")
    @AuditLog(auditType = 2, bizType = 21)
    public Long submitScore(ScoreSubmitRequest request) {
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        return submitScore(request, DataPermission.self(request.userId()));
    }

    @OperationLog(moduleName = "evaluation", operationType = 2, bizType = 21, content = "submit score")
    @AuditLog(auditType = 2, bizType = 21)
    public Long submitScore(ScoreSubmitRequest request, DataPermission permission) {
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        assertUserId(request.userId());
        if (request.scorePeriod() == null || request.scorePeriod() <= 0) {
            throw new BusinessException(400, "scorePeriod is required");
        }
        if (request.periodCode() == null || request.periodCode().isBlank()) {
            throw new BusinessException(400, "periodCode is required");
        }
        SysUserSnapshot user = evaluationRepository.findUserSnapshot(request.userId());
        Long divisionId = user == null ? safePermission(permission).divisionId() : user.getDivisionId();
        Long officeId = user == null ? safePermission(permission).officeId() : user.getOfficeId();
        assertDataPermission(safePermission(permission), request.userId(), divisionId, officeId);
        ScoreSubmission submission = evaluationRepository.submitScore(request, user);
        pointService.issueScorePoints(submission);
        return submission.scoreId();
    }

    private void assertUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(401, "missing user context");
        }
    }

    private void assertDataPermission(DataPermission permission, Long userId, Long divisionId, Long officeId) {
        DataPermission safe = safePermission(permission);
        boolean allowed = switch (safe.scope()) {
            case ALL, MARKETING -> true;
            case DIVISION -> safe.divisionId() != null && safe.divisionId() > 0 && safe.divisionId().equals(defaultLong(divisionId));
            case OFFICE -> safe.officeId() != null && safe.officeId() > 0 && safe.officeId().equals(defaultLong(officeId));
            case CUSTOM -> safe.hasCustomUsers() && safe.customUserIds().contains(userId);
            case SELF -> safe.userId() != null && safe.userId().equals(userId);
        };
        if (!allowed) {
            throw new BusinessException(403, "data permission denied");
        }
    }

    private DataPermission safePermission(DataPermission permission) {
        return permission == null ? DataPermission.self(0L) : permission;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }
}
