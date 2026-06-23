package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.dto.AiTaskCreateRequest;
import com.xianjin.spm.ai.dto.AiTaskResponse;
import com.xianjin.spm.ai.service.AiTaskService;
import com.xianjin.spm.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI任务接口。
 */
@Tag(name = "AI任务中心", description = "AI任务创建和查询接口")
@Validated
@RestController
@RequestMapping("/api/v1/ai-task")
public class AiTaskController {
    private final AiTaskService aiTaskService;

    public AiTaskController(AiTaskService aiTaskService) {
        this.aiTaskService = aiTaskService;
    }

    /**
     * 创建AI任务。
     *
     * @param request 任务创建请求
     * @return 创建后的任务
     */
    @Operation(summary = "创建AI任务", description = "落库AI任务请求上下文，默认状态为PENDING")
    @PostMapping("/create")
    public ApiResponse<AiTaskResponse> createTask(@Valid @RequestBody AiTaskCreateRequest request) {
        return ApiResponse.success(aiTaskService.createTask(request));
    }

    /**
     * 查询AI任务列表。
     *
     * @param taskType 任务类型
     * @param agentCode Agent编码
     * @param taskStatus 任务状态
     * @return AI任务列表
     */
    @Operation(summary = "查询AI任务列表", description = "按任务类型、Agent编码和任务状态查询AI任务")
    @GetMapping("/list")
    public ApiResponse<List<AiTaskResponse>> listTasks(
            @RequestParam(value = "taskType", required = false) String taskType,
            @RequestParam(value = "agentCode", required = false) String agentCode,
            @RequestParam(value = "taskStatus", required = false) String taskStatus) {
        return ApiResponse.success(aiTaskService.listTasks(taskType, agentCode, taskStatus));
    }
}
