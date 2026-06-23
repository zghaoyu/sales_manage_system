package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 飞书知识库节点保存请求。
 *
 * @param spaceId 知识空间 ID
 * @param parentId 父节点 ID
 * @param nodeCode 节点编码
 * @param nodeTitle 节点标题
 * @param nodeType 节点类型
 * @param sourceType 来源类型
 * @param sourceId 来源 ID
 */
@Schema(description = "飞书知识库节点保存请求")
public record FeishuWikiNodeRequest(
        @Schema(description = "知识空间 ID", example = "1")
        @NotNull(message = "spaceId不能为空")
        Long spaceId,

        @Schema(description = "父级节点 ID，根节点填 0", example = "0")
        Long parentId,

        @Schema(description = "本系统节点编码", example = "SALES_SCRIPT")
        @NotBlank(message = "nodeCode不能为空")
        String nodeCode,

        @Schema(description = "节点标题", example = "销售话术")
        @NotBlank(message = "nodeTitle不能为空")
        String nodeTitle,

        @Schema(description = "节点类型：1目录，2文档，3表格，4多维表格", example = "1")
        Integer nodeType,

        @Schema(description = "来源类型", example = "MANUAL")
        String sourceType,

        @Schema(description = "来源 ID", example = "0")
        Long sourceId) {
}
