package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiTaskCreateRequest;
import com.xianjin.spm.ai.dto.AiTaskResponse;
import com.xianjin.spm.ai.service.AiTaskService;
import com.xianjin.spm.common.ApiResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * AI任务Controller契约测试。
 */
class AiTaskControllerTest {
    private final AiTaskService aiTaskService = mock(AiTaskService.class);
    private final AiTaskController aiTaskController = new AiTaskController(aiTaskService);

    /**
     * 验证创建任务Controller返回统一响应。
     */
    @Test
    void createTaskShouldReturnApiResponse() {
        AiTaskCreateRequest request = new AiTaskCreateRequest(
                "BUSINESS_ANALYSIS",
                "BUSINESS_ANALYSIS_AGENT",
                "DASHBOARD",
                1001L,
                "{\"periodCode\":\"2026-06\"}");
        AiTaskResponse serviceResponse = taskResponse();
        when(aiTaskService.createTask(request)).thenReturn(serviceResponse);

        ApiResponse<AiTaskResponse> response = aiTaskController.createTask(request);

        assertThat(response.code()).isZero();
        assertThat(response.data().taskNo()).isEqualTo("AIT20260619155713001");
        assertThat(response.data().taskStatus()).isEqualTo("PENDING");
    }

    /**
     * 验证任务列表Controller返回统一响应。
     */
    @Test
    void listTasksShouldReturnApiResponse() {
        when(aiTaskService.listTasks("BUSINESS_ANALYSIS", "BUSINESS_ANALYSIS_AGENT", "PENDING"))
                .thenReturn(List.of(taskResponse()));

        ApiResponse<List<AiTaskResponse>> response = aiTaskController.listTasks(
                "BUSINESS_ANALYSIS",
                "BUSINESS_ANALYSIS_AGENT",
                "PENDING");

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
        assertThat(response.data().get(0).agentCode()).isEqualTo("BUSINESS_ANALYSIS_AGENT");
    }

    private AiTaskResponse taskResponse() {
        return new AiTaskResponse(
                1L,
                "AIT20260619155713001",
                "BUSINESS_ANALYSIS",
                "BUSINESS_ANALYSIS_AGENT",
                "DASHBOARD",
                1001L,
                "{\"periodCode\":\"2026-06\"}",
                null,
                "PENDING",
                null,
                null);
    }
}
