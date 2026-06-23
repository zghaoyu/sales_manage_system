package com.xianjin.spm.process.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.DailyReportResponse;
import com.xianjin.spm.process.dto.DailyReportSaveRequest;
import com.xianjin.spm.process.dto.WeeklyReportResponse;
import com.xianjin.spm.process.dto.WeeklyReportSaveRequest;
import com.xianjin.spm.process.dto.WorkPlanApproveRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeApplyRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeApproveRequest;
import com.xianjin.spm.process.dto.WorkPlanResponse;
import com.xianjin.spm.process.dto.WorkPlanSaveRequest;
import com.xianjin.spm.process.dto.WorkResultAuditRequest;
import com.xianjin.spm.process.dto.WorkResultResponse;
import com.xianjin.spm.process.dto.WorkResultSaveRequest;
import com.xianjin.spm.process.entity.WorkPlan;
import com.xianjin.spm.process.entity.WorkPlanChange;
import com.xianjin.spm.process.entity.WorkResult;
import com.xianjin.spm.process.repository.ProcessRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 销售过程服务单元测试，锁定用户上下文校验和 Repository 委托。
 */
class ProcessServiceTest {
    private final ProcessRepository repository = mock(ProcessRepository.class);
    private final ProcessService service = new ProcessService(repository);

    @Test
    void myWorkPlansShouldRequireUserContext() {
        assertThatThrownBy(() -> service.myWorkPlans(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void myWorkPlansShouldDelegateToRepository() {
        when(repository.findWorkPlansByScope(DataPermission.self(6L))).thenReturn(List.of(plan()));

        assertThat(service.myWorkPlans(6L)).hasSize(1);
        verify(repository).findWorkPlansByScope(DataPermission.self(6L));
    }

    @Test
    void myWorkPlansShouldUseDataPermissionScope() {
        DataPermission permission = new DataPermission(6L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkPlansByScope(permission)).thenReturn(List.of(plan()));

        assertThat(service.myWorkPlans(6L, permission)).hasSize(1);
        verify(repository).findWorkPlansByScope(permission);
    }

    @Test
    void pendingApprovePlansShouldDelegateToRepository() {
        DataPermission permission = new DataPermission(0L, DataScope.ALL, 0L, 0L, List.of());
        when(repository.findPendingApprovePlansByScope(permission)).thenReturn(List.of(plan()));

        assertThat(service.pendingApprovePlans()).hasSize(1);
        verify(repository).findPendingApprovePlansByScope(permission);
    }

    @Test
    void approvePlanShouldPersistApprovedStatus() {
        WorkPlan entity = planEntity(1L, 6L, 10L, 100L);
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkPlanById(1L)).thenReturn(entity);
        when(repository.approveWorkPlan(1L, 2, 5L, null)).thenReturn(true);

        assertThat(service.approvePlan(new WorkPlanApproveRequest(1L, 1, null), 5L, permission)).isTrue();
        verify(repository).approveWorkPlan(1L, 2, 5L, null);
    }

    @Test
    void approvePlanShouldRejectCrossOffice() {
        WorkPlan entity = planEntity(1L, 6L, 10L, 101L);
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkPlanById(1L)).thenReturn(entity);

        assertThatThrownBy(() -> service.approvePlan(new WorkPlanApproveRequest(1L, 1, null), 5L, permission))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);
    }

    @Test
    void workPlanDetailShouldUseDataPermission() {
        WorkPlan entity = planEntity(1L, 6L, 10L, 100L);
        WorkPlanResponse response = plan();
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkPlanById(1L)).thenReturn(entity);
        when(repository.toWorkPlanResponse(entity)).thenReturn(response);

        assertThat(service.workPlanDetail(1L, 5L, permission)).isEqualTo(response);
        verify(repository).toWorkPlanResponse(entity);
    }

    @Test
    void myWorkResultsShouldDelegateToRepository() {
        when(repository.findWorkResultsByScope(DataPermission.self(6L))).thenReturn(List.of(result()));

        assertThat(service.myWorkResults(6L)).hasSize(1);
        verify(repository).findWorkResultsByScope(DataPermission.self(6L));
    }

    @Test
    void pendingAuditResultsShouldUseDataPermissionScope() {
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findPendingAuditResultsByScope(permission)).thenReturn(List.of(result()));

        assertThat(service.pendingAuditResults(5L, permission)).hasSize(1);
        verify(repository).findPendingAuditResultsByScope(permission);
    }

    @Test
    void myDailyReportsShouldDelegateToRepository() {
        when(repository.findDailyReportsByScope(DataPermission.self(6L))).thenReturn(List.of(report()));

        assertThat(service.myDailyReports(6L)).hasSize(1);
        verify(repository).findDailyReportsByScope(DataPermission.self(6L));
    }

    @Test
    void myWeeklyReportsShouldDelegateToRepository() {
        DataPermission permission = new DataPermission(6L, DataScope.DIVISION, 10L, 0L, List.of());
        when(repository.findWeeklyReportsByScope(permission)).thenReturn(List.of(weeklyReport()));

        assertThat(service.myWeeklyReports(6L, permission)).hasSize(1);
        verify(repository).findWeeklyReportsByScope(permission);
    }

    @Test
    void applyPlanChangeShouldRequireReasonAndAttachment() {
        WorkPlan entity = planEntity(1L, 6L, 10L, 100L);
        DataPermission permission = DataPermission.self(6L);
        WorkPlanChangeApplyRequest request = new WorkPlanChangeApplyRequest(1L, "调整后拜访终端", "", "oss://shot.png");
        when(repository.findWorkPlanById(1L)).thenReturn(entity);

        assertThatThrownBy(() -> service.applyPlanChange(request, 6L, permission))
                .isInstanceOf(BusinessException.class)
                .hasMessage("changeReason is required");
    }

    @Test
    void applyPlanChangeShouldPersistPendingApplication() {
        WorkPlan entity = planEntity(1L, 6L, 10L, 100L);
        DataPermission permission = DataPermission.self(6L);
        WorkPlanChangeApplyRequest request = new WorkPlanChangeApplyRequest(
                1L, "调整后拜访终端", "客户临时改期", "oss://shot.png");
        when(repository.findWorkPlanById(1L)).thenReturn(entity);
        when(repository.applyWorkPlanChange(entity, "调整后拜访终端", "客户临时改期", "oss://shot.png", 6L))
                .thenReturn(8L);

        assertThat(service.applyPlanChange(request, 6L, permission)).isEqualTo(8L);
        verify(repository).applyWorkPlanChange(entity, "调整后拜访终端", "客户临时改期", "oss://shot.png", 6L);
    }

    @Test
    void pendingApprovePlanChangesShouldFilterByOfficeScope() {
        WorkPlanChange visible = planChangeEntity(8L, 1L, 6L, "调整后拜访终端");
        WorkPlanChange invisible = planChangeEntity(9L, 2L, 7L, "其他办事处计划");
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findPendingWorkPlanChanges()).thenReturn(List.of(visible, invisible));
        when(repository.findWorkPlanById(1L)).thenReturn(planEntity(1L, 6L, 10L, 100L));
        when(repository.findWorkPlanById(2L)).thenReturn(planEntity(2L, 7L, 10L, 101L));
        when(repository.toWorkPlanChangeResponse(visible)).thenReturn(planChangeResponse(8L));

        assertThat(service.pendingApprovePlanChanges(5L, permission))
                .extracting("id")
                .containsExactly(8L);
    }

    @Test
    void pendingApprovePlanChangesShouldRequireUserContext() {
        assertThatThrownBy(() -> service.pendingApprovePlanChanges(0L, DataPermission.self(0L)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing user context");
    }

    @Test
    void approvePlanChangeShouldApplyPlanContentAfterApproved() {
        WorkPlanChange change = planChangeEntity(8L, 1L, 6L, "调整后拜访终端");
        WorkPlan entity = planEntity(1L, 6L, 10L, 100L);
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkPlanChangeById(8L)).thenReturn(change);
        when(repository.findWorkPlanById(1L)).thenReturn(entity);
        when(repository.approveWorkPlanChange(8L, 1, 5L, null)).thenReturn(true);
        when(repository.applyApprovedPlanContent(1L, "调整后拜访终端")).thenReturn(true);

        assertThat(service.approvePlanChange(new WorkPlanChangeApproveRequest(8L, 1, null), 5L, permission)).isTrue();
        verify(repository).applyApprovedPlanContent(1L, "调整后拜访终端");
    }

    @Test
    void saveWorkPlanShouldValidateAndDelegate() {
        WorkPlanSaveRequest request = planSaveRequest();
        when(repository.saveWorkPlan(request)).thenReturn(10L);

        assertThat(service.saveWorkPlan(request)).isEqualTo(10L);
        verify(repository).saveWorkPlan(request);
    }

    @Test
    void saveWorkPlanShouldRejectMissingPlanNo() {
        WorkPlanSaveRequest request = new WorkPlanSaveRequest(null, "", 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "VISIT", "内容", 0);

        assertThatThrownBy(() -> service.saveWorkPlan(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("planNo is required");
    }

    @Test
    void saveWorkResultShouldDelegate() {
        WorkResultSaveRequest request = resultSaveRequest();
        when(repository.findWorkPlanById(1L)).thenReturn(planEntity(1L, 6L, 1L, 2L));
        when(repository.saveWorkResult(request)).thenReturn(20L);

        assertThat(service.saveWorkResult(request)).isEqualTo(20L);
        verify(repository).saveWorkResult(request);
    }

    @Test
    void saveWorkResultShouldRejectInvisiblePlan() {
        WorkResultSaveRequest request = resultSaveRequest();
        when(repository.findWorkPlanById(1L)).thenReturn(planEntity(1L, 7L, 1L, 2L));

        assertThatThrownBy(() -> service.saveWorkResult(request))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);
    }

    @Test
    void auditResultShouldPersistRejectedStatusAndRemark() {
        WorkResult entity = resultEntity(2L, 1L, 6L, 10L, 100L);
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkResultById(2L)).thenReturn(entity);
        when(repository.findWorkPlanById(1L)).thenReturn(planEntity(1L, 6L, 10L, 100L));
        when(repository.auditWorkResult(2L, 2, 5L, "客户照片缺失")).thenReturn(true);

        assertThat(service.auditResult(new WorkResultAuditRequest(2L, 2, "客户照片缺失"), 5L, permission)).isTrue();
        verify(repository).auditWorkResult(2L, 2, 5L, "客户照片缺失");
    }

    @Test
    void auditResultShouldRejectPlanOwnershipMismatch() {
        WorkResult entity = resultEntity(2L, 1L, 6L, 10L, 100L);
        DataPermission permission = new DataPermission(5L, DataScope.OFFICE, 10L, 100L, List.of());
        when(repository.findWorkResultById(2L)).thenReturn(entity);
        when(repository.findWorkPlanById(1L)).thenReturn(planEntity(1L, 7L, 10L, 100L));

        assertThatThrownBy(() -> service.auditResult(new WorkResultAuditRequest(2L, 1, null), 5L, permission))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);
    }

    @Test
    void saveDailyReportShouldDelegate() {
        DailyReportSaveRequest request = reportSaveRequest();
        when(repository.saveDailyReport(request)).thenReturn(30L);

        assertThat(service.saveDailyReport(request)).isEqualTo(30L);
        verify(repository).saveDailyReport(request);
    }

    @Test
    void saveWeeklyReportShouldValidateWeekRange() {
        WeeklyReportSaveRequest request = new WeeklyReportSaveRequest(null, "WRP001", "2026-W25", 6L, 1L, 2L,
                LocalDate.of(2026, 6, 21), LocalDate.of(2026, 6, 15),
                "目标总结", "本周总结", "成果", "困难", "下周计划", 1);

        assertThatThrownBy(() -> service.saveWeeklyReport(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("weekEndDate must not be before weekStartDate");
    }

    @Test
    void saveWeeklyReportShouldDelegate() {
        WeeklyReportSaveRequest request = weeklyReportSaveRequest();
        when(repository.saveWeeklyReport(request)).thenReturn(40L);

        assertThat(service.saveWeeklyReport(request)).isEqualTo(40L);
        verify(repository).saveWeeklyReport(request);
    }

    @Test
    void deleteDailyReportShouldRejectInvalidId() {
        assertThatThrownBy(() -> service.deleteDailyReport(0L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("id is required");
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

    private WorkPlanSaveRequest planSaveRequest() {
        return new WorkPlanSaveRequest(null, "WP001", 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "VISIT", "拜访终端", 0);
    }

    private WorkResultSaveRequest resultSaveRequest() {
        return new WorkResultSaveRequest(null, "WR001", 1L, 6L, "EMP001", 1L, 2L,
                LocalDate.of(2026, 6, 19), "完成拜访", 1, 0);
    }

    private WorkPlan planEntity(Long id, Long userId, Long divisionId, Long officeId) {
        WorkPlan plan = new WorkPlan();
        plan.setId(id);
        plan.setPlanNo("WP001");
        plan.setUserId(userId);
        plan.setEmployeeNo("EMP001");
        plan.setDivisionId(divisionId);
        plan.setOfficeId(officeId);
        plan.setPlanDate(LocalDate.of(2026, 6, 19));
        plan.setWorkType("VISIT");
        plan.setPlanContent("拜访终端");
        plan.setPlanStatus(1);
        return plan;
    }

    private WorkResult resultEntity(Long id, Long planId, Long userId, Long divisionId, Long officeId) {
        WorkResult result = new WorkResult();
        result.setId(id);
        result.setResultNo("WR001");
        result.setPlanId(planId);
        result.setUserId(userId);
        result.setEmployeeNo("EMP001");
        result.setDivisionId(divisionId);
        result.setOfficeId(officeId);
        result.setResultDate(LocalDate.of(2026, 6, 19));
        result.setActualContent("完成拜访");
        result.setAuditStatus(0);
        return result;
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

    private WorkPlanChange planChangeEntity(Long id, Long planId, Long applyUserId, String afterContent) {
        WorkPlanChange change = new WorkPlanChange();
        change.setId(id);
        change.setPlanId(planId);
        change.setApplyUserId(applyUserId);
        change.setAfterContent(afterContent);
        change.setApproveStatus(0);
        return change;
    }

    private com.xianjin.spm.process.dto.WorkPlanChangeResponse planChangeResponse(Long id) {
        return new com.xianjin.spm.process.dto.WorkPlanChangeResponse(id, 1L, "原计划", "调整后拜访终端",
                "客户改期", "oss://shot.png", 6L, 0L, "PENDING", null, null);
    }
}
