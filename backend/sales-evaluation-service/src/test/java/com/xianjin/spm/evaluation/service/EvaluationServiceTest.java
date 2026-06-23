package com.xianjin.spm.evaluation.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.evaluation.dto.EvaluationCreateRequest;
import com.xianjin.spm.evaluation.dto.EvaluationResponse;
import com.xianjin.spm.evaluation.dto.ScoreResponse;
import com.xianjin.spm.evaluation.dto.ScoreRuleResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.dto.ScoreSubmitRequest;
import com.xianjin.spm.evaluation.entity.SysUserSnapshot;
import com.xianjin.spm.evaluation.entity.WorkResultSnapshot;
import com.xianjin.spm.evaluation.repository.EvaluationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * EvaluationService 单元测试。
 */
class EvaluationServiceTest {
    private final EvaluationRepository repository = mock(EvaluationRepository.class);
    private final PointService pointService = mock(PointService.class);
    private final EvaluationService service = new EvaluationService(repository, pointService);

    @Test
    void myEvaluationsShouldThrowWhenUserIdMissing() {
        assertThatThrownBy(() -> service.myEvaluations(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void myEvaluationsShouldDelegateToRepository() {
        when(repository.findEvaluationsByUser(6L)).thenReturn(List.of(evaluation()));
        when(repository.findEvaluationsByScope(DataPermission.self(6L))).thenReturn(List.of(evaluation()));

        List<EvaluationResponse> result = service.myEvaluations(6L);

        assertThat(result).hasSize(1);
        verify(repository).findEvaluationsByScope(DataPermission.self(6L));
    }

    @Test
    void myScoresShouldDelegateToRepository() {
        when(repository.findScoresByScope(DataPermission.self(6L))).thenReturn(List.of(score()));

        List<ScoreResponse> result = service.myScores(6L);

        assertThat(result).hasSize(1);
        verify(repository).findScoresByScope(DataPermission.self(6L));
    }

    @Test
    void scoreRulesShouldPassRuleType() {
        when(repository.findEnabledScoreRules(1)).thenReturn(List.of(rule()));

        List<ScoreRuleResponse> result = service.scoreRules(1);

        assertThat(result).hasSize(1);
        verify(repository).findEnabledScoreRules(1);
    }

    @Test
    void createEvaluationShouldValidateAndDelegate() {
        EvaluationCreateRequest request = evaluationCreateRequest();
        WorkResultSnapshot result = approvedResult();
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkResultSnapshot(1L)).thenReturn(result);
        when(repository.hasActiveEvaluation(1L)).thenReturn(false);
        when(repository.createEvaluation(request, result)).thenReturn(10L);

        assertThat(service.createEvaluation(request, permission)).isEqualTo(10L);
        verify(repository).createEvaluation(request, result);
    }

    @Test
    void createEvaluationShouldRejectMissingDate() {
        EvaluationCreateRequest request = new EvaluationCreateRequest(1L, 2L, 6L, 5L,
                null, "优点", "问题", "建议", "要求", "评价", 0);

        assertThatThrownBy(() -> service.createEvaluation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("evaluationDate is required");
    }

    @Test
    void createEvaluationShouldRejectUnapprovedResult() {
        EvaluationCreateRequest request = evaluationCreateRequest();
        WorkResultSnapshot result = approvedResult();
        result.setAuditStatus(0);
        when(repository.findWorkResultSnapshot(1L)).thenReturn(result);

        assertThatThrownBy(() -> service.createEvaluation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("workResult is not approved");
    }

    @Test
    void createEvaluationShouldRejectDuplicateResult() {
        EvaluationCreateRequest request = evaluationCreateRequest();
        WorkResultSnapshot result = approvedResult();
        when(repository.findWorkResultSnapshot(1L)).thenReturn(result);
        when(repository.hasActiveEvaluation(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.createEvaluation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("workResult already evaluated");
    }

    @Test
    void submitScoreShouldValidateAndDelegate() {
        ScoreSubmitRequest request = scoreSubmitRequest();
        SysUserSnapshot user = userSnapshot();
        ScoreSubmission submission = scoreSubmission(true);
        when(repository.findUserSnapshot(6L)).thenReturn(user);
        when(repository.submitScore(request, user)).thenReturn(submission);

        assertThat(service.submitScore(request)).isEqualTo(20L);
        verify(repository).submitScore(request, user);
        verify(pointService).issueScorePoints(submission);
    }

    @Test
    void submitScoreShouldRejectMissingPeriodCode() {
        ScoreSubmitRequest request = new ScoreSubmitRequest(1, "", 6L, 5L,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, "ok");

        assertThatThrownBy(() -> service.submitScore(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("periodCode is required");
    }

    private EvaluationResponse evaluation() {
        return new EvaluationResponse(1L, 1001L, 2001L, 6L, 5L, LocalDate.of(2026, 6, 18),
                "计划清晰", "终端数量不足", "补充原因", "完成剩余终端", "整体到位", 0, 1);
    }

    private ScoreResponse score() {
        return new ScoreResponse(1L, 1, "2026-W25", 6L, new BigDecimal("88.00"),
                new BigDecimal("82.00"), new BigDecimal("90.00"), new BigDecimal("85.00"),
                new BigDecimal("86.25"), new BigDecimal("86.00"), 1);
    }

    private ScoreRuleResponse rule() {
        return new ScoreRuleResponse(1L, "PLAN_COMPLETENESS", "计划完整性", 1,
                new BigDecimal("0.2000"), "planScore*0.2", 1,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
    }

    private EvaluationCreateRequest evaluationCreateRequest() {
        return new EvaluationCreateRequest(1L, 2L, 6L, 5L, LocalDate.of(2026, 6, 19),
                "优点", "问题", "建议", "要求", "评价", 0);
    }

    private ScoreSubmitRequest scoreSubmitRequest() {
        return new ScoreSubmitRequest(1, "2026-W25", 6L, 5L,
                new BigDecimal("80"), new BigDecimal("81"), new BigDecimal("82"), new BigDecimal("83"),
                new BigDecimal("84"), new BigDecimal("85"), new BigDecimal("82.50"),
                BigDecimal.ZERO, new BigDecimal("82.50"), "稳定");
    }

    private WorkResultSnapshot approvedResult() {
        WorkResultSnapshot result = new WorkResultSnapshot();
        result.setId(1L);
        result.setPlanId(2L);
        result.setUserId(6L);
        result.setDivisionId(10L);
        result.setOfficeId(100L);
        result.setAuditStatus(1);
        return result;
    }

    private SysUserSnapshot userSnapshot() {
        SysUserSnapshot user = new SysUserSnapshot();
        user.setId(6L);
        user.setEmployeeNo("SD001");
        user.setDivisionId(10L);
        user.setOfficeId(100L);
        return user;
    }

    private ScoreSubmission scoreSubmission(boolean created) {
        return new ScoreSubmission(20L, 1, "2026-W25", 6L, "SD001", 10L, 100L, new BigDecimal("82.50"), created);
    }
}
