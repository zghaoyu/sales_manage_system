package com.xianjin.spm.process.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.DailyReportResponse;
import com.xianjin.spm.process.dto.DailyReportSaveRequest;
import com.xianjin.spm.process.dto.WeeklyReportResponse;
import com.xianjin.spm.process.dto.WeeklyReportSaveRequest;
import com.xianjin.spm.process.dto.WorkPlanChangeResponse;
import com.xianjin.spm.process.dto.WorkPlanResponse;
import com.xianjin.spm.process.dto.WorkPlanSaveRequest;
import com.xianjin.spm.process.dto.WorkResultResponse;
import com.xianjin.spm.process.dto.WorkResultSaveRequest;
import com.xianjin.spm.process.entity.DailyReport;
import com.xianjin.spm.process.entity.WeeklyReport;
import com.xianjin.spm.process.entity.WorkPlan;
import com.xianjin.spm.process.entity.WorkPlanChange;
import com.xianjin.spm.process.entity.WorkResult;
import com.xianjin.spm.process.mapper.DailyReportMapper;
import com.xianjin.spm.process.mapper.WeeklyReportMapper;
import com.xianjin.spm.process.mapper.WorkPlanMapper;
import com.xianjin.spm.process.mapper.WorkPlanChangeMapper;
import com.xianjin.spm.process.mapper.WorkResultMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ProcessRepository {
    private final WorkPlanMapper workPlanMapper;
    private final WorkResultMapper workResultMapper;
    private final DailyReportMapper dailyReportMapper;
    private final WeeklyReportMapper weeklyReportMapper;
    private final WorkPlanChangeMapper workPlanChangeMapper;

    public ProcessRepository(WorkPlanMapper workPlanMapper,
                             WorkResultMapper workResultMapper,
                             DailyReportMapper dailyReportMapper,
                             WeeklyReportMapper weeklyReportMapper,
                             WorkPlanChangeMapper workPlanChangeMapper) {
        this.workPlanMapper = workPlanMapper;
        this.workResultMapper = workResultMapper;
        this.dailyReportMapper = dailyReportMapper;
        this.weeklyReportMapper = weeklyReportMapper;
        this.workPlanChangeMapper = workPlanChangeMapper;
    }

    public List<WorkPlanResponse> findWorkPlansByUser(Long userId) {
        return findWorkPlansByScope(DataPermission.self(userId));
    }

    public List<WorkPlanResponse> findWorkPlansByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkPlan> wrapper = new LambdaQueryWrapper<WorkPlan>()
                .orderByDesc(WorkPlan::getPlanDate)
                .last("limit 100");
        if (!applyPlanScope(wrapper, permission)) {
            return List.of();
        }
        return workPlanMapper.selectList(wrapper).stream().map(this::toPlanResponse).toList();
    }

    public List<WorkPlanResponse> findPendingApprovePlans() {
        return findPendingApprovePlansByScope(new DataPermission(0L, DataScope.ALL, 0L, 0L, List.of()));
    }

    public List<WorkPlanResponse> findPendingApprovePlansByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkPlan> wrapper = new LambdaQueryWrapper<WorkPlan>()
                .eq(WorkPlan::getPlanStatus, 1)
                .orderByDesc(WorkPlan::getPlanDate)
                .last("limit 100");
        if (!applyPlanScope(wrapper, permission)) {
            return List.of();
        }
        return workPlanMapper.selectList(wrapper).stream().map(this::toPlanResponse).toList();
    }

    public WorkPlan findWorkPlanById(Long id) {
        return workPlanMapper.selectById(id);
    }

    public WorkPlanChange findWorkPlanChangeById(Long id) {
        return workPlanChangeMapper.selectById(id);
    }

    public List<WorkPlanChangeResponse> findWorkPlanChangesByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkPlanChange> wrapper = new LambdaQueryWrapper<WorkPlanChange>()
                .orderByDesc(WorkPlanChange::getId)
                .last("limit 100");
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.SELF) {
            wrapper.eq(WorkPlanChange::getApplyUserId, p.userId());
        }
        return workPlanChangeMapper.selectList(wrapper).stream()
                .filter(change -> p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING
                        || p.scope() != DataScope.SELF || defaultLong(change.getApplyUserId()).equals(p.userId()))
                .map(this::toWorkPlanChangeResponse)
                .toList();
    }

    public List<WorkPlanChange> findPendingWorkPlanChanges() {
        LambdaQueryWrapper<WorkPlanChange> wrapper = new LambdaQueryWrapper<WorkPlanChange>()
                .eq(WorkPlanChange::getApproveStatus, 0)
                .orderByDesc(WorkPlanChange::getId)
                .last("limit 100");
        return workPlanChangeMapper.selectList(wrapper);
    }

    public List<WorkResultResponse> findWorkResultsByUser(Long userId) {
        return findWorkResultsByScope(DataPermission.self(userId));
    }

    public List<WorkResultResponse> findWorkResultsByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkResult> wrapper = new LambdaQueryWrapper<WorkResult>()
                .orderByDesc(WorkResult::getResultDate)
                .last("limit 100");
        if (!applyResultScope(wrapper, permission)) {
            return List.of();
        }
        return workResultMapper.selectList(wrapper).stream().map(this::toResultResponse).toList();
    }

    public List<WorkResultResponse> findPendingAuditResultsByScope(DataPermission permission) {
        LambdaQueryWrapper<WorkResult> wrapper = new LambdaQueryWrapper<WorkResult>()
                .eq(WorkResult::getAuditStatus, 0)
                .orderByDesc(WorkResult::getResultDate)
                .last("limit 100");
        if (!applyResultScope(wrapper, permission)) {
            return List.of();
        }
        return workResultMapper.selectList(wrapper).stream().map(this::toResultResponse).toList();
    }

    public WorkResult findWorkResultById(Long id) {
        return workResultMapper.selectById(id);
    }

    public List<DailyReportResponse> findDailyReportsByUser(Long userId) {
        return findDailyReportsByScope(DataPermission.self(userId));
    }

    public List<DailyReportResponse> findDailyReportsByScope(DataPermission permission) {
        LambdaQueryWrapper<DailyReport> wrapper = new LambdaQueryWrapper<DailyReport>()
                .orderByDesc(DailyReport::getReportDate)
                .last("limit 100");
        if (!applyDailyReportScope(wrapper, permission)) {
            return List.of();
        }
        return dailyReportMapper.selectList(wrapper).stream().map(this::toDailyReportResponse).toList();
    }

    public List<WeeklyReportResponse> findWeeklyReportsByScope(DataPermission permission) {
        LambdaQueryWrapper<WeeklyReport> wrapper = new LambdaQueryWrapper<WeeklyReport>()
                .orderByDesc(WeeklyReport::getWeekStartDate)
                .last("limit 100");
        if (!applyWeeklyReportScope(wrapper, permission)) {
            return List.of();
        }
        return weeklyReportMapper.selectList(wrapper).stream().map(this::toWeeklyReportResponse).toList();
    }

    public Long saveWorkPlan(WorkPlanSaveRequest request) {
        WorkPlan entity = new WorkPlan();
        entity.setId(request.id());
        entity.setPlanNo(request.planNo());
        entity.setUserId(request.userId());
        entity.setEmployeeNo(request.employeeNo());
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setPlanDate(request.planDate());
        entity.setWorkType(request.workType());
        entity.setPlanContent(request.planContent());
        entity.setPlanStatus(defaultInt(request.planStatus(), 0));
        if (entity.getId() == null) {
            workPlanMapper.insert(entity);
        } else {
            workPlanMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteWorkPlan(Long id) {
        return workPlanMapper.deleteById(id) > 0;
    }

    public boolean approveWorkPlan(Long id, Integer planStatus, Long approveUserId, String rejectReason) {
        WorkPlan entity = new WorkPlan();
        entity.setId(id);
        entity.setPlanStatus(planStatus);
        entity.setApproveUserId(approveUserId);
        entity.setApproveTime(LocalDateTime.now());
        entity.setRejectReason(rejectReason);
        return workPlanMapper.updateById(entity) > 0;
    }

    public Long applyWorkPlanChange(WorkPlan plan, String afterContent, String changeReason,
                                    String attachmentUrl, Long applyUserId) {
        WorkPlanChange entity = new WorkPlanChange();
        entity.setPlanId(plan.getId());
        entity.setBeforeContent(plan.getPlanContent());
        entity.setAfterContent(afterContent);
        entity.setChangeReason(changeReason);
        entity.setAttachmentUrl(attachmentUrl);
        entity.setApplyUserId(applyUserId);
        entity.setApproveStatus(0);
        workPlanChangeMapper.insert(entity);
        return entity.getId();
    }

    public boolean approveWorkPlanChange(Long changeId, Integer approveStatus, Long approveUserId, String rejectReason) {
        WorkPlanChange entity = new WorkPlanChange();
        entity.setId(changeId);
        entity.setApproveStatus(approveStatus);
        entity.setApproveUserId(approveUserId);
        entity.setApproveTime(LocalDateTime.now());
        entity.setRejectReason(rejectReason);
        return workPlanChangeMapper.updateById(entity) > 0;
    }

    public boolean applyApprovedPlanContent(Long planId, String afterContent) {
        WorkPlan entity = new WorkPlan();
        entity.setId(planId);
        entity.setPlanContent(afterContent);
        entity.setPlanStatus(4);
        return workPlanMapper.updateById(entity) > 0;
    }

    public Long saveWorkResult(WorkResultSaveRequest request) {
        WorkResult entity = new WorkResult();
        entity.setId(request.id());
        entity.setResultNo(request.resultNo());
        entity.setPlanId(defaultLong(request.planId()));
        entity.setUserId(request.userId());
        entity.setEmployeeNo(request.employeeNo());
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setResultDate(request.resultDate());
        entity.setActualContent(request.actualContent());
        entity.setCompletionStatus(defaultInt(request.completionStatus(), 1));
        entity.setAuditStatus(defaultInt(request.auditStatus(), 0));
        if (entity.getId() == null) {
            workResultMapper.insert(entity);
        } else {
            workResultMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteWorkResult(Long id) {
        return workResultMapper.deleteById(id) > 0;
    }

    public boolean auditWorkResult(Long id, Integer auditStatus, Long auditUserId, String auditRemark) {
        WorkResult entity = new WorkResult();
        entity.setId(id);
        entity.setAuditStatus(auditStatus);
        entity.setAuditUserId(auditUserId);
        entity.setAuditTime(LocalDateTime.now());
        entity.setAuditRemark(auditRemark);
        return workResultMapper.updateById(entity) > 0;
    }

    public Long saveDailyReport(DailyReportSaveRequest request) {
        DailyReport entity = new DailyReport();
        entity.setId(request.id());
        entity.setReportNo(request.reportNo());
        entity.setUserId(request.userId());
        entity.setEmployeeNo(request.employeeNo());
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setReportDate(request.reportDate());
        entity.setWorkSummary(request.workSummary());
        entity.setReportStatus(defaultInt(request.reportStatus(), 0));
        if (entity.getId() == null) {
            dailyReportMapper.insert(entity);
        } else {
            dailyReportMapper.updateById(entity);
        }
        return entity.getId();
    }

    public boolean deleteDailyReport(Long id) {
        return dailyReportMapper.deleteById(id) > 0;
    }

    public Long saveWeeklyReport(WeeklyReportSaveRequest request) {
        WeeklyReport entity = new WeeklyReport();
        entity.setId(request.id());
        entity.setReportNo(request.reportNo());
        entity.setPeriodCode(request.periodCode());
        entity.setUserId(request.userId());
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setWeekStartDate(request.weekStartDate());
        entity.setWeekEndDate(request.weekEndDate());
        entity.setTargetSummary(request.targetSummary());
        entity.setWorkSummary(request.workSummary());
        entity.setAchievementSummary(request.achievementSummary());
        entity.setProblemSummary(request.problemSummary());
        entity.setNextWeekPlan(request.nextWeekPlan());
        entity.setReportStatus(defaultInt(request.reportStatus(), 1));
        if (entity.getReportStatus() != null && entity.getReportStatus() == 1) {
            entity.setSubmitTime(LocalDateTime.now());
        }
        if (entity.getId() == null) {
            weeklyReportMapper.insert(entity);
        } else {
            weeklyReportMapper.updateById(entity);
        }
        return entity.getId();
    }

    private WorkPlanResponse toPlanResponse(WorkPlan p) {
        return new WorkPlanResponse(p.getId(), p.getPlanNo(), p.getUserId(), p.getEmployeeNo(),
                p.getDivisionId(), p.getOfficeId(), p.getPlanDate(), p.getWorkType(), p.getPlanContent(),
                planStatus(p.getPlanStatus()), p.getSubmitTime(), p.getApproveUserId(), p.getApproveTime(),
                p.getRejectReason());
    }

    private WorkResultResponse toResultResponse(WorkResult r) {
        return new WorkResultResponse(r.getId(), r.getResultNo(), r.getPlanId(), r.getUserId(),
                r.getEmployeeNo(), r.getDivisionId(), r.getOfficeId(), r.getResultDate(), r.getActualContent(),
                r.getCompletionStatus(), auditStatus(r.getAuditStatus()), r.getAuditUserId(), r.getAuditTime(),
                r.getAuditRemark());
    }

    public WorkPlanResponse toWorkPlanResponse(WorkPlan plan) {
        return toPlanResponse(plan);
    }

    public WorkResultResponse toWorkResultResponse(WorkResult result) {
        return toResultResponse(result);
    }

    private DailyReportResponse toDailyReportResponse(DailyReport r) {
        return new DailyReportResponse(r.getId(), r.getReportNo(), r.getUserId(),
                r.getReportDate(), r.getWorkSummary(), reportStatus(r.getReportStatus()));
    }

    private WeeklyReportResponse toWeeklyReportResponse(WeeklyReport r) {
        return new WeeklyReportResponse(r.getId(), r.getReportNo(), r.getPeriodCode(), r.getUserId(),
                r.getWeekStartDate(), r.getWeekEndDate(), r.getTargetSummary(), r.getWorkSummary(),
                r.getAchievementSummary(), r.getProblemSummary(), r.getNextWeekPlan(), r.getSubmitTime(),
                weeklyReportStatus(r.getReportStatus()), r.getManagerComment(), r.getManagerUserId(),
                r.getManagerCommentTime());
    }

    public WorkPlanChangeResponse toWorkPlanChangeResponse(WorkPlanChange change) {
        return new WorkPlanChangeResponse(change.getId(), change.getPlanId(), change.getBeforeContent(),
                change.getAfterContent(), change.getChangeReason(), change.getAttachmentUrl(),
                change.getApplyUserId(), change.getApproveUserId(), planChangeStatus(change.getApproveStatus()),
                change.getApproveTime(), change.getRejectReason());
    }

    private boolean applyPlanScope(LambdaQueryWrapper<WorkPlan> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            if (p.divisionId() == null || p.divisionId() <= 0) {
                return false;
            }
            wrapper.eq(WorkPlan::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            if (p.officeId() == null || p.officeId() <= 0) {
                return false;
            }
            wrapper.eq(WorkPlan::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(WorkPlan::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(WorkPlan::getUserId, p.userId());
        return true;
    }

    private boolean applyResultScope(LambdaQueryWrapper<WorkResult> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            if (p.divisionId() == null || p.divisionId() <= 0) {
                return false;
            }
            wrapper.eq(WorkResult::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            if (p.officeId() == null || p.officeId() <= 0) {
                return false;
            }
            wrapper.eq(WorkResult::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(WorkResult::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(WorkResult::getUserId, p.userId());
        return true;
    }

    private boolean applyDailyReportScope(LambdaQueryWrapper<DailyReport> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            if (p.divisionId() == null || p.divisionId() <= 0) {
                return false;
            }
            wrapper.eq(DailyReport::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            if (p.officeId() == null || p.officeId() <= 0) {
                return false;
            }
            wrapper.eq(DailyReport::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(DailyReport::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(DailyReport::getUserId, p.userId());
        return true;
    }

    private boolean applyWeeklyReportScope(LambdaQueryWrapper<WeeklyReport> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION) {
            if (p.divisionId() == null || p.divisionId() <= 0) {
                return false;
            }
            wrapper.eq(WeeklyReport::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE) {
            if (p.officeId() == null || p.officeId() <= 0) {
                return false;
            }
            wrapper.eq(WeeklyReport::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM) {
            if (!p.hasCustomUsers()) {
                return false;
            }
            wrapper.in(WeeklyReport::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(WeeklyReport::getUserId, p.userId());
        return true;
    }

    private DataPermission safePermission(DataPermission permission) {
        return permission == null ? DataPermission.self(0L) : permission;
    }

    private String planStatus(Integer status) {
        return switch (status == null ? -1 : status) {
            case 0 -> "DRAFT";
            case 1 -> "PENDING";
            case 2 -> "APPROVED";
            case 3 -> "REJECTED";
            case 4 -> "CHANGED";
            case 5 -> "CANCELLED";
            default -> "UNKNOWN";
        };
    }

    private String auditStatus(Integer status) {
        return switch (status == null ? -1 : status) {
            case 0 -> "PENDING";
            case 1 -> "APPROVED";
            case 2 -> "REJECTED";
            case 3 -> "ABNORMAL";
            default -> "UNKNOWN";
        };
    }

    private String reportStatus(Integer status) {
        return switch (status == null ? -1 : status) {
            case 0 -> "DRAFT";
            case 1 -> "PENDING";
            case 2 -> "APPROVED";
            case 3 -> "REJECTED";
            case 4 -> "SUPPLEMENT";
            default -> "UNKNOWN";
        };
    }

    private String weeklyReportStatus(Integer status) {
        return switch (status == null ? -1 : status) {
            case 0 -> "DRAFT";
            case 1 -> "SUBMITTED";
            case 2 -> "COMMENTED";
            case 3 -> "REJECTED";
            default -> "UNKNOWN";
        };
    }

    private String planChangeStatus(Integer status) {
        return switch (status == null ? -1 : status) {
            case 0 -> "PENDING";
            case 1 -> "APPROVED";
            case 2 -> "REJECTED";
            default -> "UNKNOWN";
        };
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }
}
