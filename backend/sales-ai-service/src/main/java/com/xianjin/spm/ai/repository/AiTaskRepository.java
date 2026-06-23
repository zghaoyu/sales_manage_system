package com.xianjin.spm.ai.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.ai.dto.AiTaskCreateRequest;
import com.xianjin.spm.ai.dto.AiTaskResponse;
import com.xianjin.spm.ai.entity.AiTask;
import com.xianjin.spm.ai.mapper.AiTaskMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * AI任务数据访问层。
 */
@Repository
public class AiTaskRepository {
    private static final DateTimeFormatter TASK_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final AiTaskMapper aiTaskMapper;

    public AiTaskRepository(AiTaskMapper aiTaskMapper) {
        this.aiTaskMapper = aiTaskMapper;
    }

    /**
     * 创建AI任务。
     *
     * @param request 任务创建请求
     * @return 创建后的任务
     */
    public AiTaskResponse createTask(AiTaskCreateRequest request) {
        AiTask task = new AiTask();
        task.setTaskNo(nextTaskNo());
        task.setTaskType(request.taskType());
        task.setAgentCode(request.agentCode());
        task.setBizType(request.bizType());
        task.setBizId(request.bizId());
        task.setRequestJson(request.requestJson());
        task.setTaskStatus("PENDING");
        aiTaskMapper.insert(task);
        return toResponse(task);
    }

    /**
     * 查询AI任务列表。
     *
     * @param taskType 任务类型
     * @param agentCode Agent编码
     * @param taskStatus 任务状态
     * @return 任务列表
     */
    public List<AiTaskResponse> findTasks(String taskType, String agentCode, String taskStatus) {
        LambdaQueryWrapper<AiTask> wrapper = new LambdaQueryWrapper<AiTask>()
                .eq(taskType != null, AiTask::getTaskType, taskType)
                .eq(agentCode != null, AiTask::getAgentCode, agentCode)
                .eq(taskStatus != null, AiTask::getTaskStatus, taskStatus)
                .orderByDesc(AiTask::getId);
        return aiTaskMapper.selectList(wrapper).stream().map(this::toResponse).toList();
    }

    private String nextTaskNo() {
        return "AIT" + LocalDateTime.now().format(TASK_NO_FORMATTER);
    }

    private AiTaskResponse toResponse(AiTask task) {
        return new AiTaskResponse(
                task.getId(), task.getTaskNo(), task.getTaskType(), task.getAgentCode(),
                task.getBizType(), task.getBizId(), task.getRequestJson(), task.getResultJson(),
                task.getTaskStatus(), task.getErrorMessage(), task.getCreateTime());
    }
}
