package com.xianjin.spm.dashboard.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.MyRankResponse;
import com.xianjin.spm.dashboard.dto.RankingRefreshResponse;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import com.xianjin.spm.dashboard.repository.RankingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RankingServiceTest {
    private final RankingRepository repository = mock(RankingRepository.class);
    private final RankingService service = new RankingService(repository);

    @Test
    void refreshShouldDefaultPeriodAndRankingType() {
        when(repository.refreshSnapshots(any(), eq("POINT"), any(), eq(3L))).thenReturn(3);

        RankingRefreshResponse response = service.refresh(null, null, 3L);

        assertThat(response.rankingType()).isEqualTo("POINT");
        assertThat(response.refreshedCount()).isEqualTo(3);
        verify(repository).refreshSnapshots(eq(response.periodCode()), eq("POINT"), eq(response.snapshotDate()), eq(3L));
    }

    @Test
    void listShouldUseOfficePermission() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        PageResult<RankingResponse> page = new PageResult<>(1, 1, 20, List.of(rank(6L, 1)));
        when(repository.findRankings(eq("2026-06"), eq("POINT"), eq(1), eq(permission), any()))
                .thenReturn(page);

        PageResult<RankingResponse> response = service.list("2026-06", "point", null, null, null, permission);

        assertThat(response.records()).hasSize(1);
        verify(repository).findRankings(eq("2026-06"), eq("POINT"), eq(1), eq(permission), any());
    }

    @Test
    void myRankShouldReturnFoundWhenSnapshotExists() {
        DataPermission permission = DataPermission.self(6L);
        when(repository.findMyRank("2026-06", "POINT", 6L)).thenReturn(Optional.of(rank(6L, 2)));

        MyRankResponse response = service.myRank("2026-06", null, permission);

        assertThat(response.found()).isTrue();
        assertThat(response.ranking().rankNo()).isEqualTo(2);
    }

    @Test
    void listShouldRejectMissingUserContext() {
        DataPermission permission = DataPermission.self(0L);

        assertThatThrownBy(() -> service.list("2026-06", null, null, null, null, permission))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void listShouldRejectUnsupportedScopeType() {
        DataPermission permission = DataPermission.self(6L);

        assertThatThrownBy(() -> service.list("2026-06", null, 2, null, null, permission))
                .isInstanceOf(BusinessException.class)
                .hasMessage("unsupported ranking scope type");
    }

    private RankingResponse rank(Long userId, Integer rankNo) {
        return new RankingResponse(1L, "2026-06", "POINT", 1, userId, "销售主任张三",
                100L, rankNo, BigDecimal.TEN, BigDecimal.ZERO, LocalDate.now());
    }
}
