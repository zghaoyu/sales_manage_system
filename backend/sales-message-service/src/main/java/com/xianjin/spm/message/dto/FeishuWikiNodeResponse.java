package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 飞书知识库节点树响应。
 *
 * @param id 节点 ID
 * @param spaceId 空间 ID
 * @param parentId 父节点 ID
 * @param nodeCode 节点编码
 * @param nodeTitle 节点标题
 * @param nodeType 节点类型
 * @param feishuNodeToken 飞书节点 Token
 * @param children 子节点
 */
@Schema(description = "飞书知识库节点响应")
public record FeishuWikiNodeResponse(
        @Schema(description = "节点 ID", example = "1")
        Long id,

        @Schema(description = "知识空间 ID", example = "1")
        Long spaceId,

        @Schema(description = "父节点 ID", example = "0")
        Long parentId,

        @Schema(description = "节点编码", example = "SALES_SCRIPT")
        String nodeCode,

        @Schema(description = "节点标题", example = "销售话术")
        String nodeTitle,

        @Schema(description = "节点类型：1目录，2文档，3表格，4多维表格", example = "1")
        Integer nodeType,

        @Schema(description = "飞书节点 Token", example = "mock_node_token")
        String feishuNodeToken,

        @Schema(description = "子节点")
        List<FeishuWikiNodeResponse> children) {
}
