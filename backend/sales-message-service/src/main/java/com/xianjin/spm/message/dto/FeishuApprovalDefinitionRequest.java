package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 飞书审批定义保存请求。
 *
 * @param definitionCode 本系统审批定义编码
 * @param definitionName 审批定义名称
 * @param bizType 业务类型
 * @param formSchema 审批表单 JSON 字符串
 * @param remark 备注
 */
@Schema(description = "飞书审批定义保存请求")
public record FeishuApprovalDefinitionRequest(
        @Schema(description = "本系统审批定义编码", example = "TARGET_ADJUST")
        @NotBlank(message = "definitionCode不能为空")
        String definitionCode,

        @Schema(description = "审批定义名称", example = "目标调整审批")
        @NotBlank(message = "definitionName不能为空")
        String definitionName,

        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        @NotBlank(message = "bizType不能为空")
        String bizType,

        @Schema(description = "审批表单 JSON 字符串", example = "{\"fields\":[{\"name\":\"reason\"}]}")
        String formSchema,

        @Schema(description = "备注", example = "销售主任发起，经理和总监审批")
        String remark) {
}
