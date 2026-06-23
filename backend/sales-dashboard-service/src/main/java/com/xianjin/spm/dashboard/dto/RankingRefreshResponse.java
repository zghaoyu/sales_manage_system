package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "排行榜快照刷新响应")
public record RankingRefreshResponse(
        @Schema(description = "周期编码", example = "2026-06") String periodCode,
        @Schema(description = "排行榜类型", example = "POINT") String rankingType,
        @Schema(description = "快照日期", example = "2026-06-19") LocalDate snapshotDate,
        @Schema(description = "刷新快照行数", example = "9") Integer refreshedCount
) {
}
