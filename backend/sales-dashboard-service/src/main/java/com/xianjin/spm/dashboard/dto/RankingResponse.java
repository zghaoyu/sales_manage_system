package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "排行榜响应")
public record RankingResponse(
        @Schema(description = "快照ID", example = "1") Long id,
        @Schema(description = "周期编码", example = "2026-06") String periodCode,
        @Schema(description = "排行榜类型", example = "POINT") String rankingType,
        @Schema(description = "范围类型：1=销售主任，3=办事处，4=事业部", example = "1") Integer scopeType,
        @Schema(description = "排名对象ID", example = "6") Long scopeId,
        @Schema(description = "排名对象名称", example = "销售主任张三") String scopeName,
        @Schema(description = "上级范围ID", example = "100") Long parentScopeId,
        @Schema(description = "排名", example = "1") Integer rankNo,
        @Schema(description = "积分值", example = "120.0000") BigDecimal scoreValue,
        @Schema(description = "环比/同比变化率", example = "0.0000") BigDecimal compareRate,
        @Schema(description = "快照日期", example = "2026-06-19") LocalDate snapshotDate
) {
}
