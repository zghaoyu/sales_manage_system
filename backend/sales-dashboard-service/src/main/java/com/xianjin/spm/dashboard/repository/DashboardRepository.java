package com.xianjin.spm.dashboard.repository;

import com.xianjin.spm.dashboard.dto.ChairmanSalesOverviewResponse;
import com.xianjin.spm.dashboard.dto.DivisionDailyReportResponse;
import com.xianjin.spm.dashboard.dto.DivisionDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeRankingResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeResponse;
import com.xianjin.spm.dashboard.dto.DivisionUserResponse;
import com.xianjin.spm.dashboard.dto.DivisionWeeklyReportResponse;
import com.xianjin.spm.dashboard.dto.OfficeManagerDashboardResponse;
import com.xianjin.spm.dashboard.dto.RiskWarningResponse;
import com.xianjin.spm.dashboard.dto.TeamMemberResponse;
import com.xianjin.spm.dashboard.mapper.DashboardMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DashboardMapper dashboardMapper;

    public DashboardRepository(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    public BigDecimal avgTargetRateByUser(Long userId) {
        return defaultDecimal(dashboardMapper.avgTargetRateByUser(userId));
    }

    public BigDecimal avgTargetRateByOffice(Long officeId) {
        return defaultDecimal(dashboardMapper.avgTargetRateByOffice(officeId));
    }

    public Long countUserTodo(Long userId) {
        return defaultLong(dashboardMapper.countPendingPlansByUser(userId))
                + defaultLong(dashboardMapper.countPendingResultsByUser(userId));
    }

    public OfficeManagerDashboardResponse officeManagerDashboard(Long officeId) {
        return new OfficeManagerDashboardResponse(
                officeId == null || officeId <= 0 ? "全部办事处" : "办事处-" + officeId,
                defaultLong(dashboardMapper.countTeamMembers(officeId)),
                defaultLong(dashboardMapper.countPendingPlansByOffice(officeId)),
                defaultLong(dashboardMapper.countPendingResultsByOffice(officeId)),
                avgTargetRateByOffice(officeId));
    }

    public List<TeamMemberResponse> findTeamMembers(Long officeId) {
        return dashboardMapper.findTeamMembers(officeId);
    }

    public DivisionDirectorDashboardResponse divisionDirectorDashboard(Long divisionId) {
        Long safeDivisionId = divisionId == null ? 0L : divisionId;
        return new DivisionDirectorDashboardResponse(
                safeDivisionId,
                defaultLong(dashboardMapper.countTargetsByDivision(safeDivisionId)),
                defaultLong(dashboardMapper.countProcessByDivision(safeDivisionId)),
                defaultLong(dashboardMapper.countPendingPlansByDivision(safeDivisionId)),
                defaultLong(dashboardMapper.countPendingResultsByDivision(safeDivisionId)),
                defaultDecimal(dashboardMapper.avgTargetRateByDivision(safeDivisionId)));
    }

    public DivisionDirectorDashboardResponse marketingDashboard() {
        return new DivisionDirectorDashboardResponse(
                0L,
                defaultLong(dashboardMapper.countTargets()),
                defaultLong(dashboardMapper.countProcess()),
                defaultLong(dashboardMapper.countPendingPlans()),
                defaultLong(dashboardMapper.countPendingResults()),
                defaultDecimal(dashboardMapper.avgTargetRate()));
    }

    public List<DivisionOfficeRankingResponse> divisionOfficeRanking(Long divisionId) {
        return dashboardMapper.findDivisionOfficeRanking(divisionId == null ? 0L : divisionId);
    }

    public DivisionUserResponse userProfile(Long userId) {
        return dashboardMapper.findUserProfile(userId == null ? 0L : userId);
    }

    public List<DivisionOfficeResponse> divisionOffices(Long divisionId) {
        return dashboardMapper.findDivisionOffices(divisionId == null ? 0L : divisionId);
    }

    public List<DivisionUserResponse> divisionManagers(Long divisionId, Long officeId, String keyword) {
        return dashboardMapper.findDivisionUsersByRole(
                divisionId == null ? 0L : divisionId,
                "ROLE_OFFICE_MANAGER",
                officeId == null ? 0L : officeId,
                keyword);
    }

    public List<DivisionUserResponse> divisionSalesDirectors(Long divisionId, Long officeId, String keyword) {
        return dashboardMapper.findDivisionUsersByRole(
                divisionId == null ? 0L : divisionId,
                "ROLE_SALES_DIRECTOR",
                officeId == null ? 0L : officeId,
                keyword);
    }

    public List<DivisionDailyReportResponse> divisionDailyReports(Long divisionId, Long officeId, Long userId) {
        return dashboardMapper.findDivisionDailyReports(
                divisionId == null ? 0L : divisionId,
                officeId == null ? 0L : officeId,
                userId == null ? 0L : userId);
    }

    public List<DivisionWeeklyReportResponse> divisionWeeklyReports(Long divisionId, Long officeId, Long userId) {
        return dashboardMapper.findDivisionWeeklyReports(
                divisionId == null ? 0L : divisionId,
                officeId == null ? 0L : officeId,
                userId == null ? 0L : userId);
    }

    public ChairmanSalesOverviewResponse chairmanSalesOverview() {
        return new ChairmanSalesOverviewResponse(
                defaultDecimal(dashboardMapper.sumSalesAmount()),
                defaultDecimal(dashboardMapper.avgTargetRate()),
                defaultLong(dashboardMapper.countDivisions()),
                defaultLong(dashboardMapper.countRisks()),
                LocalDateTime.now().format(DATE_TIME_FMT));
    }

    public List<RiskWarningResponse> chairmanRiskWarnings() {
        List<RiskWarningResponse> warnings = new ArrayList<>();
        Long risks = defaultLong(dashboardMapper.countRisks());
        if (risks > 0) {
            warnings.add(new RiskWarningResponse("PROCESS", "ORANGE", "存在待处理计划或异常结果"));
        }
        return warnings;
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }
}
