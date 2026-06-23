package com.xianjin.spm.ai.service;

import com.xianjin.spm.ai.dto.AiTaskCreateRequest;
import com.xianjin.spm.ai.dto.AiTaskResponse;
import com.xianjin.spm.ai.repository.AiTaskRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * AI任务应用服务。
 */
@Service
public class AiTaskService {
    private final AiTaskRepository aiTaskRepository;

    public AiTaskService(AiTaskRepository aiTaskRepository) {
        this.aiTaskRepository = aiTaskRepository;
    }

    /**
     * 创建AI任务。
     *
     * @param request 任务创建请求
     * @return 创建后的任务
     */
    public AiTaskResponse createTask(AiTaskCreateRequest request) {
        return aiTaskRepository.createTask(request);
    }

    /**
     * 查询AI任务列表。
     *
     * @param taskType 任务类型
     * @param agentCode Agent编码
     * @param taskStatus 任务状态
     * @return 任务列表
     */
    public List<AiTaskResponse> listTasks(String taskType, String agentCode, String taskStatus) {
        return aiTaskRepository.findTasks(taskType, agentCode, taskStatus);
    }
}
