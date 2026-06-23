package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuApprovalDefinitionRequest;
import com.xianjin.spm.message.dto.FeishuApprovalDefinitionResponse;
import com.xianjin.spm.message.dto.FeishuApprovalInstanceCreateRequest;
import com.xianjin.spm.message.dto.FeishuApprovalInstanceResponse;
import com.xianjin.spm.message.dto.FeishuApprovalTaskResponse;
import com.xianjin.spm.message.dto.FeishuCallbackRequest;
import com.xianjin.spm.message.dto.FeishuOperationResponse;
import com.xianjin.spm.message.service.FeishuMockService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书审批集成接口。
 *
 * <p>WHY: 业务审批主流程由 workflow-service 负责；本服务只保留飞书审批定义、实例、
 * 任务和回调的集成边界，后续通过消息或服务调用与流程引擎打通。</p>
 */
@Tag(name = "审批流", description = "飞书审批定义、审批实例、审批任务和审批回调接口")
@Validated
@RestController
@RequestMapping("/api/v1/feishu")
public class FeishuApprovalController {
    private final FeishuMockService feishuMockService;

    public FeishuApprovalController(FeishuMockService feishuMockService) {
        this.feishuMockService = feishuMockService;
    }

    /**
     * 查询审批定义列表。
     *
     * @return 审批定义列表
     */
    @Operation(summary = "审批定义列表", description = "查询飞书审批定义列表，覆盖目标调整、计划变更、评分申诉等场景")
    @GetMapping("/approval-definition/list")
    public ApiResponse<List<FeishuApprovalDefinitionResponse>> approvalDefinitions() {
        return ApiResponse.success(feishuMockService.approvalDefinitions());
    }

    /**
     * 创建审批定义。
     *
     * @param request 审批定义请求
     * @return 操作结果
     */
    @Operation(summary = "创建审批定义", description = "创建飞书审批定义占位接口，后续同步到 feishu_approval_definition")
    @PostMapping("/approval-definition/create")
    public ApiResponse<FeishuOperationResponse> createApprovalDefinition(
            @Valid @RequestBody FeishuApprovalDefinitionRequest request) {
        return ApiResponse.success(feishuMockService.accepted("APPROVAL_DEFINITION_CREATE"));
    }

    /**
     * 修改审批定义。
     *
     * @param request 审批定义请求
     * @return 操作结果
     */
    @Operation(summary = "修改审批定义", description = "修改飞书审批定义占位接口")
    @PutMapping("/approval-definition/update")
    public ApiResponse<FeishuOperationResponse> updateApprovalDefinition(
            @Valid @RequestBody FeishuApprovalDefinitionRequest request) {
        return ApiResponse.success(feishuMockService.accepted("APPROVAL_DEFINITION_UPDATE"));
    }

    /**
     * 启停审批定义。
     *
     * @param id 审批定义 ID
     * @return 操作结果
     */
    @Operation(summary = "启停审批定义", description = "按审批定义 ID 启用或停用飞书审批定义")
    @PutMapping("/approval-definition/status/{id}")
    public ApiResponse<FeishuOperationResponse> updateApprovalDefinitionStatus(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("APPROVAL_DEFINITION_STATUS_" + id));
    }

    /**
     * 同步飞书审批定义。
     *
     * @return 操作结果
     */
    @Operation(summary = "同步飞书审批定义", description = "从飞书开放平台同步审批定义；当前返回 mock 成功")
    @PostMapping("/approval-definition/sync")
    public ApiResponse<FeishuOperationResponse> syncApprovalDefinition() {
        return ApiResponse.success(feishuMockService.accepted("APPROVAL_DEFINITION_SYNC"));
    }

    /**
     * 发起飞书审批。
     *
     * @param request 发起审批请求
     * @return 审批实例
     */
    @Operation(summary = "发起飞书审批", description = "发起目标调整、计划变更、评分申诉等飞书审批实例")
    @PostMapping("/approval-instance/create")
    public ApiResponse<FeishuApprovalInstanceResponse> createApprovalInstance(
            @Valid @RequestBody FeishuApprovalInstanceCreateRequest request) {
        return ApiResponse.success(feishuMockService.createApprovalInstance(request));
    }

    /**
     * 查询审批实例列表。
     *
     * @return 审批实例列表
     */
    @Operation(summary = "审批实例列表", description = "查询飞书审批实例占位列表")
    @GetMapping("/approval-instance/list")
    public ApiResponse<List<FeishuApprovalInstanceResponse>> approvalInstances() {
        return ApiResponse.success(feishuMockService.approvalInstances());
    }

    /**
     * 查询审批实例详情。
     *
     * @param id 审批实例 ID
     * @return 审批实例详情
     */
    @Operation(summary = "审批实例详情", description = "按审批实例 ID 查询飞书审批实例详情")
    @GetMapping("/approval-instance/{id}")
    public ApiResponse<FeishuApprovalInstanceResponse> approvalInstance(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.approvalInstances().get(0));
    }

    /**
     * 撤回审批。
     *
     * @param id 审批实例 ID
     * @return 操作结果
     */
    @Operation(summary = "撤回审批", description = "撤回飞书审批实例占位接口")
    @PostMapping("/approval-instance/cancel/{id}")
    public ApiResponse<FeishuOperationResponse> cancelApprovalInstance(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("APPROVAL_INSTANCE_CANCEL_" + id));
    }

    /**
     * 查询审批任务列表。
     *
     * @return 审批任务列表
     */
    @Operation(summary = "审批任务列表", description = "查询飞书审批任务占位列表")
    @GetMapping("/approval-task/list")
    public ApiResponse<List<FeishuApprovalTaskResponse>> approvalTasks() {
        return ApiResponse.success(feishuMockService.approvalTasks());
    }

    /**
     * 处理审批回调。
     *
     * @param request 回调请求
     * @return 操作结果
     */
    @Operation(summary = "处理审批回调", description = "接收飞书审批回调；当前仅做 mock 确认，未做签名校验和落库")
    @PostMapping("/approval/callback")
    public ApiResponse<FeishuOperationResponse> approvalCallback(@RequestBody FeishuCallbackRequest request) {
        return ApiResponse.success(feishuMockService.approvalCallback(request));
    }
}
