package com.xianjin.spm.workflow.controller;

import com.xianjin.spm.workflow.dto.ApprovalInstanceResponse;
import com.xianjin.spm.workflow.service.ApprovalWorkflowService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApprovalWorkflowControllerTest {
    private final ApprovalWorkflowService service = mock(ApprovalWorkflowService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ApprovalWorkflowController(service)).build();

    @Test
    void handleFeishuApprovalCallbackShouldReturnUnifiedResponse() throws Exception {
        when(service.handleFeishuApprovalCallback(any())).thenReturn(instance());

        mockMvc.perform(post("/api/v1/approval/feishu/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventId": "evt-1",
                                  "eventType": "approval_instance",
                                  "taskId": 10,
                                  "approveStatus": 1,
                                  "approveComment": "同意",
                                  "operatorUserId": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.instanceNo").value("AP202606190001"));
    }

    private ApprovalInstanceResponse instance() {
        return new ApprovalInstanceResponse(
                1L, "AP202606190001", "FLOW_TARGET_ADJUST", "TARGET_ADJUST", 100L,
                "目标调整审批", 6L, 1, 1, LocalDateTime.now(), LocalDateTime.now(), "remark", List.of());
    }
}
