package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书知识文档保存请求。
 *
 * @param nodeId 节点 ID
 * @param docNo 文档编号
 * @param docTitle 文档标题
 * @param docType 文档类型
 * @param contentSummary 内容摘要
 * @param contentMd Markdown 内容
 * @param tags 标签
 * @param sourceType 来源类型
 * @param sourceId 来源 ID
 */
@Schema(description = "飞书知识文档保存请求")
public record FeishuWikiDocumentRequest(
        @Schema(description = "知识库节点 ID", example = "1")
        Long nodeId,

        @Schema(description = "文档编号", example = "DOC202606170001")
        @NotBlank(message = "docNo不能为空")
        String docNo,

        @Schema(description = "文档标题", example = "优秀案例：佛山夜场动销")
        @NotBlank(message = "docTitle不能为空")
        String docTitle,

        @Schema(description = "文档类型：1销售话术，2政策制度，3优秀案例，4会议纪要，5项目方案，6AI生成", example = "3")
        Integer docType,

        @Schema(description = "内容摘要", example = "佛山办事处动力火车优秀动销案例")
        String contentSummary,

        @Schema(description = "Markdown 内容", example = "# 案例背景")
        String contentMd,

        @Schema(description = "标签，逗号分隔", example = "优秀案例,动力火车")
        String tags,

        @Schema(description = "来源类型", example = "EXCELLENT_CASE")
        String sourceType,

        @Schema(description = "来源 ID", example = "1001")
        Long sourceId) {
}
