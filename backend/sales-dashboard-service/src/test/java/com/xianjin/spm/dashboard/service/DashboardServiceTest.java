package com.xianjin.spm.dashboard.service;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.dashboard.dto.DivisionCurrentProfileResponse;
import com.xianjin.spm.dashboard.dto.DivisionDataScopeResponse;
import com.xianjin.spm.dashboard.dto.DivisionDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.MarketingDashboardResponse;
import com.xianjin.spm.dashboard.dto.MonthlyTargetFeignResponse;
import com.xianjin.spm.dashboard.dto.SalesDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.ScoreFeignResponse;
import com.xianjin.spm.dashboard.feign.EvaluationFeignClient;
import com.xianjin.spm.dashboard.feign.ProcessFeignClient;
import com.xianjin.spm.dashboard.feign.TargetFeignClient;
import com.xianjin.spm.dashboard.repository.DashboardRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 驾驶舱服务单元测试，锁定 Feign 优先和 Repository 回退策略。
 */
class DashboardServiceTest {
    private final DashboardRepository repository = mock(DashboardRepository.class);
    private final TargetFeignClient targetFeignClient = mock(TargetFeignClient.class);
    private final ProcessFeignClient processFeignClient = mock(ProcessFeignClient.class);
    private final EvaluationFeignClient evaluationFeignClient = mock(EvaluationFeignClient.class);
    private final DashboardService service = new DashboardService(
            repository, targetFeignClient, processFeignClient, evaluationFeignClient);

    @Test
    void salesDirectorDashboardShouldUseFeignDataWhenAvailable() {
        when(targetFeignClient.monthlyTargets(null, null, null, 6L, null, 2))
                .thenReturn(ApiResponse.success(List.of(
                        target(new BigDecimal("80.00")),
                        target(new BigDecimal("90.00")))));
        when(evaluationFeignClient.myScore("6"))
                .thenReturn(ApiResponse.success(List.of(score(new BigDecimal("88.50")))));
        when(processFeignClient.myWorkPlans("6"))
                .thenReturn(ApiResponse.success(List.of(Map.of("id", 1), Map.of("id", 2))));

        SalesDirectorDashboardResponse response = service.salesDirectorDashboard(6L);

        assertThat(response.targetRate()).isEqualByComparingTo("85.00");
        assertThat(response.score()).isEqualByComparingTo("88.50");
        assertThat(response.todoCount()).isEqualTo(2L);
    }

    @Test
    void salesDirectorDashboardShouldFallbackToRepositoryWhenFeignFails() {
        when(targetFeignClient.monthlyTargets(null, null, null, 6L, null, 2))
                .thenThrow(new IllegalStateException("feign down"));
        when(processFeignClient.myWorkPlans("6"))
                .thenThrow(new IllegalStateException("feign down"));
        when(repository.avgTargetRateByUser(6L)).thenReturn(new BigDecimal("76.123"));
        when(repository.countUserTodo(6L)).thenReturn(5L);

        SalesDirectorDashboardResponse response = service.salesDirectorDashboard(6L);

        assertThat(response.targetRate()).isEqualByComparingTo("76.12");
        assertThat(response.todoCount()).isEqualTo(5L);
        verify(repository).avgTargetRateByUser(6L);
        verify(repository).countUserTodo(6L);
    }

    @Test
    void divisionCurrentProfileShouldAllowDivisionDirectorOnly() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());

        DivisionCurrentProfileResponse response = service.divisionCurrentProfile(
                6L, "刘总", "ROLE_DIVISION_DIRECTOR", permission);

        assertThat(response.entryAllowed()).isTrue();
        assertThat(response.roleCode()).isEqualTo("ROLE_DIVISION_DIRECTOR");
        assertThat(response.divisionId()).isEqualTo(10L);
    }

    @Test
    void divisionCurrentProfileShouldRejectUnknownRole() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());

        DivisionCurrentProfileResponse response = service.divisionCurrentProfile(
                6L, "张三", "ROLE_SALES_DIRECTOR", permission);

        assertThat(response.entryAllowed()).isFalse();
        assertThat(response.roleCode()).isEqualTo("ROLE_UNKNOWN");
    }

    @Test
    void divisionDataScopeShouldExposeDivisionVisibility() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());

        DivisionDataScopeResponse response = service.divisionDataScope(6L, permission);

        assertThat(response.targetVisible()).isTrue();
        assertThat(response.targetAdjustmentApprovable()).isTrue();
    }

    @Test
    void marketingDashboardShouldUseDivisionWhenScoped() {
        DataPermission permission = new DataPermission(3L, DataScope.DIVISION, 10L, 0L, List.of());
        when(repository.divisionDirectorDashboard(10L))
                .thenReturn(new DivisionDirectorDashboardResponse(10L, 3L, 4L, 1L, 2L, BigDecimal.TEN));

        MarketingDashboardResponse response = service.marketingDashboard(permission);

        assertThat(response.targetCount()).isEqualTo(3L);
        assertThat(response.dataScope()).isEqualTo("DIVISION");
        verify(repository).divisionDirectorDashboard(10L);
    }

    @Test
    void marketingDashboardShouldUseGlobalSummaryWhenMarketingScoped() {
        DataPermission permission = new DataPermission(3L, DataScope.MARKETING, 0L, 0L, List.of());
        when(repository.marketingDashboard())
                .thenReturn(new DivisionDirectorDashboardResponse(0L, 30L, 40L, 10L, 20L, BigDecimal.TEN));

        MarketingDashboardResponse response = service.marketingDashboard(permission);

        assertThat(response.targetCount()).isEqualTo(30L);
        assertThat(response.processCount()).isEqualTo(40L);
        assertThat(response.dataScope()).isEqualTo("MARKETING");
        verify(repository).marketingDashboard();
    }

    private MonthlyTargetFeignResponse target(BigDecimal achievementRate) {
        return new MonthlyTargetFeignResponse(1L, "2026-06", 1L, 1L, 6L, 1L,
                BigDecimal.TEN, BigDecimal.ONE, achievementRate, 2);
    }

    private ScoreFeignResponse score(BigDecimal finalScore) {
        return new ScoreFeignResponse(1L, 1, "2026-W25", 6L,
                finalScore, finalScore, 1);
    }
}
