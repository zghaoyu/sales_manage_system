package com.xianjin.spm.workflow.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.workflow.dto.ApprovalFlowConfigRequest;
import com.xianjin.spm.workflow.dto.ApprovalFlowConfigResponse;
import com.xianjin.spm.workflow.dto.ApprovalFlowStatusRequest;
import com.xianjin.spm.workflow.dto.ApprovalInstanceResponse;
import com.xianjin.spm.workflow.dto.ApprovalInstanceStartRequest;
import com.xianjin.spm.workflow.dto.ApprovalTaskHandleRequest;
import com.xianjin.spm.workflow.dto.ApprovalTaskResponse;
import com.xianjin.spm.workflow.dto.FeishuApprovalCallbackRequest;
import com.xianjin.spm.workflow.service.ApprovalWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通用审批流接口。
 *
 * <p>边界: 本轮实现第 11 部分补充清单中的审批流入口和 MVP 单节点处理能力；
 * Flowable 多节点编排、飞书审批通知由后续审批集成任务继续补齐。</p>
 */
@Tag(name = "审批流", description = "通用审批流配置、实例、任务接口")
@Validated
@RestController
@RequestMapping("/api/v1")
public class ApprovalWorkflowController {
    private final ApprovalWorkflowService approvalWorkflowService;

    public ApprovalWorkflowController(ApprovalWorkflowService approvalWorkflowService) {
        this.approvalWorkflowService = approvalWorkflowService;
    }

    /**
     * 查询审批流配置列表。
     *
     * @param bizType 业务类型
     * @param flowStatus 审批流状态
     * @return 审批流配置列表
     */
    @Operation(summary = "审批流配置列表", description = "按业务类型和状态查询 approval_flow_config 中的审批流配置")
    @GetMapping("/approval-flow/config/list")
    public ApiResponse<List<ApprovalFlowConfigResponse>> flowConfigs(
            @RequestParam(value = "bizType", required = false) String bizType,
            @RequestParam(value = "flowStatus", required = false) Integer flowStatus) {
        return ApiResponse.success(approvalWorkflowService.flowConfigs(bizType, flowStatus));
    }

    /**
     * 新增审批流配置。
     *
     * @param userId gateway 透传的用户 ID
     * @param request 审批流配置请求
     * @return 创建后的审批流配置
     */
    @Operation(summary = "新增审批流配置", description = "创建通用审批流配置，流程编码必须唯一")
    @PostMapping("/approval-flow/config/create")
    public ApiResponse<ApprovalFlowConfigResponse> createFlowConfig(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ApprovalFlowConfigRequest request) {
        return ApiResponse.success(approvalWorkflowService.createFlowConfig(request, userId));
    }

    /**
     * 修改审批流配置。
     *
     * @param userId gateway 透传的用户 ID
     * @param request 审批流配置请求
     * @return 修改后的审批流配置
     */
    @Operation(summary = "修改审批流配置", description = "按 ID 修改通用审批流配置")
    @PutMapping("/approval-flow/config/update")
    public ApiResponse<ApprovalFlowConfigResponse> updateFlowConfig(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ApprovalFlowConfigRequest request) {
        return ApiResponse.success(approvalWorkflowService.updateFlowConfig(request, userId));
    }

    /**
     * 启停审批流配置。
     *
     * @param userId gateway 透传的用户 ID
     * @param request 启停请求
     * @return 审批流配置列表
     */
    @Operation(summary = "启停审批流配置", description = "按 ID 启用或禁用审批流配置")
    @PutMapping("/approval-flow/config/status")
    public ApiResponse<List<ApprovalFlowConfigResponse>> updateFlowStatus(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ApprovalFlowStatusRequest request) {
        return ApiResponse.success(approvalWorkflowService.updateFlowStatus(request, userId));
    }

    /**
     * 发起审批实例。
     *
     * @param userId gateway 透传的申请人用户 ID
     * @param request 发起审批实例请求
     * @return 审批实例详情
     */
    @Operation(summary = "发起审批实例", description = "根据已启用的审批流配置发起 MVP 单节点审批实例")
    @PostMapping("/approval/instance/start")
    public ApiResponse<ApprovalInstanceResponse> startInstance(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ApprovalInstanceStartRequest request) {
        return ApiResponse.success(approvalWorkflowService.startInstance(request, userId));
    }

    /**
     * 查询我的待办审批。
     *
     * @param userId gateway 透传的用户 ID
     * @param roleCodes gateway 透传的角色编码
     * @return 当前用户待办审批任务
     */
    @Operation(summary = "我的待办审批", description = "根据 X-User-Id 和 X-User-Role-Codes 查询待审批任务")
    @GetMapping("/approval/task/my-pending")
    public ApiResponse<List<ApprovalTaskResponse>> myPendingTasks(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role-Codes", required = false) String roleCodes) {
        return ApiResponse.success(approvalWorkflowService.myPendingTasks(userId, roleCodes));
    }

    /**
     * 查询我的已办审批。
     *
     * @param userId gateway 透传的用户 ID
     * @param roleCodes gateway 透传的角色编码
     * @return 当前用户已办审批任务
     */
    @Operation(summary = "我的已办审批", description = "根据 X-User-Id 和 X-User-Role-Codes 查询已处理审批任务")
    @GetMapping("/approval/task/my-done")
    public ApiResponse<List<ApprovalTaskResponse>> myDoneTasks(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role-Codes", required = false) String roleCodes) {
        return ApiResponse.success(approvalWorkflowService.myDoneTasks(userId, roleCodes));
    }

    /**
     * 查询审批详情。
     *
     * @param id 审批实例 ID
     * @return 审批实例详情
     */
    @Operation(summary = "审批详情", description = "按审批实例 ID 查询实例和任务明细")
    @GetMapping("/approval/instance/{id}")
    public ApiResponse<ApprovalInstanceResponse> instanceDetail(@PathVariable("id") Long id) {
        return ApiResponse.success(approvalWorkflowService.instanceDetail(id));
    }

    /**
     * 审批处理。
     *
     * @param userId gateway 透传的用户 ID
     * @param roleCodes gateway 透传的角色编码
     * @param request 审批处理请求
     * @return 处理后的审批实例详情
     */
    @Operation(summary = "审批处理", description = "处理当前用户可审批的待办任务，仅支持通过或驳回")
    @PostMapping("/approval/task/handle")
    public ApiResponse<ApprovalInstanceResponse> handleTask(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role-Codes", required = false) String roleCodes,
            @Valid @RequestBody ApprovalTaskHandleRequest request) {
        return ApiResponse.success(approvalWorkflowService.handleTask(request, userId, roleCodes));
    }

    /**
     * 处理飞书审批回调。
     *
     * @param request 飞书审批回调请求
     * @return 处理后的审批实例详情
     */
    @Operation(summary = "飞书审批回调", description = "接收飞书审批回调并更新本系统审批任务和实例状态")
    @PostMapping("/approval/feishu/callback")
    public ApiResponse<ApprovalInstanceResponse> handleFeishuApprovalCallback(
            @RequestBody FeishuApprovalCallbackRequest request) {
        return ApiResponse.success(approvalWorkflowService.handleFeishuApprovalCallback(request));
    }
}
