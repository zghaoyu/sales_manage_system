package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书知识文档响应。
 *
 * @param id 文档 ID
 * @param nodeId 节点 ID
 * @param docNo 文档编号
 * @param docTitle 文档标题
 * @param docType 文档类型
 * @param feishuDocToken 飞书文档 Token
 * @param feishuUrl 飞书文档链接
 * @param isVectorized 是否已向量化
 * @param docStatus 文档状态
 */
@Schema(description = "飞书知识文档响应")
public record FeishuWikiDocumentResponse(
        @Schema(description = "文档 ID", example = "1")
        Long id,

        @Schema(description = "知识库节点 ID", example = "1")
        Long nodeId,

        @Schema(description = "文档编号", example = "DOC202606170001")
        String docNo,

        @Schema(description = "文档标题", example = "优秀案例：佛山夜场动销")
        String docTitle,

        @Schema(description = "文档类型", example = "3")
        Integer docType,

        @Schema(description = "飞书文档 Token", example = "mock_doc_token")
        String feishuDocToken,

        @Schema(description = "飞书文档链接", example = "https://xianjin.feishu.cn/wiki/mock")
        String feishuUrl,

        @Schema(description = "是否已向量化：0否，1是", example = "0")
        Integer isVectorized,

        @Schema(description = "状态：0草稿，1发布，2下架", example = "1")
        Integer docStatus) {
}
