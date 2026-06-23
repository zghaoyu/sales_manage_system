package com.xianjin.spm.process.service;

import com.xianjin.spm.common.AuditLog;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.common.OperationLog;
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
import com.xianjin.spm.process.entity.WorkPlan;
import com.xianjin.spm.process.entity.WorkPlanChange;
import com.xianjin.spm.process.entity.WorkResult;
import com.xianjin.spm.process.repository.ProcessRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProcessService {
    private final ProcessRepository processRepository;

    public ProcessService(ProcessRepository processRepository) {
        this.processRepository = processRepository;
    }

    public List<WorkPlanResponse> myWorkPlans(Long userId) {
        Long currentUserId = requireUserId(userId);
        return processRepository.findWorkPlansByScope(DataPermission.self(currentUserId));
    }

    public List<WorkPlanResponse> myWorkPlans(Long userId, DataPermission dataPermission) {
        return myWorkPlans(userId, null, dataPermission);
    }

    public List<WorkPlanResponse> myWorkPlans(Long userId, Long memberUserId, DataPermission dataPermission) {
        requireUserId(userId);
        return filterByMember(processRepository.findWorkPlansByScope(defaultPermission(userId, dataPermission)),
                memberUserId, WorkPlanResponse::userId);
    }

    public List<WorkPlanResponse> pendingApprovePlans() {
        return processRepository.findPendingApprovePlansByScope(new DataPermission(0L, DataScope.ALL, 0L, 0L, List.of()));
    }

    public List<WorkPlanResponse> pendingApprovePlans(Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        return processRepository.findPendingApprovePlansByScope(defaultPermission(userId, dataPermission));
    }

    public WorkPlanResponse workPlanDetail(Long id, Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        WorkPlan plan = requirePlan(id);
        requirePlanVisible(plan, defaultPermission(userId, dataPermission));
        return processRepository.toWorkPlanResponse(plan);
    }

    public List<WorkPlanChangeResponse> myWorkPlanChanges(Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        return processRepository.findWorkPlanChangesByScope(defaultPermission(userId, dataPermission));
    }

    public List<WorkPlanChangeResponse> pendingApprovePlanChanges(Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        DataPermission permission = defaultPermission(userId, dataPermission);
        return processRepository.findPendingWorkPlanChanges().stream()
                .filter(change -> {
                    WorkPlan plan = processRepository.findWorkPlanById(change.getPlanId());
                    return plan != null && canAccess(permission, plan.getUserId(), plan.getDivisionId(), plan.getOfficeId());
                })
                .map(processRepository::toWorkPlanChangeResponse)
                .toList();
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 30, content = "approve work plan")
    @AuditLog(auditType = 2, bizType = 30)
    public boolean approvePlan(WorkPlanApproveRequest request, Long userId, DataPermission dataPermission) {
        Long approveUserId = requireUserId(userId);
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        WorkPlan plan = requirePlan(request.planId());
        requirePlanVisible(plan, defaultPermission(userId, dataPermission));
        Integer status = resolveApproveStatus(request.approveResult(), request.rejectReason());
        return processRepository.approveWorkPlan(plan.getId(), status, approveUserId,
                status == 3 ? request.rejectReason() : null);
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 30, content = "apply work plan change")
    public Long applyPlanChange(WorkPlanChangeApplyRequest request, Long userId, DataPermission dataPermission) {
        Long applyUserId = requireUserId(userId);
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        requireText(request.afterContent(), "afterContent is required");
        requireText(request.changeReason(), "changeReason is required");
        requireText(request.attachmentUrl(), "attachmentUrl is required");
        WorkPlan plan = requirePlan(request.planId());
        requirePlanVisible(plan, defaultPermission(userId, dataPermission));
        if (!sameLong(plan.getUserId(), applyUserId)) {
            throw new BusinessException(403, "only plan owner can apply plan change");
        }
        return processRepository.applyWorkPlanChange(plan, request.afterContent().trim(),
                request.changeReason().trim(), request.attachmentUrl().trim(), applyUserId);
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 30, content = "approve work plan change")
    @AuditLog(auditType = 2, bizType = 30)
    public boolean approvePlanChange(WorkPlanChangeApproveRequest request, Long userId, DataPermission dataPermission) {
        Long approveUserId = requireUserId(userId);
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        WorkPlanChange change = requirePlanChange(request.changeId());
        WorkPlan plan = requirePlan(change.getPlanId());
        requirePlanVisible(plan, defaultPermission(userId, dataPermission));
        Integer status = resolvePlanChangeApproveStatus(request.approveResult(), request.rejectReason());
        boolean approved = processRepository.approveWorkPlanChange(change.getId(), status, approveUserId,
                status == 2 ? request.rejectReason() : null);
        if (approved && status == 1) {
            return processRepository.applyApprovedPlanContent(plan.getId(), change.getAfterContent());
        }
        return approved;
    }

    public List<WorkResultResponse> myWorkResults(Long userId) {
        Long currentUserId = requireUserId(userId);
        return processRepository.findWorkResultsByScope(DataPermission.self(currentUserId));
    }

    public List<WorkResultResponse> myWorkResults(Long userId, DataPermission dataPermission) {
        return myWorkResults(userId, null, dataPermission);
    }

    public List<WorkResultResponse> myWorkResults(Long userId, Long memberUserId, DataPermission dataPermission) {
        requireUserId(userId);
        return filterByMember(processRepository.findWorkResultsByScope(defaultPermission(userId, dataPermission)),
                memberUserId, WorkResultResponse::userId);
    }

    public List<WorkResultResponse> pendingAuditResults(Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        return processRepository.findPendingAuditResultsByScope(defaultPermission(userId, dataPermission));
    }

    public WorkResultResponse workResultDetail(Long id, Long userId, DataPermission dataPermission) {
        requireUserId(userId);
        WorkResult result = requireResult(id);
        requireResultVisible(result, defaultPermission(userId, dataPermission));
        requireResultPlanConsistent(result);
        return processRepository.toWorkResultResponse(result);
    }

    public List<DailyReportResponse> myDailyReports(Long userId) {
        Long currentUserId = requireUserId(userId);
        return processRepository.findDailyReportsByScope(DataPermission.self(currentUserId));
    }

    public List<DailyReportResponse> myDailyReports(Long userId, DataPermission dataPermission) {
        return myDailyReports(userId, null, dataPermission);
    }

    public List<DailyReportResponse> myDailyReports(Long userId, Long memberUserId, DataPermission dataPermission) {
        requireUserId(userId);
        return filterByMember(processRepository.findDailyReportsByScope(defaultPermission(userId, dataPermission)),
                memberUserId, DailyReportResponse::userId);
    }

    public List<WeeklyReportResponse> myWeeklyReports(Long userId, DataPermission dataPermission) {
        return myWeeklyReports(userId, null, dataPermission);
    }

    public List<WeeklyReportResponse> myWeeklyReports(Long userId, Long memberUserId, DataPermission dataPermission) {
        requireUserId(userId);
        return filterByMember(processRepository.findWeeklyReportsByScope(defaultPermission(userId, dataPermission)),
                memberUserId, WeeklyReportResponse::userId);
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 30, content = "save work plan")
    public Long saveWorkPlan(WorkPlanSaveRequest request) {
        requireText(request.planNo(), "planNo is required");
        requireUserId(request.userId());
        requireText(request.employeeNo(), "employeeNo is required");
        if (request.planDate() == null) {
            throw new BusinessException(400, "planDate is required");
        }
        requireText(request.workType(), "workType is required");
        requireText(request.planContent(), "planContent is required");
        return processRepository.saveWorkPlan(request);
    }

    @OperationLog(moduleName = "process", operationType = 3, bizType = 30, content = "delete work plan")
    @AuditLog(auditType = 4, bizType = 30)
    public boolean deleteWorkPlan(Long id) {
        return processRepository.deleteWorkPlan(requireId(id));
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 31, content = "save work result")
    public Long saveWorkResult(WorkResultSaveRequest request) {
        requireText(request.resultNo(), "resultNo is required");
        requireUserId(request.userId());
        requireText(request.employeeNo(), "employeeNo is required");
        if (request.resultDate() == null) {
            throw new BusinessException(400, "resultDate is required");
        }
        requireText(request.actualContent(), "actualContent is required");
        requireRequestPlanVisible(request);
        return processRepository.saveWorkResult(request);
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 31, content = "audit work result")
    @AuditLog(auditType = 2, bizType = 31)
    public boolean auditResult(WorkResultAuditRequest request, Long userId, DataPermission dataPermission) {
        Long auditUserId = requireUserId(userId);
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        WorkResult result = requireResult(request.resultId());
        requireResultVisible(result, defaultPermission(userId, dataPermission));
        requireResultPlanConsistent(result);
        Integer status = resolveAuditStatus(request.auditResult(), request.auditRemark());
        return processRepository.auditWorkResult(result.getId(), status, auditUserId, request.auditRemark());
    }

    @OperationLog(moduleName = "process", operationType = 3, bizType = 31, content = "delete work result")
    @AuditLog(auditType = 4, bizType = 31)
    public boolean deleteWorkResult(Long id) {
        return processRepository.deleteWorkResult(requireId(id));
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 32, content = "save daily report")
    public Long saveDailyReport(DailyReportSaveRequest request) {
        requireText(request.reportNo(), "reportNo is required");
        requireUserId(request.userId());
        requireText(request.employeeNo(), "employeeNo is required");
        if (request.reportDate() == null) {
            throw new BusinessException(400, "reportDate is required");
        }
        return processRepository.saveDailyReport(request);
    }

    @OperationLog(moduleName = "process", operationType = 3, bizType = 32, content = "delete daily report")
    @AuditLog(auditType = 4, bizType = 32)
    public boolean deleteDailyReport(Long id) {
        return processRepository.deleteDailyReport(requireId(id));
    }

    @OperationLog(moduleName = "process", operationType = 2, bizType = 33, content = "save weekly report")
    public Long saveWeeklyReport(WeeklyReportSaveRequest request) {
        if (request == null) {
            throw new BusinessException(400, "request is required");
        }
        requireText(request.reportNo(), "reportNo is required");
        requireText(request.periodCode(), "periodCode is required");
        requireUserId(request.userId());
        if (request.weekStartDate() == null || request.weekEndDate() == null) {
            throw new BusinessException(400, "week range is required");
        }
        if (request.weekEndDate().isBefore(request.weekStartDate())) {
            throw new BusinessException(400, "weekEndDate must not be before weekStartDate");
        }
        requireText(request.targetSummary(), "targetSummary is required");
        requireText(request.workSummary(), "workSummary is required");
        return processRepository.saveWeeklyReport(request);
    }

    private Long requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(401, "missing user context");
        }
        return userId;
    }

    private Long requireId(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(400, "id is required");
        }
        return id;
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(400, message);
        }
    }

    private DataPermission defaultPermission(Long userId, DataPermission dataPermission) {
        return dataPermission == null ? DataPermission.self(userId) : dataPermission;
    }

    private <T> List<T> filterByMember(List<T> rows, Long memberUserId,
                                       java.util.function.Function<T, Long> userIdExtractor) {
        if (memberUserId == null || memberUserId <= 0) {
            return rows;
        }
        return rows.stream().filter(row -> memberUserId.equals(userIdExtractor.apply(row))).toList();
    }

    private WorkPlan requirePlan(Long id) {
        WorkPlan plan = processRepository.findWorkPlanById(requireId(id));
        if (plan == null) {
            throw new BusinessException(404, "work plan not found");
        }
        return plan;
    }

    private WorkResult requireResult(Long id) {
        WorkResult result = processRepository.findWorkResultById(requireId(id));
        if (result == null) {
            throw new BusinessException(404, "work result not found");
        }
        return result;
    }

    private WorkPlanChange requirePlanChange(Long id) {
        WorkPlanChange change = processRepository.findWorkPlanChangeById(requireId(id));
        if (change == null) {
            throw new BusinessException(404, "work plan change not found");
        }
        return change;
    }

    private Integer resolveApproveStatus(Integer approveResult, String rejectReason) {
        if (approveResult == null || (approveResult != 1 && approveResult != 2)) {
            throw new BusinessException(400, "approveResult must be 1 or 2");
        }
        if (approveResult == 2) {
            requireText(rejectReason, "rejectReason is required");
            return 3;
        }
        return 2;
    }

    private Integer resolveAuditStatus(Integer auditResult, String auditRemark) {
        if (auditResult == null || auditResult < 1 || auditResult > 3) {
            throw new BusinessException(400, "auditResult must be 1, 2 or 3");
        }
        if (auditResult == 2) {
            requireText(auditRemark, "auditRemark is required");
        }
        return auditResult;
    }

    private Integer resolvePlanChangeApproveStatus(Integer approveResult, String rejectReason) {
        if (approveResult == null || (approveResult != 1 && approveResult != 2)) {
            throw new BusinessException(400, "approveResult must be 1 or 2");
        }
        if (approveResult == 2) {
            requireText(rejectReason, "rejectReason is required");
        }
        return approveResult;
    }

    private void requireRequestPlanVisible(WorkResultSaveRequest request) {
        Long planId = request.planId();
        if (planId == null || planId <= 0) {
            return;
        }
        WorkPlan plan = requirePlan(planId);
        if (!sameLong(plan.getUserId(), request.userId())
                || !sameLong(plan.getOfficeId(), request.officeId())
                || !sameLong(plan.getDivisionId(), request.divisionId())) {
            throw new BusinessException(403, "work result plan is not visible to submitter");
        }
    }

    private void requireResultPlanConsistent(WorkResult result) {
        Long planId = result.getPlanId();
        if (planId == null || planId <= 0) {
            return;
        }
        WorkPlan plan = requirePlan(planId);
        if (!sameLong(plan.getUserId(), result.getUserId())
                || !sameLong(plan.getOfficeId(), result.getOfficeId())
                || !sameLong(plan.getDivisionId(), result.getDivisionId())) {
            throw new BusinessException(403, "work result and plan ownership mismatch");
        }
    }

    private void requirePlanVisible(WorkPlan plan, DataPermission permission) {
        if (!canAccess(permission, plan.getUserId(), plan.getDivisionId(), plan.getOfficeId())) {
            throw new BusinessException(403, "no permission to access work plan");
        }
    }

    private void requireResultVisible(WorkResult result, DataPermission permission) {
        if (!canAccess(permission, result.getUserId(), result.getDivisionId(), result.getOfficeId())) {
            throw new BusinessException(403, "no permission to access work result");
        }
    }

    private boolean canAccess(DataPermission permission, Long ownerUserId, Long divisionId, Long officeId) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            return p.divisionId() != null && p.divisionId() > 0 && sameLong(p.divisionId(), divisionId);
        }
        if (p.scope() == DataScope.OFFICE) {
            return p.officeId() != null && p.officeId() > 0 && sameLong(p.officeId(), officeId);
        }
        if (p.scope() == DataScope.CUSTOM) {
            return p.hasCustomUsers() && p.customUserIds().contains(ownerUserId);
        }
        return sameLong(p.userId(), ownerUserId);
    }

    private boolean sameLong(Long left, Long right) {
        return left != null && right != null && left.equals(right);
    }
}
