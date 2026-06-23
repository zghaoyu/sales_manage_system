package com.xianjin.spm.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "我的排名响应")
public record MyRankResponse(
        @Schema(description = "是否已生成当前用户排名", example = "true") Boolean found,
        @Schema(description = "排名信息") RankingResponse ranking
) {
}
