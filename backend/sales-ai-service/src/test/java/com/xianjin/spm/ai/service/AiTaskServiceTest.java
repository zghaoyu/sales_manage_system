package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiTaskCreateRequest;
import com.xianjin.spm.ai.dto.AiTaskResponse;
import com.xianjin.spm.ai.repository.AiTaskRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * AI任务服务测试。
 */
class AiTaskServiceTest {
    private final AiTaskRepository aiTaskRepository = mock(AiTaskRepository.class);
    private final AiTaskService aiTaskService = new AiTaskService(aiTaskRepository);

    /**
     * 验证创建任务委托Repository执行。
     */
    @Test
    void createTaskShouldDelegateToRepository() {
        AiTaskCreateRequest request = new AiTaskCreateRequest(
                "BUSINESS_ANALYSIS",
                "BUSINESS_ANALYSIS_AGENT",
                "DASHBOARD",
                1001L,
                "{\"periodCode\":\"2026-06\"}");
        AiTaskResponse task = taskResponse();
        when(aiTaskRepository.createTask(request)).thenReturn(task);

        AiTaskResponse response = aiTaskService.createTask(request);

        assertThat(response.taskStatus()).isEqualTo("PENDING");
        verify(aiTaskRepository).createTask(request);
    }

    /**
     * 验证任务列表查询按条件透传。
     */
    @Test
    void listTasksShouldDelegateFiltersToRepository() {
        when(aiTaskRepository.findTasks("BUSINESS_ANALYSIS", "BUSINESS_ANALYSIS_AGENT", "PENDING"))
                .thenReturn(List.of(taskResponse()));

        List<AiTaskResponse> tasks = aiTaskService.listTasks("BUSINESS_ANALYSIS", "BUSINESS_ANALYSIS_AGENT", "PENDING");

        assertThat(tasks).hasSize(1);
        verify(aiTaskRepository).findTasks("BUSINESS_ANALYSIS", "BUSINESS_ANALYSIS_AGENT", "PENDING");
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
