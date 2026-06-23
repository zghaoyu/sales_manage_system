package com.xianjin.spm.dashboard.service;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.dashboard.dto.ChairmanSalesOverviewResponse;
import com.xianjin.spm.dashboard.dto.DivisionCurrentProfileResponse;
import com.xianjin.spm.dashboard.dto.DivisionDailyReportResponse;
import com.xianjin.spm.dashboard.dto.DivisionDataScopeResponse;
import com.xianjin.spm.dashboard.dto.DivisionDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.DivisionEntryConfigResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeRankingResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeResponse;
import com.xianjin.spm.dashboard.dto.DivisionUserResponse;
import com.xianjin.spm.dashboard.dto.DivisionWeeklyReportResponse;
import com.xianjin.spm.dashboard.dto.MarketingDashboardResponse;
import com.xianjin.spm.dashboard.dto.MonthlyTargetFeignResponse;
import com.xianjin.spm.dashboard.dto.OfficeManagerDashboardResponse;
import com.xianjin.spm.dashboard.dto.RiskWarningResponse;
import com.xianjin.spm.dashboard.dto.SalesDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.ScoreFeignResponse;
import com.xianjin.spm.dashboard.dto.TeamMemberResponse;
import com.xianjin.spm.dashboard.feign.EvaluationFeignClient;
import com.xianjin.spm.dashboard.feign.ProcessFeignClient;
import com.xianjin.spm.dashboard.feign.TargetFeignClient;
import com.xianjin.spm.dashboard.repository.DashboardRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final DashboardRepository dashboardRepository;
    private final TargetFeignClient targetFeignClient;
    private final ProcessFeignClient processFeignClient;
    private final EvaluationFeignClient evaluationFeignClient;

    public DashboardService(DashboardRepository dashboardRepository,
                            TargetFeignClient targetFeignClient,
                            ProcessFeignClient processFeignClient,
                            EvaluationFeignClient evaluationFeignClient) {
        this.dashboardRepository = dashboardRepository;
        this.targetFeignClient = targetFeignClient;
        this.processFeignClient = processFeignClient;
        this.evaluationFeignClient = evaluationFeignClient;
    }

    public SalesDirectorDashboardResponse salesDirectorDashboard(Long userId) {
        Long currentUserId = userId == null ? 0L : userId;
        BigDecimal targetRate = targetRateFromFeign(currentUserId);
        if (targetRate == null) {
            targetRate = dashboardRepository.avgTargetRateByUser(currentUserId);
        }
        BigDecimal score = scoreFromFeign(currentUserId);
        Long todoCount = todoCountFromFeign(currentUserId);
        if (todoCount == null) {
            todoCount = dashboardRepository.countUserTodo(currentUserId);
        }
        return new SalesDirectorDashboardResponse(
                scale(targetRate),
                scale(score),
                todoCount,
                targetRate.compareTo(new BigDecimal("80")) < 0 ? "目标达成率偏低，建议优先推进重点客户" : "过程表现稳定，继续跟进重点项目");
    }

    public OfficeManagerDashboardResponse officeManagerDashboard(Long officeId) {
        return dashboardRepository.officeManagerDashboard(officeId == null ? 0L : officeId);
    }

    public List<TeamMemberResponse> teamMembers(Long officeId) {
        return dashboardRepository.findTeamMembers(officeId == null ? 0L : officeId);
    }

    public DivisionDirectorDashboardResponse divisionDirectorDashboard(Long divisionId) {
        return dashboardRepository.divisionDirectorDashboard(divisionId == null ? 0L : divisionId);
    }

    public List<DivisionOfficeRankingResponse> divisionOfficeRanking(Long divisionId) {
        return dashboardRepository.divisionOfficeRanking(divisionId == null ? 0L : divisionId);
    }

    public DivisionCurrentProfileResponse divisionCurrentProfile(Long userId, String username,
                                                                 String roleCodes, DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        DivisionUserResponse userProfile = dashboardRepository.userProfile(safePermission.userId());
        boolean roleAllowed = hasRole(roleCodes, "ROLE_DIVISION_DIRECTOR");
        boolean entryAllowed = roleAllowed && isDivisionScope(safePermission);
        return new DivisionCurrentProfileResponse(
                safePermission.userId(),
                userProfile == null ? "" : userProfile.employeeNo(),
                userProfile == null ? blankToDefault(username, "事业部总监") : blankToDefault(userProfile.username(), username),
                roleAllowed ? "ROLE_DIVISION_DIRECTOR" : "ROLE_UNKNOWN",
                roleAllowed ? "事业部总监" : "未授权角色",
                userProfile == null ? "" : userProfile.positionName(),
                safePermission.divisionId(),
                userProfile == null ? "" : userProfile.divisionName(),
                userProfile == null ? 0L : userProfile.officeId(),
                userProfile == null ? "" : userProfile.officeName(),
                userProfile == null ? 0L : userProfile.managerUserId(),
                userProfile == null ? "" : userProfile.managerName(),
                safePermission.scope().name(),
                entryAllowed);
    }

    public DivisionDataScopeResponse divisionDataScope(Long userId, DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        boolean divisionScope = isDivisionScope(safePermission);
        return new DivisionDataScopeResponse(
                safePermission.userId(),
                safePermission.scope().name(),
                safePermission.divisionId(),
                safePermission.officeId(),
                safePermission.customUserIds(),
                divisionScope,
                divisionScope,
                divisionScope,
                divisionScope);
    }

    public DivisionEntryConfigResponse divisionEntryConfig(String entryType) {
        String type = blankToDefault(entryType, "H5").toUpperCase();
        String defaultPath = "PC".equals(type) ? "/division-director" : "/pages/division-director/h5/index";
        return new DivisionEntryConfigResponse(
                type,
                defaultPath,
                true,
                true,
                List.of("首页", "办事处", "目标", "我的"));
    }

    public List<DivisionOfficeResponse> divisionOffices(Long userId, DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        if (!isDivisionScope(safePermission)) {
            return List.of();
        }
        return dashboardRepository.divisionOffices(safePermission.divisionId());
    }

    public List<DivisionUserResponse> divisionManagers(Long userId, Long officeId, String keyword,
                                                       DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        if (!isDivisionScope(safePermission)) {
            return List.of();
        }
        return dashboardRepository.divisionManagers(safePermission.divisionId(), officeId, keyword);
    }

    public List<DivisionUserResponse> divisionSalesDirectors(Long userId, Long officeId, String keyword,
                                                             DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        if (!isDivisionScope(safePermission)) {
            return List.of();
        }
        return dashboardRepository.divisionSalesDirectors(safePermission.divisionId(), officeId, keyword);
    }

    public List<DivisionDailyReportResponse> divisionDailyReports(Long userId, Long officeId, Long memberUserId,
                                                                  DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        if (!isDivisionScope(safePermission)) {
            return List.of();
        }
        return dashboardRepository.divisionDailyReports(safePermission.divisionId(), officeId, memberUserId);
    }

    public List<DivisionWeeklyReportResponse> divisionWeeklyReports(Long userId, Long officeId, Long memberUserId,
                                                                    DataPermission permission) {
        DataPermission safePermission = safePermission(userId, permission);
        if (!isDivisionScope(safePermission)) {
            return List.of();
        }
        return dashboardRepository.divisionWeeklyReports(safePermission.divisionId(), officeId, memberUserId);
    }

    public MarketingDashboardResponse marketingDashboard(DataPermission permission) {
        DataPermission safePermission = permission == null
                ? new DataPermission(0L, DataScope.MARKETING, 0L, 0L, List.of())
                : permission;
        Long divisionId = safePermission.scope() == DataScope.DIVISION ? safePermission.divisionId() : 0L;
        DivisionDirectorDashboardResponse summary = safePermission.scope() == DataScope.DIVISION
                ? dashboardRepository.divisionDirectorDashboard(divisionId == null ? 0L : divisionId)
                : dashboardRepository.marketingDashboard();
        return new MarketingDashboardResponse(
                summary.targetCount(),
                summary.processCount(),
                summary.pendingPlanCount(),
                summary.pendingResultCount(),
                scale(summary.avgTargetRate()),
                safePermission.scope().name(),
                safePermission.divisionId(),
                safePermission.officeId());
    }

    public ChairmanSalesOverviewResponse chairmanSalesOverview() {
        return dashboardRepository.chairmanSalesOverview();
    }

    public List<RiskWarningResponse> chairmanRiskWarnings() {
        return dashboardRepository.chairmanRiskWarnings();
    }

    private BigDecimal targetRateFromFeign(Long userId) {
        try {
            ApiResponse<List<MonthlyTargetFeignResponse>> response =
                    targetFeignClient.monthlyTargets(null, null, null, userId, null, 2);
            if (response == null || response.data() == null || response.data().isEmpty()) {
                return null;
            }
            BigDecimal total = response.data().stream()
                    .map(MonthlyTargetFeignResponse::achievementRate)
                    .filter(v -> v != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return total.divide(BigDecimal.valueOf(response.data().size()), 4, RoundingMode.HALF_UP);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private BigDecimal scoreFromFeign(Long userId) {
        try {
            ApiResponse<List<ScoreFeignResponse>> response = evaluationFeignClient.myScore(String.valueOf(userId));
            if (response == null || response.data() == null || response.data().isEmpty()) {
                return BigDecimal.ZERO;
            }
            BigDecimal finalScore = response.data().get(0).finalScore();
            return finalScore == null ? BigDecimal.ZERO : finalScore;
        } catch (RuntimeException ignored) {
            return BigDecimal.ZERO;
        }
    }

    private Long todoCountFromFeign(Long userId) {
        try {
            ApiResponse<List<Map<String, Object>>> response = processFeignClient.myWorkPlans(String.valueOf(userId));
            if (response == null || response.data() == null) {
                return null;
            }
            return (long) response.data().size();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private BigDecimal scale(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private DataPermission safePermission(Long userId, DataPermission permission) {
        if (permission != null) {
            return permission;
        }
        return new DataPermission(userId == null ? 0L : userId, DataScope.SELF, 0L, 0L, List.of());
    }

    private boolean hasRole(String roleCodes, String expectedRole) {
        if (roleCodes == null || roleCodes.isBlank()) {
            return false;
        }
        return List.of(roleCodes.split(",")).stream()
                .map(String::trim)
                .anyMatch(expectedRole::equals);
    }

    private String blankToDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private boolean isDivisionScope(DataPermission permission) {
        return permission != null
                && (permission.scope() == DataScope.DIVISION
                    || permission.scope() == DataScope.CUSTOM
                    || permission.scope() == DataScope.ALL)
                && permission.divisionId() != null
                && permission.divisionId() > 0;
    }
}
