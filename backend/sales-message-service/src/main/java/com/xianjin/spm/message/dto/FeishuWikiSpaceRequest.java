package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书知识空间保存请求。
 *
 * @param spaceCode 空间编码
 * @param spaceName 空间名称
 * @param spaceType 空间类型
 * @param ownerUserId 负责人用户 ID
 * @param remark 备注
 */
@Schema(description = "飞书知识空间保存请求")
public record FeishuWikiSpaceRequest(
        @Schema(description = "知识空间编码", example = "SALES_KNOWLEDGE")
        @NotBlank(message = "spaceCode不能为空")
        String spaceCode,

        @Schema(description = "知识空间名称", example = "销售知识库")
        @NotBlank(message = "spaceName不能为空")
        String spaceName,

        @Schema(description = "空间类型：1销售知识库，2优秀案例库，3政策制度库，4会议纪要库，5AI知识库", example = "1")
        Integer spaceType,

        @Schema(description = "空间负责人用户 ID", example = "5")
        Long ownerUserId,

        @Schema(description = "备注", example = "沉淀销售话术、案例和会议纪要")
        String remark) {
}
