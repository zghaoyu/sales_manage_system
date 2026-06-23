package com.xianjin.spm.process.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作计划、工作结果和日报只读接口。
 */
@Tag(name = "销售过程", description = "工作计划、工作结果、日报只读接口")
@RestController
@RequestMapping("/api/v1")
public class WorkProcessController {
    private final ProcessService processService;

    public WorkProcessController(ProcessService processService) {
        this.processService = processService;
    }

    /**
     * 查询我的工作计划。
     *
     * @return 工作计划列表
     */
    @Operation(summary = "查询我的工作计划", description = "按当前用户查询工作计划列表")
    @DataPermissionRequired
    @GetMapping("/work-plan/my-list")
    public ApiResponse<List<WorkPlanResponse>> myWorkPlans(
            @RequestParam(value = "memberUserId", required = false) Long memberUserId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.myWorkPlans(currentUserId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询待审核计划。
     *
     * @return 待审核计划列表
     */
    @Operation(summary = "查询待审核计划", description = "查询待审核工作计划列表")
    @GetMapping("/work-plan/pending-approve")
    @DataPermissionRequired
    public ApiResponse<List<WorkPlanResponse>> pendingApprovePlans(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.pendingApprovePlans(currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询工作计划详情", description = "按计划 ID 查询详情，并按当前用户数据权限校验可见范围")
    @GetMapping({"/work-plan/detail/{id}", "/work-plan/{id}"})
    @DataPermissionRequired
    public ApiResponse<WorkPlanResponse> workPlanDetail(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.workPlanDetail(id, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询我的计划变更", description = "按当前用户查询计划变更申请与审批状态")
    @DataPermissionRequired
    @GetMapping("/work-plan/change/my-list")
    public ApiResponse<List<WorkPlanChangeResponse>> myWorkPlanChanges(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.myWorkPlanChanges(currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询待审批计划变更", description = "办事处经理按数据权限查询待审批计划变更申请")
    @DataPermissionRequired
    @GetMapping("/work-plan/change/pending-approve")
    public ApiResponse<List<WorkPlanChangeResponse>> pendingApprovePlanChanges(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.pendingApprovePlanChanges(currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 审核计划。
     *
     * @return 操作结果
     */
    @Operation(summary = "审核工作计划", description = "办事处经理按数据权限审核待审工作计划，并真实回写审核状态")
    @PostMapping("/work-plan/approve")
    @DataPermissionRequired
    public ApiResponse<Map<String, Boolean>> approvePlan(
            @RequestBody WorkPlanApproveRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("success", processService.approvePlan(request, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "发起计划变更", description = "销售主任提交计划变更申请，审批通过后才回写原计划")
    @PostMapping("/work-plan/change/apply")
    @DataPermissionRequired
    public ApiResponse<Map<String, Long>> applyPlanChange(
            @RequestBody WorkPlanChangeApplyRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("id", processService.applyPlanChange(request, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "审批计划变更", description = "办事处经理审批计划变更，通过后变更生效")
    @PostMapping("/work-plan/change/approve")
    @DataPermissionRequired
    public ApiResponse<Map<String, Boolean>> approvePlanChange(
            @RequestBody WorkPlanChangeApproveRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("success", processService.approvePlanChange(request, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "保存工作计划", description = "创建或更新工作计划，id 为空时创建")
    @PostMapping("/work-plan/save")
    public ApiResponse<Map<String, Long>> saveWorkPlan(@RequestBody WorkPlanSaveRequest request) {
        return ApiResponse.success(Map.of("id", processService.saveWorkPlan(request)));
    }

    @Operation(summary = "删除工作计划", description = "按计划 ID 逻辑删除工作计划")
    @DeleteMapping("/work-plan/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteWorkPlan(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", processService.deleteWorkPlan(id)));
    }

    /**
     * 查询我的工作结果。
     *
     * @return 工作结果列表
     */
    @Operation(summary = "查询我的工作结果", description = "按当前用户查询工作结果列表")
    @DataPermissionRequired
    @GetMapping("/work-result/my-list")
    public ApiResponse<List<WorkResultResponse>> myWorkResults(
            @RequestParam(value = "memberUserId", required = false) Long memberUserId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.myWorkResults(currentUserId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询待审核工作结果", description = "按当前用户数据权限查询待审核工作结果列表")
    @GetMapping("/work-result/pending-audit")
    @DataPermissionRequired
    public ApiResponse<List<WorkResultResponse>> pendingAuditResults(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.pendingAuditResults(currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询工作结果详情", description = "按结果 ID 查询详情，并按当前用户数据权限校验可见范围")
    @GetMapping({"/work-result/detail/{id}", "/work-result/{id}"})
    @DataPermissionRequired
    public ApiResponse<WorkResultResponse> workResultDetail(
            @PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.workResultDetail(id, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 审核结果。
     *
     * @return 操作结果
     */
    @Operation(summary = "审核工作结果", description = "办事处经理按数据权限审核工作结果，并真实回写审核状态和审核备注")
    @PostMapping("/work-result/audit")
    @DataPermissionRequired
    public ApiResponse<Map<String, Boolean>> auditResult(
            @RequestBody WorkResultAuditRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("success", processService.auditResult(request, currentUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "保存工作结果", description = "创建或更新工作结果，id 为空时创建")
    @PostMapping("/work-result/save")
    public ApiResponse<Map<String, Long>> saveWorkResult(@RequestBody WorkResultSaveRequest request) {
        return ApiResponse.success(Map.of("id", processService.saveWorkResult(request)));
    }

    @Operation(summary = "删除工作结果", description = "按结果 ID 逻辑删除工作结果")
    @DeleteMapping("/work-result/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteWorkResult(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", processService.deleteWorkResult(id)));
    }

    /**
     * 查询我的日报。
     *
     * @return 日报列表
     */
    @Operation(summary = "查询我的日报", description = "按当前用户查询日报列表")
    @DataPermissionRequired
    @GetMapping("/daily-report/my-list")
    public ApiResponse<List<DailyReportResponse>> myDailyReports(
            @RequestParam(value = "memberUserId", required = false) Long memberUserId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.myDailyReports(currentUserId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "保存日报", description = "创建或更新日报，id 为空时创建")
    @PostMapping("/daily-report/save")
    public ApiResponse<Map<String, Long>> saveDailyReport(@RequestBody DailyReportSaveRequest request) {
        return ApiResponse.success(Map.of("id", processService.saveDailyReport(request)));
    }

    @Operation(summary = "查询我的周报", description = "按当前用户数据权限查询周报列表")
    @DataPermissionRequired
    @GetMapping("/weekly-report/my-list")
    public ApiResponse<List<WeeklyReportResponse>> myWeeklyReports(
            @RequestParam(value = "memberUserId", required = false) Long memberUserId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(processService.myWeeklyReports(currentUserId, memberUserId,
                permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "保存周报", description = "创建或更新周报，id 为空时创建")
    @PostMapping("/weekly-report/save")
    public ApiResponse<Map<String, Long>> saveWeeklyReport(@RequestBody WeeklyReportSaveRequest request) {
        return ApiResponse.success(Map.of("id", processService.saveWeeklyReport(request)));
    }

    @Operation(summary = "删除日报", description = "按日报 ID 逻辑删除")
    @DeleteMapping("/daily-report/delete/{id}")
    public ApiResponse<Map<String, Boolean>> deleteDailyReport(@PathVariable("id") Long id) {
        return ApiResponse.success(Map.of("success", processService.deleteDailyReport(id)));
    }

    private Long parseUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(userId.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private DataPermission permission(Long currentUserId, String dataScope, String divisionId,
                                      String officeId, String customUserIds) {
        return DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds);
    }
}
