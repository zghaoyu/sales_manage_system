package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书知识空间响应。
 *
 * @param id 空间 ID
 * @param spaceCode 空间编码
 * @param spaceName 空间名称
 * @param feishuSpaceId 飞书知识空间 ID
 * @param spaceType 空间类型
 * @param spaceStatus 空间状态
 */
@Schema(description = "飞书知识空间响应")
public record FeishuWikiSpaceResponse(
        @Schema(description = "知识空间 ID", example = "1")
        Long id,

        @Schema(description = "知识空间编码", example = "SALES_KNOWLEDGE")
        String spaceCode,

        @Schema(description = "知识空间名称", example = "销售知识库")
        String spaceName,

        @Schema(description = "飞书知识空间 ID", example = "mock_space_id")
        String feishuSpaceId,

        @Schema(description = "空间类型", example = "1")
        Integer spaceType,

        @Schema(description = "状态：0停用，1启用", example = "1")
        Integer spaceStatus) {
}
