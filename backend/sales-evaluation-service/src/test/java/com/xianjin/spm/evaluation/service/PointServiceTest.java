package com.xianjin.spm.evaluation.service;

import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.repository.PointRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PointServiceTest {
    private final PointRepository repository = mock(PointRepository.class);
    private final PointService service = new PointService(repository);

    @Test
    void issueScorePointsShouldSkipExistingScoreSubmission() {
        ScoreSubmission duplicate = new ScoreSubmission(20L, 1, "2026-W25", 6L,
                "SD001", 10L, 100L, new BigDecimal("82.50"), false);

        Long pointDetailId = service.issueScorePoints(duplicate);

        assertThat(pointDetailId).isZero();
        verify(repository, never()).issueScorePoint(duplicate);
    }
}
