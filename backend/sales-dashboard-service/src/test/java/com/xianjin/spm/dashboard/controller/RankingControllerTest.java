package com.xianjin.spm.dashboard.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.MyRankResponse;
import com.xianjin.spm.dashboard.dto.RankingRefreshResponse;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import com.xianjin.spm.dashboard.service.RankingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RankingControllerTest {
    private final RankingService service = mock(RankingService.class);
    private final RankingController controller = new RankingController(service);

    @Test
    void refreshShouldParseOperatorId() {
        RankingRefreshResponse refresh = new RankingRefreshResponse("2026-06", "POINT", LocalDate.now(), 3);
        when(service.refresh("2026-06", "POINT", 3L)).thenReturn(refresh);

        ApiResponse<RankingRefreshResponse> response = controller.refresh("2026-06", "POINT", "3");

        assertThat(response.data().refreshedCount()).isEqualTo(3);
        verify(service).refresh("2026-06", "POINT", 3L);
    }

    @Test
    void listShouldBuildOfficePermissionFromHeaders() {
        PageResult<RankingResponse> page = new PageResult<>(1, 1, 20, List.of(rank()));
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.list(eq("2026-06"), eq(null), eq(null), eq(1), eq(20), eq(permission))).thenReturn(page);

        ApiResponse<PageResult<RankingResponse>> response = controller.list(
                "2026-06", null, null, 1, 20, "5", "OFFICE", "10", "100", null);

        assertThat(response.data().records()).hasSize(1);
        verify(service).list("2026-06", null, null, 1, 20, permission);
    }

    @Test
    void myRankShouldBuildSelfPermissionByDefault() {
        DataPermission permission = DataPermission.self(6L);
        when(service.myRank("2026-06", null, permission)).thenReturn(new MyRankResponse(true, rank()));

        ApiResponse<MyRankResponse> response = controller.myRank("2026-06", null, "6", null, null, null, null);

        assertThat(response.data().found()).isTrue();
        verify(service).myRank("2026-06", null, permission);
    }

    private RankingResponse rank() {
        return new RankingResponse(1L, "2026-06", "POINT", 1, 6L, "销售主任张三",
                100L, 1, BigDecimal.TEN, BigDecimal.ZERO, LocalDate.now());
    }
}
