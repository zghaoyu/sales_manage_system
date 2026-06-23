package com.xianjin.spm.dashboard.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.dashboard.dto.ChairmanSalesOverviewResponse;
import com.xianjin.spm.dashboard.dto.DivisionCurrentProfileResponse;
import com.xianjin.spm.dashboard.dto.DivisionDataScopeResponse;
import com.xianjin.spm.dashboard.dto.DivisionDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.DivisionEntryConfigResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeRankingResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeResponse;
import com.xianjin.spm.dashboard.dto.MarketingDashboardResponse;
import com.xianjin.spm.dashboard.dto.OfficeManagerDashboardResponse;
import com.xianjin.spm.dashboard.dto.RiskWarningResponse;
import com.xianjin.spm.dashboard.dto.SalesDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.TeamMemberResponse;
import com.xianjin.spm.dashboard.service.DashboardService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DashboardController 契约测试，锁定统一响应与用户/办事处头解析。
 */
class DashboardControllerTest {
    private final DashboardService service = mock(DashboardService.class);
    private final DashboardController controller = new DashboardController(service);

    @Test
    void salesDirectorDashboardShouldParseUserId() {
        when(service.salesDirectorDashboard(6L))
                .thenReturn(new SalesDirectorDashboardResponse(BigDecimal.ONE, BigDecimal.TEN, 2L, "ok"));

        ApiResponse<SalesDirectorDashboardResponse> response = controller.salesDirectorDashboard("6");

        assertThat(response.data().todoCount()).isEqualTo(2L);
        verify(service).salesDirectorDashboard(6L);
    }

    @Test
    void officeManagerDashboardShouldParseOfficeId() {
        when(service.officeManagerDashboard(8L))
                .thenReturn(new OfficeManagerDashboardResponse("办事处-8", 3L, 1L, 2L, BigDecimal.TEN));

        ApiResponse<OfficeManagerDashboardResponse> response = controller.officeManagerDashboard("8");

        assertThat(response.data().officeName()).isEqualTo("办事处-8");
        verify(service).officeManagerDashboard(8L);
    }

    @Test
    void teamMembersShouldFallbackOfficeIdToZero() {
        when(service.teamMembers(0L)).thenReturn(List.of(member()));

        ApiResponse<List<TeamMemberResponse>> response = controller.teamMembers("bad");

        assertThat(response.data()).hasSize(1);
        verify(service).teamMembers(0L);
    }

    @Test
    void divisionDirectorDashboardShouldParseDivisionId() {
        when(service.divisionDirectorDashboard(10L))
                .thenReturn(new DivisionDirectorDashboardResponse(10L, 3L, 4L, 1L, 2L, BigDecimal.TEN));

        ApiResponse<DivisionDirectorDashboardResponse> response = controller.divisionDirectorDashboard("10");

        assertThat(response.data().divisionId()).isEqualTo(10L);
        verify(service).divisionDirectorDashboard(10L);
    }

    @Test
    void divisionOfficeRankingShouldParseDivisionId() {
        when(service.divisionOfficeRanking(10L))
                .thenReturn(List.of(new DivisionOfficeRankingResponse(100L, "佛山办事处", 3L, BigDecimal.TEN, 1L, 2L)));

        ApiResponse<List<DivisionOfficeRankingResponse>> response = controller.divisionOfficeRanking("10");

        assertThat(response.data()).hasSize(1);
        verify(service).divisionOfficeRanking(10L);
    }

    @Test
    void divisionCurrentProfileShouldParsePermissionHeaders() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());
        when(service.divisionCurrentProfile(6L, "刘总", "ROLE_DIVISION_DIRECTOR", permission))
                .thenReturn(new DivisionCurrentProfileResponse(6L, "UAT_LXY", "刘总", "ROLE_DIVISION_DIRECTOR",
                        "事业部总监", "事业部总监", 10L, "夜经济事业二部", 0L, "",
                        0L, "", "DIVISION", true));

        ApiResponse<DivisionCurrentProfileResponse> response = controller.divisionCurrentProfile(
                "6", "刘总", "ROLE_DIVISION_DIRECTOR", null, "DIVISION", "10", null, null);

        assertThat(response.data().entryAllowed()).isTrue();
        verify(service).divisionCurrentProfile(6L, "刘总", "ROLE_DIVISION_DIRECTOR", permission);
    }

    @Test
    void divisionOfficesShouldParsePermissionHeaders() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());
        when(service.divisionOffices(6L, permission))
                .thenReturn(List.of(new DivisionOfficeResponse(101L, "福建办事处", 8L, "吴经理", 3L)));

        ApiResponse<List<DivisionOfficeResponse>> response = controller.divisionOffices(
                "6", "DIVISION", "10", null, null);

        assertThat(response.data()).hasSize(1);
        verify(service).divisionOffices(6L, permission);
    }

    @Test
    void divisionDataScopeShouldParsePermissionHeaders() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());
        when(service.divisionDataScope(6L, permission))
                .thenReturn(new DivisionDataScopeResponse(6L, "DIVISION", 10L, 0L, List.of(), true, true, true, true));

        ApiResponse<DivisionDataScopeResponse> response = controller.divisionDataScope(
                "6", "DIVISION", "10", null, null);

        assertThat(response.data().divisionId()).isEqualTo(10L);
        verify(service).divisionDataScope(6L, permission);
    }

    @Test
    void divisionEntryConfigShouldReturnApiResponse() {
        when(service.divisionEntryConfig("PC"))
                .thenReturn(new DivisionEntryConfigResponse("PC", "/division-director", true, true, List.of("目标查看")));

        ApiResponse<DivisionEntryConfigResponse> response = controller.divisionEntryConfig("PC");

        assertThat(response.data().defaultPath()).isEqualTo("/division-director");
        verify(service).divisionEntryConfig("PC");
    }

    @Test
    void marketingDashboardShouldParsePermissionHeaders() {
        DataPermission permission = new DataPermission(3L, DataScope.MARKETING, 0L, 0L, List.of());
        when(service.marketingDashboard(permission))
                .thenReturn(new MarketingDashboardResponse(3L, 4L, 1L, 2L, BigDecimal.TEN, "MARKETING", 0L, 0L));

        ApiResponse<MarketingDashboardResponse> response = controller.marketingDashboard(
                "3", "MARKETING", null, null, null);

        assertThat(response.data().dataScope()).isEqualTo("MARKETING");
        verify(service).marketingDashboard(permission);
    }

    @Test
    void chairmanSalesOverviewShouldReturnApiResponse() {
        when(service.chairmanSalesOverview())
                .thenReturn(new ChairmanSalesOverviewResponse(BigDecimal.TEN, BigDecimal.ONE, 2L, 1L, "2026-06-19 03:00:00"));

        ApiResponse<ChairmanSalesOverviewResponse> response = controller.chairmanSalesOverview();

        assertThat(response.data().divisionCount()).isEqualTo(2L);
        verify(service).chairmanSalesOverview();
    }

    @Test
    void chairmanRiskWarningsShouldReturnApiResponse() {
        when(service.chairmanRiskWarnings()).thenReturn(List.of(new RiskWarningResponse("PROCESS", "ORANGE", "risk")));

        ApiResponse<List<RiskWarningResponse>> response = controller.chairmanRiskWarnings();

        assertThat(response.data()).hasSize(1);
        verify(service).chairmanRiskWarnings();
    }

    private TeamMemberResponse member() {
        return new TeamMemberResponse(6L, "EMP001", "张三", "销售主任", BigDecimal.TEN);
    }
}
