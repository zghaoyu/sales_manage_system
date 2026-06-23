package com.xianjin.spm.process.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.DailyReportResponse;
import com.xianjin.spm.process.dto.DailyReportSaveRequest;
import com.xianjin.spm.process.dto.WeeklyReportResponse;
import com.xianjin.spm.process.dto.WeeklyReportSaveRequest;
import com.xianjin.spm.process.dto.WorkPlanApproveRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeApplyRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeApproveRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeResponse;
import com.xianjin.spm.process.dto.WorkPlanResponse;
import com.xianjin.spm.process.dto.WorkPlanSaveRequest;
import com.xianjin.spm.process.dto.WorkResultAuditRequest;
import com.xianjin.spm.process.dto.WorkResultResponse;
import com.xianjin.spm.process.dto.WorkResultSaveRequest;
import com.xianjin.spm.process.service.ProcessService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * WorkProcessController 契约测试，锁定统一响应结构与 X-User-Id 解析。
 */
class ProcessControllerTest {
    private final ProcessService service = mock(ProcessService.class);
    private final WorkProcessController controller = new WorkProcessController(service);

    @Test
    void myWorkPlansShouldParseUserId() {
        DataPermission permission = new DataPermission(6L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.myWorkPlans(6L, 7L, permission)).thenReturn(List.of(plan()));

        ApiResponse<List<WorkPlanResponse>> response = controller.myWorkPlans(7L, "6", "OFFICE", "10", "100", null);

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
        verify(service).myWorkPlans(6L, 7L, permission);
    }

    @Test
    void myWorkPlansShouldFallbackUserIdToZero() {
        DataPermission permission = DataPermission.self(0L);
        when(service.myWorkPlans(0L, null, permission)).thenReturn(List.of());

        ApiResponse<List<WorkPlanResponse>> response = controller.myWorkPlans(null, "bad", null, null, null, null);

        assertThat(response.data()).isEmpty();
        verify(service).myWorkPlans(0L, null, permission);
    }

    @Test
    void pendingApprovePlansShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.pendingApprovePlans(5L, permission)).thenReturn(List.of(plan()));

        ApiResponse<List<WorkPlanResponse>> response = controller.pendingApprovePlans(
                "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).hasSize(1);
        verify(service).pendingApprovePlans(5L, permission);
    }

    @Test
    void myWorkResultsShouldReturnApiResponse() {
        DataPermission permission = DataPermission.self(6L);
        when(service.myWorkResults(6L, null, permission)).thenReturn(List.of(result()));

        ApiResponse<List<WorkResultResponse>> response = controller.myWorkResults(null, "6", null, null, null, null);

        assertThat(response.data()).hasSize(1);
        verify(service).myWorkResults(6L, null, permission);
    }

    @Test
    void myDailyReportsShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(6L, DataScope.CUSTOM, 10L, 100L, List.of(6L, 7L));
        when(service.myDailyReports(6L, null, permission)).thenReturn(List.of(report()));

        ApiResponse<List<DailyReportResponse>> response = controller.myDailyReports(null, "6", "CUSTOM", "10", "100", "6,7");

        assertThat(response.data()).hasSize(1);
        verify(service).myDailyReports(6L, null, permission);
    }

    @Test
    void myWeeklyReportsShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(6L, DataScope.ALL, 10L, 100L, List.of());
        when(service.myWeeklyReports(6L, null, permission)).thenReturn(List.of(weeklyReport()));

        ApiResponse<List<WeeklyReportResponse>> response = controller.myWeeklyReports(null, "6", "ALL", "10", "100", null);

        assertThat(response.data()).hasSize(1);
        verify(service).myWeeklyReports(6L, null, permission);
    }

    @Test
    void myWorkPlanChangesShouldReturnApiResponse() {
        DataPermission permission = DataPermission.self(6L);
        when(service.myWorkPlanChanges(6L, permission)).thenReturn(List.of(planChange()));

        ApiResponse<List<WorkPlanChangeResponse>> response = controller.myWorkPlanChanges(
                "6", null, null, null, null);

        assertThat(response.data()).hasSize(1);
        verify(service).myWorkPlanChanges(6L, permission);
    }

    @Test
    void pendingApprovePlanChangesShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.pendingApprovePlanChanges(5L, permission)).thenReturn(List.of(planChange()));

        ApiResponse<List<WorkPlanChangeResponse>> response = controller.pendingApprovePlanChanges(
                "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).hasSize(1);
        verify(service).pendingApprovePlanChanges(5L, permission);
    }

    @Test
    void workPlanDetailShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.workPlanDetail(1L, 5L, permission)).thenReturn(plan());

        ApiResponse<WorkPlanResponse> response = controller.workPlanDetail(1L, "5", "OFFICE", "10", "100", null);

        assertThat(response.data().id()).isEqualTo(1L);
        verify(service).workPlanDetail(1L, 5L, permission);
    }

    @Test
    void approvePlanShouldCallService() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        WorkPlanApproveRequest request = new WorkPlanApproveRequest(1L, 1, null);
        when(service.approvePlan(request, 5L, permission)).thenReturn(true);

        ApiResponse<Map<String, Boolean>> response = controller.approvePlan(
                request, "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).containsEntry("success", true);
        verify(service).approvePlan(request, 5L, permission);
    }

    @Test
    void applyPlanChangeShouldReturnId() {
        DataPermission permission = DataPermission.self(6L);
        WorkPlanChangeApplyRequest request = new WorkPlanChangeApplyRequest(
                1L, "调整后拜访终端", "客户改期", "oss://shot.png");
        when(service.applyPlanChange(request, 6L, permission)).thenReturn(8L);

        ApiResponse<Map<String, Long>> response = controller.applyPlanChange(
                request, "6", null, null, null, null);

        assertThat(response.data()).containsEntry("id", 8L);
        verify(service).applyPlanChange(request, 6L, permission);
    }

    @Test
    void approvePlanChangeShouldCallService() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        WorkPlanChangeApproveRequest request = new WorkPlanChangeApproveRequest(8L, 1, null);
        when(service.approvePlanChange(request, 5L, permission)).thenReturn(true);

        ApiResponse<Map<String, Boolean>> response = controller.approvePlanChange(
                request, "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).containsEntry("success", true);
        verify(service).approvePlanChange(request, 5L, permission);
    }

    @Test
    void pendingAuditResultsShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.pendingAuditResults(5L, permission)).thenReturn(List.of(result()));

        ApiResponse<List<WorkResultResponse>> response = controller.pendingAuditResults(
                "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).hasSize(1);
        verify(service).pendingAuditResults(5L, permission);
    }

    @Test
    void workResultDetailShouldReturnApiResponse() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.workResultDetail(2L, 5L, permission)).thenReturn(result());

        ApiResponse<WorkResultResponse> response = controller.workResultDetail(2L, "5", "OFFICE", "10", "100", null);

        assertThat(response.data().id()).isEqualTo(2L);
        verify(service).workResultDetail(2L, 5L, permission);
    }

    @Test
    void auditResultShouldCallService() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        WorkResultAuditRequest request = new WorkResultAuditRequest(2L, 2, "客户照片缺失");
        when(service.auditResult(request, 5L, permission)).thenReturn(true);

        ApiResponse<Map<String, Boolean>> response = controller.auditResult(
                request, "5", "OFFICE", "10", "100", null);

        assertThat(response.data()).containsEntry("success", true);
        verify(service).auditResult(request, 5L, permission);
    }

    @Test
    void saveWorkPlanShouldReturnId() {
        WorkPlanSaveRequest request = planSaveRequest();
        when(service.saveWorkPlan(request)).thenReturn(10L);

        assertThat(controller.saveWorkPlan(request).data()).containsEntry("id", 10L);
        verify(service).saveWorkPlan(request);
    }

    @Test
    void deleteWorkPlanShouldReturnSuccess() {
        when(service.deleteWorkPlan(10L)).thenReturn(true);

        assertThat(controller.deleteWorkPlan(10L).data()).containsEntry("success", true);
        verify(service).deleteWorkPlan(10L);
    }

    @Test
    void saveWorkResultShouldReturnId() {
        WorkResultSaveRequest request = resultSaveRequest();
        when(service.saveWorkResult(request)).thenReturn(20L);

        assertThat(controller.saveWorkResult(request).data()).containsEntry("id", 20L);
        verify(service).saveWorkResult(request);
    }

    @Test
    void saveDailyReportShouldReturnId() {
        DailyReportSaveRequest request = reportSaveRequest();
        when(service.saveDailyReport(request)).thenReturn(30L);

        assertThat(controller.saveDailyReport(request).data()).containsEntry("id", 30L);
        verify(service).saveDailyReport(request);
    }

    @Test
    void saveWeeklyReportShouldReturnId() {
        WeeklyReportSaveRequest request = weeklyReportSaveRequest();
        when(service.saveWeeklyReport(request)).thenReturn(40L);

        assertThat(controller.saveWeeklyReport(request).data()).containsEntry("id", 40L);
        verify(service).saveWeeklyReport(request);
    }

    private WorkPlanResponse plan() {
        return new WorkPlanResponse(1L, "WP001", 6L, "EMP001", 10L,
                LocalDate.of(2026, 6, 19), "拜访终端", "PENDING");
    }

    private WorkResultResponse result() {
        return new WorkResultResponse(2L, "WR001", 1L, 6L,
                LocalDate.of(2026, 6, 19), "完成拜访", "APPROVED");
    }

    private DailyReportResponse report() {
        return new DailyReportResponse(3L, "DR001", 6L,
                LocalDate.of(2026, 6, 19), "今日总结", "APPROVED");
    }

    private WeeklyReportResponse weeklyReport() {
        return new WeeklyReportResponse(4L, "WRP001", "2026-W25", 6L,
                LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 21),
                "目标总结", "本周总结", "成果", "困难", "下周计划",
                null, "SUBMITTED", null, null, null);
    }

    private WorkPlanChangeResponse planChange() {
        return new WorkPlanChangeResponse(8L, 1L, "原计划", "调整后拜访终端",
                "客户改期", "oss://shot.png", 6L, 0L, "PENDING", null, null);
    }

    private WorkPlanSaveRequest planSaveRequest() {
        return new WorkPlanSaveRequest(null, "WP001", 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "VISIT", "拜访终端", 0);
    }

    private WorkResultSaveRequest resultSaveRequest() {
        return new WorkResultSaveRequest(null, "WR001", 1L, 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "完成拜访", 1, 0);
    }

    private DailyReportSaveRequest reportSaveRequest() {
        return new DailyReportSaveRequest(null, "DR001", 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "今日总结", 0);
    }

    private WeeklyReportSaveRequest weeklyReportSaveRequest() {
        return new WeeklyReportSaveRequest(null, "WRP001", "2026-W25", 6L, 1L, 2L,
                LocalDate.of(2026, 6, 15), LocalDate.of(2026, 6, 21),
                "目标总结", "本周总结", "成果", "困难", "下周计划", 1);
    }
}
