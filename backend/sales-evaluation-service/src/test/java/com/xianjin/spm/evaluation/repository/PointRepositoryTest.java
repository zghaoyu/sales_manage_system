package com.xianjin.spm.evaluation.repository;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.entity.PointDetail;
import com.xianjin.spm.evaluation.entity.PointSummary;
import com.xianjin.spm.evaluation.mapper.PointDetailMapper;
import com.xianjin.spm.evaluation.mapper.PointSummaryMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PointRepositoryTest {
    private final PointDetailMapper pointDetailMapper = mock(PointDetailMapper.class);
    private final PointSummaryMapper pointSummaryMapper = mock(PointSummaryMapper.class);
    private final PointRepository repository = new PointRepository(pointDetailMapper, pointSummaryMapper);

    @Test
    void issueScorePointShouldInsertDetailAndIncreaseSummary() {
        PointSummary summary = new PointSummary();
        summary.setId(1L);
        summary.setPointPeriod("2026-W25");
        summary.setUserId(6L);
        summary.setEmployeeNo("SD001");
        summary.setEarnedPoints(new BigDecimal("10.00"));
        summary.setDeductedPoints(BigDecimal.ZERO);
        summary.setTotalPoints(new BigDecimal("10.00"));
        summary.setDetailCount(1);
        when(pointDetailMapper.selectCount(any())).thenReturn(0L);
        when(pointSummaryMapper.selectOne(any())).thenReturn(summary);
        ScoreSubmission submission = new ScoreSubmission(20L, 1, "2026-W25", 6L,
                "SD001", 10L, 100L, new BigDecimal("82.50"), true);

        repository.issueScorePoint(submission);

        ArgumentCaptor<PointDetail> detailCaptor = ArgumentCaptor.forClass(PointDetail.class);
        verify(pointDetailMapper).insert(detailCaptor.capture());
        PointDetail detail = detailCaptor.getValue();
        assertThat(detail.getPointNo()).isEqualTo("PT-SCORE-20");
        assertThat(detail.getEmployeeNo()).isEqualTo("SD001");
        assertThat(detail.getPointPeriod()).isEqualTo("2026-W25");
        assertThat(detail.getPointType()).isEqualTo("SCORE");
        assertThat(detail.getBizType()).isEqualTo("WORK_SCORE");
        assertThat(detail.getBizId()).isEqualTo(20L);
        assertThat(detail.getSourceScoreId()).isEqualTo(20L);
        assertThat(detail.getPointValue()).isEqualByComparingTo("82.50");

        ArgumentCaptor<PointSummary> summaryCaptor = ArgumentCaptor.forClass(PointSummary.class);
        verify(pointSummaryMapper).updateById(summaryCaptor.capture());
        PointSummary updated = summaryCaptor.getValue();
        assertThat(updated.getEarnedPoints()).isEqualByComparingTo("92.50");
        assertThat(updated.getTotalPoints()).isEqualByComparingTo("92.50");
        assertThat(updated.getDetailCount()).isEqualTo(2);
    }

    @Test
    void issueScorePointShouldBeIdempotentByScoreId() {
        when(pointDetailMapper.selectCount(any())).thenReturn(1L);
        ScoreSubmission submission = new ScoreSubmission(20L, 1, "2026-W25", 6L,
                "SD001", 10L, 100L, new BigDecimal("82.50"), true);

        Long detailId = repository.issueScorePoint(submission);

        assertThat(detailId).isZero();
        verify(pointDetailMapper, never()).insert(any(PointDetail.class));
        verify(pointSummaryMapper, never()).insert(any(PointSummary.class));
        verify(pointSummaryMapper, never()).updateById(any(PointSummary.class));
    }

    @Test
    void issueScorePointShouldRejectMissingEmployeeNo() {
        when(pointDetailMapper.selectCount(any())).thenReturn(0L);
        ScoreSubmission submission = new ScoreSubmission(20L, 1, "2026-W25", 6L,
                "", 10L, 100L, new BigDecimal("82.50"), true);

        assertThatThrownBy(() -> repository.issueScorePoint(submission))
                .isInstanceOf(BusinessException.class)
                .hasMessage("employeeNo is required");
        verify(pointDetailMapper, never()).insert(any(PointDetail.class));
    }
}
