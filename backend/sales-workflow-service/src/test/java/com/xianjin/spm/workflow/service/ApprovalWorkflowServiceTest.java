package com.xianjin.spm.workflow.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.workflow.dto.ApprovalInstanceResponse;
import com.xianjin.spm.workflow.dto.ApprovalTaskResponse;
import com.xianjin.spm.workflow.dto.FeishuApprovalCallbackRequest;
import com.xianjin.spm.workflow.repository.ApprovalWorkflowRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApprovalWorkflowServiceTest {
    private final ApprovalWorkflowRepository repository = mock(ApprovalWorkflowRepository.class);
    private final ApprovalWorkflowService service = new ApprovalWorkflowService(repository);

    @Test
    void handleFeishuApprovalCallbackShouldHandleTaskByTaskId() {
        FeishuApprovalCallbackRequest request = new FeishuApprovalCallbackRequest(
                "evt-1", "approval_instance", null, 10L, 1, null, "同意", 5L);
        when(repository.findTaskById(10L)).thenReturn(Optional.of(pendingTask()));
        when(repository.handleTask(10L, 1, "同意", 5L)).thenReturn(1);
        when(repository.findInstanceById(1L)).thenReturn(Optional.of(instance()));
        when(repository.findTasksByInstanceId(1L)).thenReturn(List.of(approvedTask()));

        ApprovalInstanceResponse response = service.handleFeishuApprovalCallback(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.tasks()).hasSize(1);
        verify(repository).finishInstance(1L, 1, 5L);
    }

    @Test
    void handleFeishuApprovalCallbackShouldHandleFirstPendingTaskByInstanceId() {
        FeishuApprovalCallbackRequest request = new FeishuApprovalCallbackRequest(
                "evt-1", "approval_instance", 1L, null, null, "REJECT", "驳回", null);
        when(repository.findFirstPendingTaskByInstanceId(1L)).thenReturn(Optional.of(pendingTask()));
        when(repository.handleTask(10L, 2, "驳回", 0L)).thenReturn(1);
        when(repository.findInstanceById(1L)).thenReturn(Optional.of(instance()));
        when(repository.findTasksByInstanceId(1L)).thenReturn(List.of(rejectedTask()));

        ApprovalInstanceResponse response = service.handleFeishuApprovalCallback(request);

        assertThat(response.tasks().get(0).approveStatus()).isEqualTo(2);
        verify(repository).finishInstance(1L, 2, 0L);
    }

    @Test
    void handleFeishuApprovalCallbackShouldRejectMissingTask() {
        FeishuApprovalCallbackRequest request = new FeishuApprovalCallbackRequest(
                "evt-1", "approval_instance", null, null, 1, null, "同意", 5L);

        assertThatThrownBy(() -> service.handleFeishuApprovalCallback(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("approval callback task is required");
    }

    private ApprovalInstanceResponse instance() {
        return new ApprovalInstanceResponse(
                1L, "AP202606190001", "FLOW_TARGET_ADJUST", "TARGET_ADJUST", 100L,
                "目标调整审批", 6L, 1, 0, LocalDateTime.now(), null, "remark", List.of());
    }

    private ApprovalTaskResponse pendingTask() {
        return task(0);
    }

    private ApprovalTaskResponse approvedTask() {
        return task(1);
    }

    private ApprovalTaskResponse rejectedTask() {
        return task(2);
    }

    private ApprovalTaskResponse task(Integer approveStatus) {
        return new ApprovalTaskResponse(
                10L, 1L, "AP202606190001", "目标调整审批", "TARGET_ADJUST", 100L,
                1, "MVP单节点审批", 5L, null, approveStatus, null, null, LocalDateTime.now());
    }
}
