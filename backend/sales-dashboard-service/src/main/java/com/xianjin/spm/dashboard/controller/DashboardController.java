package com.xianjin.spm.dashboard.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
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
import com.xianjin.spm.dashboard.dto.OfficeManagerDashboardResponse;
import com.xianjin.spm.dashboard.dto.RiskWarningResponse;
import com.xianjin.spm.dashboard.dto.SalesDirectorDashboardResponse;
import com.xianjin.spm.dashboard.dto.TeamMemberResponse;
import com.xianjin.spm.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 驾驶舱聚合接口。
 */
@Tag(name = "驾驶舱", description = "销售主任、办事处经理、董事长大屏聚合接口")
@RestController
@RequestMapping("/api/v1")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "销售主任首页", description = "返回销售主任移动端首页所需的目标、待办和AI提示")
    @GetMapping("/sales-director/dashboard")
    public ApiResponse<SalesDirectorDashboardResponse> salesDirectorDashboard(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(dashboardService.salesDirectorDashboard(parseUserId(userId)));
    }

    @Operation(summary = "办事处经理首页", description = "返回办事处经理移动端/PC首页统计")
    @GetMapping("/office-manager/dashboard")
    public ApiResponse<OfficeManagerDashboardResponse> officeManagerDashboard(
            @RequestHeader(value = "X-Office-Id", required = false) String officeId) {
        return ApiResponse.success(dashboardService.officeManagerDashboard(parseLong(officeId)));
    }

    @Operation(summary = "办事处团队成员", description = "返回办事处经理团队成员列表")
    @GetMapping("/office-manager/team-members")
    public ApiResponse<List<TeamMemberResponse>> teamMembers(
            @RequestHeader(value = "X-Office-Id", required = false) String officeId) {
        return ApiResponse.success(dashboardService.teamMembers(parseLong(officeId)));
    }

    @Operation(summary = "事业部总监总览", description = "按 X-Division-Id 查询事业部目标、过程和待审统计")
    @DataPermissionRequired
    @GetMapping("/division-director/h5-dashboard")
    public ApiResponse<DivisionDirectorDashboardResponse> divisionDirectorDashboard(
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId) {
        return ApiResponse.success(dashboardService.divisionDirectorDashboard(parseLong(divisionId)));
    }

    @Operation(summary = "事业部办事处排行", description = "按 X-Division-Id 查询事业部下办事处目标达成排行")
    @DataPermissionRequired
    @GetMapping("/division-director/office-ranking")
    public ApiResponse<List<DivisionOfficeRankingResponse>> divisionOfficeRanking(
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId) {
        return ApiResponse.success(dashboardService.divisionOfficeRanking(parseLong(divisionId)));
    }

    @Operation(summary = "事业部总监当前身份", description = "返回事业部总监入口所需身份、角色和事业部信息")
    @DataPermissionRequired
    @GetMapping("/mobile/division/current-profile")
    public ApiResponse<DivisionCurrentProfileResponse> divisionCurrentProfile(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Username", required = false) String username,
            @RequestHeader(value = "X-User-Role-Codes", required = false) String userRoleCodes,
            @RequestHeader(value = "X-Role-Codes", required = false) String roleCodes,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionCurrentProfile(
                currentUserId, username, firstNonBlank(userRoleCodes, roleCodes),
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监数据范围", description = "返回事业部总监可查看日报、周报、目标和审批范围")
    @DataPermissionRequired
    @GetMapping("/mobile/division/data-scope")
    public ApiResponse<DivisionDataScopeResponse> divisionDataScope(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionDataScope(
                currentUserId, permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监入口配置", description = "返回 PC/H5 入口默认路径和模块清单")
    @DataPermissionRequired
    @GetMapping("/mobile/division/entry-config")
    public ApiResponse<DivisionEntryConfigResponse> divisionEntryConfig(
            @RequestHeader(value = "X-Entry-Type", required = false) String entryType) {
        return ApiResponse.success(dashboardService.divisionEntryConfig(entryType));
    }

    @Operation(summary = "事业部总监办事处列表", description = "按事业部数据权限返回下属办事处和负责人信息")
    @DataPermissionRequired
    @GetMapping("/mobile/division/offices")
    public ApiResponse<List<DivisionOfficeResponse>> divisionOffices(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionOffices(
                currentUserId, permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监办事处经理列表", description = "按事业部数据权限返回办事处经理")
    @DataPermissionRequired
    @GetMapping("/mobile/division/managers")
    public ApiResponse<List<DivisionUserResponse>> divisionManagers(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestParam(value = "officeId", required = false) Long queryOfficeId,
            @RequestParam(value = "keyword", required = false) String keyword) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionManagers(
                currentUserId, queryOfficeId, keyword,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监销售主任列表", description = "按事业部数据权限返回销售主任")
    @DataPermissionRequired
    @GetMapping("/mobile/division/sales-directors")
    public ApiResponse<List<DivisionUserResponse>> divisionSalesDirectors(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestParam(value = "officeId", required = false) Long queryOfficeId,
            @RequestParam(value = "keyword", required = false) String keyword) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionSalesDirectors(
                currentUserId, queryOfficeId, keyword,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监日报列表", description = "按事业部数据权限查看下级日报")
    @DataPermissionRequired
    @GetMapping("/mobile/division/daily-reports")
    public ApiResponse<List<DivisionDailyReportResponse>> divisionDailyReports(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestParam(value = "officeId", required = false) Long queryOfficeId,
            @RequestParam(value = "userId", required = false) Long memberUserId) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionDailyReports(
                currentUserId, queryOfficeId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "事业部总监周报列表", description = "按事业部数据权限查看下级周报")
    @DataPermissionRequired
    @GetMapping("/mobile/division/weekly-reports")
    public ApiResponse<List<DivisionWeeklyReportResponse>> divisionWeeklyReports(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestParam(value = "officeId", required = false) Long queryOfficeId,
            @RequestParam(value = "userId", required = false) Long memberUserId) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.divisionWeeklyReports(
                currentUserId, queryOfficeId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "营销管理监督看板", description = "返回营销管理 PCWEB 首页监督统计")
    @DataPermissionRequired
    @GetMapping("/marketing/dashboard")
    public ApiResponse<MarketingDashboardResponse> marketingDashboard(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(dashboardService.marketingDashboard(
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "董事长大屏销售总览", description = "返回大屏顶部总览数据")
    @GetMapping({"/chairman/big-screen/sales-overview", "/chairman/big-screen-dashboard"})
    public ApiResponse<ChairmanSalesOverviewResponse> chairmanSalesOverview() {
        return ApiResponse.success(dashboardService.chairmanSalesOverview());
    }

    @Operation(summary = "董事长大屏风险预警", description = "返回大屏底部风险预警数据")
    @GetMapping({"/chairman/big-screen/risk-warning", "/chairman/high-risk-list"})
    public ApiResponse<List<RiskWarningResponse>> chairmanRiskWarnings() {
        return ApiResponse.success(dashboardService.chairmanRiskWarnings());
    }

    private Long parseUserId(String value) {
        return parseLong(value);
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private DataPermission permission(Long currentUserId, String dataScope, String divisionId,
                                      String officeId, String customUserIds) {
        return DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds);
    }

    private String firstNonBlank(String primary, String fallback) {
        return primary == null || primary.isBlank() ? fallback : primary;
    }
}
