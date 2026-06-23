package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 发起飞书审批请求。
 *
 * @param definitionCode 审批定义编码
 * @param bizType 业务类型
 * @param bizId 业务 ID
 * @param applicantUserId 申请人用户 ID
 * @param approvalTitle 审批标题
 * @param approvalContent 审批内容摘要
 * @param formData 审批表单数据 JSON 字符串
 */
@Schema(description = "发起飞书审批请求")
public record FeishuApprovalInstanceCreateRequest(
        @Schema(description = "审批定义编码", example = "TARGET_ADJUST")
        @NotBlank(message = "definitionCode不能为空")
        String definitionCode,

        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        @NotBlank(message = "bizType不能为空")
        String bizType,

        @Schema(description = "业务 ID", example = "1001")
        @NotNull(message = "bizId不能为空")
        Long bizId,

        @Schema(description = "申请人用户 ID", example = "6")
        @NotNull(message = "applicantUserId不能为空")
        Long applicantUserId,

        @Schema(description = "审批标题", example = "6月动力火车目标调整")
        @NotBlank(message = "approvalTitle不能为空")
        String approvalTitle,

        @Schema(description = "审批内容摘要", example = "申请将目标从100箱调整为120箱")
        String approvalContent,

        @Schema(description = "审批表单数据 JSON 字符串", example = "{\"targetValue\":120}")
        String formData) {
}
