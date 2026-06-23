package com.xianjin.spm.evaluation.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.evaluation.dto.EvaluationCreateRequest;
import com.xianjin.spm.evaluation.dto.EvaluationResponse;
import com.xianjin.spm.evaluation.dto.PointDetailResponse;
import com.xianjin.spm.evaluation.dto.PointSummaryResponse;
import com.xianjin.spm.evaluation.dto.ScoreResponse;
import com.xianjin.spm.evaluation.dto.ScoreRuleResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmitRequest;
import com.xianjin.spm.evaluation.service.EvaluationService;
import com.xianjin.spm.evaluation.service.PointService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * EvaluationController 契约测试，锁定统一响应结构与 X-User-Id 解析。
 */
class EvaluationControllerTest {
    private final EvaluationService service = mock(EvaluationService.class);
    private final PointService pointService = mock(PointService.class);
    private final EvaluationController controller = new EvaluationController(service, pointService);

    @Test
    void myEvaluationsShouldReturnApiResponse() {
        when(service.myEvaluations(DataPermission.self(6L))).thenReturn(List.of(evaluation()));

        ApiResponse<List<EvaluationResponse>> response = controller.myEvaluations("6", null, null, null, null);

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
        verify(service).myEvaluations(DataPermission.self(6L));
    }

    @Test
    void myScoreShouldReturnApiResponse() {
        when(service.myScores(DataPermission.self(6L))).thenReturn(List.of(score()));

        ApiResponse<List<ScoreResponse>> response = controller.myScore("6", null, null, null, null);

        assertThat(response.data()).hasSize(1);
        verify(service).myScores(DataPermission.self(6L));
    }

    @Test
    void scoreRulesShouldReturnApiResponse() {
        when(service.scoreRules(1)).thenReturn(List.<ScoreRuleResponse>of());

        ApiResponse<List<ScoreRuleResponse>> response = controller.scoreRules(1);

        assertThat(response.data()).isEmpty();
        verify(service).scoreRules(1);
    }

    @Test
    void createEvaluationShouldReturnId() {
        EvaluationCreateRequest request = new EvaluationCreateRequest(1L, 2L, 6L, 5L,
                LocalDate.of(2026, 6, 19), "优点", "问题", "建议", "要求", "评价", 0);
        when(service.createEvaluation(request, DataPermission.self(5L))).thenReturn(10L);

        ApiResponse<Map<String, Long>> response = controller.createEvaluation("5", null, null, null, null, request);

        assertThat(response.data()).containsEntry("id", 10L);
        verify(service).createEvaluation(request, DataPermission.self(5L));
    }

    @Test
    void submitScoreShouldReturnId() {
        ScoreSubmitRequest request = new ScoreSubmitRequest(1, "2026-W25", 6L, 5L,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, "ok");
        when(service.submitScore(request, DataPermission.self(5L))).thenReturn(20L);

        ApiResponse<Map<String, Long>> response = controller.submitScore("5", null, null, null, null, request);

        assertThat(response.data()).containsEntry("id", 20L);
        verify(service).submitScore(request, DataPermission.self(5L));
    }

    @Test
    void myPointSummaryShouldReturnApiResponse() {
        PointSummaryResponse summary = new PointSummaryResponse("2026-W25", 6L, "SD001", 10L, 100L,
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, 1, null);
        when(pointService.mySummary(DataPermission.self(6L))).thenReturn(summary);

        ApiResponse<PointSummaryResponse> response = controller.myPointSummary("6", null, null, null, null);

        assertThat(response.data().totalPoints()).isEqualByComparingTo("10");
        verify(pointService).mySummary(DataPermission.self(6L));
    }

    @Test
    void myPointDetailsShouldReturnApiResponse() {
        PointDetailResponse detail = new PointDetailResponse(1L, "PT-SCORE-20", 6L, "SD001", 10L, 100L,
                "2026-W25", LocalDate.of(2026, 6, 19), "SCORE", 1, BigDecimal.TEN,
                "WORK_SCORE", 20L, 20L, "score submitted", "score submitted");
        when(pointService.myDetails(DataPermission.self(6L))).thenReturn(List.of(detail));

        ApiResponse<List<PointDetailResponse>> response = controller.myPointDetails("6", null, null, null, null);

        assertThat(response.data()).hasSize(1);
        verify(pointService).myDetails(DataPermission.self(6L));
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
}
