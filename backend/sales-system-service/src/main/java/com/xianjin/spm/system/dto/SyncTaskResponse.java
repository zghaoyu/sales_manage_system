package com.xianjin.spm.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "同步任务状态")
public record SyncTaskResponse(
        String taskNo,
        String taskType,
        String taskStatus,
        Integer totalDeptCount,
        Integer syncedDeptCount,
        Integer totalUserCount,
        Integer syncedUserCount,
        Integer failedCount,
        String currentStatus,
        String failureReason,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
