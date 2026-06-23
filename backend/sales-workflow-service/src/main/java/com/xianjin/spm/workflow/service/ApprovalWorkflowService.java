package com.xianjin.spm.workflow.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.workflow.dto.ApprovalFlowConfigRequest;
import com.xianjin.spm.workflow.dto.ApprovalFlowConfigResponse;
import com.xianjin.spm.workflow.dto.ApprovalFlowStatusRequest;
import com.xianjin.spm.workflow.dto.ApprovalInstanceResponse;
import com.xianjin.spm.workflow.dto.ApprovalInstanceStartRequest;
import com.xianjin.spm.workflow.dto.ApprovalTaskHandleRequest;
import com.xianjin.spm.workflow.dto.ApprovalTaskResponse;
import com.xianjin.spm.workflow.dto.FeishuApprovalCallbackRequest;
import com.xianjin.spm.workflow.repository.ApprovalWorkflowRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通用审批流应用服务。
 *
 * <p>边界: 本轮只做 MVP 单节点审批骨架，先满足目标调整、计划变更等业务接入统一审批入口；
 * 多节点解析、转交、加签和 Flowable BPMN 编排等能力留到审批规则确认后扩展。</p>
 */
@Service
public class ApprovalWorkflowService {
    private static final int FLOW_STATUS_ENABLED = 1;
    private static final int INSTANCE_STATUS_APPROVED = 1;
    private static final int INSTANCE_STATUS_REJECTED = 2;
    private static final int TASK_STATUS_PENDING = 0;
    private static final int TASK_STATUS_APPROVED = 1;
    private static final int TASK_STATUS_REJECTED = 2;
    private static final DateTimeFormatter INSTANCE_NO_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ApprovalWorkflowRepository approvalWorkflowRepository;

    public ApprovalWorkflowService(ApprovalWorkflowRepository approvalWorkflowRepository) {
        this.approvalWorkflowRepository = approvalWorkflowRepository;
    }

    /**
     * 查询审批流配置列表。
     *
     * @param bizType 业务类型
     * @param flowStatus 审批流状态
     * @return 审批流配置列表
     */
    public List<ApprovalFlowConfigResponse> flowConfigs(String bizType, Integer flowStatus) {
        return approvalWorkflowRepository.findFlowConfigs(bizType, flowStatus);
    }

    /**
     * 创建审批流配置。
     *
     * @param request 审批流配置请求
     * @param operatorUserIdHeader gateway 透传的操作人用户 ID
     * @return 创建后的审批流配置
     * @throws BusinessException 流程编码已存在或用户上下文缺失
     */
    @Transactional
    public ApprovalFlowConfigResponse createFlowConfig(
            ApprovalFlowConfigRequest request, String operatorUserIdHeader) {
        Long operatorUserId = parseRequiredUserId(operatorUserIdHeader);
        approvalWorkflowRepository.findFlowConfigByCode(request.flowCode()).ifPresent(config -> {
            throw new BusinessException(409, "approval flow code already exists");
        });
        approvalWorkflowRepository.createFlowConfig(request, operatorUserId);
        return approvalWorkflowRepository.findFlowConfigByCode(request.flowCode())
                .orElseThrow(() -> new BusinessException(500, "approval flow config create failed"));
    }

    /**
     * 修改审批流配置。
     *
     * @param request 审批流配置请求
     * @param operatorUserIdHeader gateway 透传的操作人用户 ID
     * @return 修改后的审批流配置
     * @throws BusinessException 审批流不存在或用户上下文缺失
     */
    @Transactional
    public ApprovalFlowConfigResponse updateFlowConfig(
            ApprovalFlowConfigRequest request, String operatorUserIdHeader) {
        if (request.id() == null) {
            throw new BusinessException(400, "id is required");
        }
        Long operatorUserId = parseRequiredUserId(operatorUserIdHeader);
        int affectedRows = approvalWorkflowRepository.updateFlowConfig(request, operatorUserId);
        if (affectedRows == 0) {
            throw new BusinessException(404, "approval flow config not found");
        }
        return approvalWorkflowRepository.findFlowConfigByCode(request.flowCode())
                .orElseThrow(() -> new BusinessException(404, "approval flow config not found"));
    }

    /**
     * 启停审批流配置。
     *
     * @param request 启停请求
     * @param operatorUserIdHeader gateway 透传的操作人用户 ID
     * @return 更新后的审批流配置列表
     * @throws BusinessException 审批流不存在、状态非法或用户上下文缺失
     */
    @Transactional
    public List<ApprovalFlowConfigResponse> updateFlowStatus(
            ApprovalFlowStatusRequest request, String operatorUserIdHeader) {
        if (request.flowStatus() != 0 && request.flowStatus() != FLOW_STATUS_ENABLED) {
            throw new BusinessException(400, "invalid flow status");
        }
        Long operatorUserId = parseRequiredUserId(operatorUserIdHeader);
        int affectedRows = approvalWorkflowRepository.updateFlowStatus(request.id(), request.flowStatus(), operatorUserId);
        if (affectedRows == 0) {
            throw new BusinessException(404, "approval flow config not found");
        }
        return approvalWorkflowRepository.findFlowConfigs(null, null);
    }

    /**
     * 发起审批实例。
     *
     * @param request 发起审批实例请求
     * @param applyUserIdHeader gateway 透传的申请人用户 ID
     * @return 审批实例详情
     * @throws BusinessException 流程未启用、审批人缺失或用户上下文缺失
     */
    @Transactional
    public ApprovalInstanceResponse startInstance(
            ApprovalInstanceStartRequest request, String applyUserIdHeader) {
        Long applyUserId = parseRequiredUserId(applyUserIdHeader);
        approvalWorkflowRepository.findEnabledFlowConfigByCode(request.flowCode())
                .orElseThrow(() -> new BusinessException(404, "enabled approval flow config not found"));
        if (request.approverUserId() == null && (request.approverRoleCode() == null || request.approverRoleCode().isBlank())) {
            throw new BusinessException(400, "approver is required");
        }

        String instanceNo = nextInstanceNo();
        approvalWorkflowRepository.createInstance(
                instanceNo, request.flowCode(), request.bizType(), request.bizId(),
                request.title(), applyUserId, request.remark());
        ApprovalInstanceResponse instance = approvalWorkflowRepository.findInstanceByNo(instanceNo)
                .orElseThrow(() -> new BusinessException(500, "approval instance create failed"));
        approvalWorkflowRepository.createFirstTask(
                instance.id(), request.approverUserId(), request.approverRoleCode(), applyUserId);
        return instanceWithTasks(instance);
    }

    /**
     * 查询当前用户待办审批任务。
     *
     * @param userIdHeader gateway 透传的用户 ID
     * @param roleCodesHeader gateway 透传的角色编码，多个角色用逗号分隔
     * @return 待办审批任务
     * @throws BusinessException 用户上下文缺失
     */
    public List<ApprovalTaskResponse> myPendingTasks(String userIdHeader, String roleCodesHeader) {
        Long userId = parseRequiredUserId(userIdHeader);
        return approvalWorkflowRepository.findPendingTasks(userId, parseRoleCodes(roleCodesHeader));
    }

    /**
     * 查询当前用户已办审批任务。
     *
     * @param userIdHeader gateway 透传的用户 ID
     * @param roleCodesHeader gateway 透传的角色编码，多个角色用逗号分隔
     * @return 已办审批任务
     * @throws BusinessException 用户上下文缺失
     */
    public List<ApprovalTaskResponse> myDoneTasks(String userIdHeader, String roleCodesHeader) {
        Long userId = parseRequiredUserId(userIdHeader);
        return approvalWorkflowRepository.findDoneTasks(userId, parseRoleCodes(roleCodesHeader));
    }

    /**
     * 查询审批实例详情。
     *
     * @param instanceId 审批实例 ID
     * @return 审批实例详情
     * @throws BusinessException 审批实例不存在
     */
    public ApprovalInstanceResponse instanceDetail(Long instanceId) {
        ApprovalInstanceResponse instance = approvalWorkflowRepository.findInstanceById(instanceId)
                .orElseThrow(() -> new BusinessException(404, "approval instance not found"));
        return instanceWithTasks(instance);
    }

    /**
     * 处理审批任务。
     *
     * @param request 审批任务处理请求
     * @param operatorUserIdHeader gateway 透传的操作人用户 ID
     * @param roleCodesHeader gateway 透传的角色编码，多个角色用逗号分隔
     * @return 审批实例详情
     * @throws BusinessException 任务不存在、无权限、任务已处理或状态非法
     */
    @Transactional
    public ApprovalInstanceResponse handleTask(
            ApprovalTaskHandleRequest request, String operatorUserIdHeader, String roleCodesHeader) {
        Long operatorUserId = parseRequiredUserId(operatorUserIdHeader);
        if (request.approveStatus() != TASK_STATUS_APPROVED && request.approveStatus() != TASK_STATUS_REJECTED) {
            throw new BusinessException(400, "invalid approve status");
        }
        ApprovalTaskResponse task = approvalWorkflowRepository.findTaskById(request.taskId())
                .orElseThrow(() -> new BusinessException(404, "approval task not found"));
        assertTaskPendingAndAllowed(task, operatorUserId, parseRoleCodes(roleCodesHeader));

        int affectedRows = approvalWorkflowRepository.handleTask(
                request.taskId(), request.approveStatus(), request.approveComment(), operatorUserId);
        if (affectedRows == 0) {
            throw new BusinessException(409, "approval task already handled");
        }

        int instanceStatus = request.approveStatus() == TASK_STATUS_APPROVED
                ? INSTANCE_STATUS_APPROVED
                : INSTANCE_STATUS_REJECTED;
        approvalWorkflowRepository.finishInstance(task.instanceId(), instanceStatus, operatorUserId);
        return instanceDetail(task.instanceId());
    }

    /**
     * 处理飞书审批回调。
     *
     * @param request 飞书审批回调请求
     * @return 审批实例详情
     * @throws BusinessException 回调缺少任务定位信息、任务不存在或任务已处理
     */
    @Transactional
    public ApprovalInstanceResponse handleFeishuApprovalCallback(FeishuApprovalCallbackRequest request) {
        int taskStatus = resolveFeishuApproveStatus(request);
        ApprovalTaskResponse task = resolveFeishuCallbackTask(request);
        if (task.approveStatus() != TASK_STATUS_PENDING) {
            throw new BusinessException(409, "approval task already handled");
        }
        Long operatorUserId = request.operatorUserId() == null ? 0L : request.operatorUserId();
        int affectedRows = approvalWorkflowRepository.handleTask(
                task.id(), taskStatus, request.approveComment(), operatorUserId);
        if (affectedRows == 0) {
            throw new BusinessException(409, "approval task already handled");
        }
        int instanceStatus = taskStatus == TASK_STATUS_APPROVED ? INSTANCE_STATUS_APPROVED : INSTANCE_STATUS_REJECTED;
        approvalWorkflowRepository.finishInstance(task.instanceId(), instanceStatus, operatorUserId);
        return instanceDetail(task.instanceId());
    }

    private ApprovalInstanceResponse instanceWithTasks(ApprovalInstanceResponse instance) {
        return new ApprovalInstanceResponse(
                instance.id(),
                instance.instanceNo(),
                instance.flowCode(),
                instance.bizType(),
                instance.bizId(),
                instance.title(),
                instance.applyUserId(),
                instance.currentNodeNo(),
                instance.approveStatus(),
                instance.startTime(),
                instance.endTime(),
                instance.remark(),
                approvalWorkflowRepository.findTasksByInstanceId(instance.id())
        );
    }

    private void assertTaskPendingAndAllowed(ApprovalTaskResponse task, Long operatorUserId, List<String> roleCodes) {
        if (task.approveStatus() != TASK_STATUS_PENDING) {
            throw new BusinessException(409, "approval task already handled");
        }
        boolean matchedUser = task.approverUserId() != null && task.approverUserId().equals(operatorUserId);
        boolean matchedRole = task.approverRoleCode() != null && roleCodes.contains(task.approverRoleCode());
        // WHY: MVP 支持按用户或角色认领审批，后续多节点规则确认后再细化到节点级数据权限。
        if (!matchedUser && !matchedRole) {
            throw new BusinessException(403, "approval task permission denied");
        }
    }

    private ApprovalTaskResponse resolveFeishuCallbackTask(FeishuApprovalCallbackRequest request) {
        if (request.taskId() != null) {
            return approvalWorkflowRepository.findTaskById(request.taskId())
                    .orElseThrow(() -> new BusinessException(404, "approval task not found"));
        }
        if (request.instanceId() != null) {
            return approvalWorkflowRepository.findFirstPendingTaskByInstanceId(request.instanceId())
                    .orElseThrow(() -> new BusinessException(404, "approval task not found"));
        }
        throw new BusinessException(400, "approval callback task is required");
    }

    private int resolveFeishuApproveStatus(FeishuApprovalCallbackRequest request) {
        if (request.approveStatus() != null) {
            if (request.approveStatus() == TASK_STATUS_APPROVED || request.approveStatus() == TASK_STATUS_REJECTED) {
                return request.approveStatus();
            }
            throw new BusinessException(400, "invalid approve status");
        }
        if (request.action() == null || request.action().isBlank()) {
            throw new BusinessException(400, "invalid approve status");
        }
        String action = request.action().trim().toUpperCase();
        if ("APPROVE".equals(action) || "APPROVED".equals(action) || "PASS".equals(action)) {
            return TASK_STATUS_APPROVED;
        }
        if ("REJECT".equals(action) || "REJECTED".equals(action)) {
            return TASK_STATUS_REJECTED;
        }
        throw new BusinessException(400, "invalid approve status");
    }

    private Long parseRequiredUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new BusinessException(401, "missing user context");
        }
        try {
            return Long.valueOf(userIdHeader);
        } catch (NumberFormatException ex) {
            throw new BusinessException(401, "invalid user context");
        }
    }

    private List<String> parseRoleCodes(String roleCodesHeader) {
        if (roleCodesHeader == null || roleCodesHeader.isBlank()) {
            return List.of();
        }
        return Arrays.stream(roleCodesHeader.split(","))
                .map(String::trim)
                .filter(roleCode -> !roleCode.isBlank())
                .toList();
    }

    private String nextInstanceNo() {
        int randomSuffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "AP" + LocalDateTime.now().format(INSTANCE_NO_TIME_FORMATTER) + randomSuffix;
    }
}
