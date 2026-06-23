package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuBotConfigSaveRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageRequest;
import com.xianjin.spm.message.dto.FeishuCardMessageResponse;
import com.xianjin.spm.message.dto.FeishuConfigSaveRequest;
import com.xianjin.spm.message.dto.FeishuIntegrationConfigResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.dto.FeishuOperationResponse;
import com.xianjin.spm.message.service.FeishuMockService;
import com.xianjin.spm.message.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书应用配置、机器人和消息记录接口。
 *
 * <p>边界: 当前仅返回 mock 数据，不保存 appSecret，不访问飞书外网。</p>
 */
@Tag(name = "飞书集成", description = "飞书应用配置、连接测试、机器人配置和消息发送记录接口")
@Validated
@RestController
@RequestMapping("/api/v1/integration/feishu")
public class FeishuIntegrationController {
    private final FeishuMockService feishuMockService;
    private final MessageService messageService;

    public FeishuIntegrationController(FeishuMockService feishuMockService, MessageService messageService) {
        this.feishuMockService = feishuMockService;
        this.messageService = messageService;
    }

    /**
     * 查询飞书应用配置。
     *
     * @return 飞书应用配置
     */
    @Operation(summary = "查询飞书应用配置", description = "查询飞书应用 AppID、租户和回调地址配置；mock 阶段不返回 appSecret")
    @GetMapping("/config")
    public ApiResponse<FeishuIntegrationConfigResponse> config() {
        return ApiResponse.success(feishuMockService.config());
    }

    /**
     * 保存飞书应用配置。
     *
     * @param request 保存请求
     * @return 操作结果
     */
    @Operation(summary = "保存飞书应用配置", description = "保存飞书应用配置占位接口；真实密钥保存由后续配置中心/密钥管理实现")
    @PostMapping("/config/save")
    public ApiResponse<FeishuOperationResponse> saveConfig(@Valid @RequestBody FeishuConfigSaveRequest request) {
        return ApiResponse.success(feishuMockService.accepted("FEISHU_CONFIG_SAVE"));
    }

    /**
     * 测试飞书连接。
     *
     * @return 操作结果
     */
    @Operation(summary = "测试飞书连接", description = "测试飞书开放平台连接占位接口；当前返回 mock 成功")
    @PostMapping("/test-connection")
    public ApiResponse<FeishuOperationResponse> testConnection() {
        return ApiResponse.success(feishuMockService.accepted("FEISHU_TEST_CONNECTION"));
    }

    /**
     * 查询飞书消息发送记录。
     *
     * @return 消息记录列表
     */
    @Operation(summary = "查询飞书消息发送记录", description = "查询飞书消息发送记录占位列表，后续对接 message_record 表")
    @GetMapping("/message-record/list")
    public ApiResponse<List<FeishuMessageRecordResponse>> messageRecords() {
        return ApiResponse.success(messageService.feishuMessageRecords());
    }

    /**
     * 发送飞书消息卡片。
     *
     * @param request 卡片消息请求
     * @return 卡片消息发送结果
     */
    @Operation(summary = "发送飞书消息卡片", description = "生成飞书卡片消息并写入 message_record；mock 阶段不调用飞书外网")
    @PostMapping("/message-card/send")
    public ApiResponse<FeishuCardMessageResponse> sendMessageCard(
            @Valid @RequestBody FeishuCardMessageRequest request) {
        return ApiResponse.success(messageService.sendFeishuCard(request));
    }

    /**
     * 重发飞书消息。
     *
     * @param id 消息记录 ID
     * @return 操作结果
     */
    @Operation(summary = "重发飞书消息", description = "按消息记录 ID 重发飞书消息；当前仅返回 mock 操作结果")
    @PostMapping("/message-record/resend/{id}")
    public ApiResponse<FeishuOperationResponse> resendMessage(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("FEISHU_MESSAGE_RESEND_" + id));
    }

    /**
     * 查询飞书机器人配置。
     *
     * @return 飞书配置占位
     */
    @Operation(summary = "查询飞书机器人配置", description = "查询销售AI秘书机器人配置占位信息")
    @GetMapping("/bot/config")
    public ApiResponse<FeishuOperationResponse> botConfig() {
        return ApiResponse.success(feishuMockService.accepted("FEISHU_BOT_CONFIG_QUERY"));
    }

    /**
     * 保存飞书机器人配置。
     *
     * @param request 保存请求
     * @return 操作结果
     */
    @Operation(summary = "保存飞书机器人配置", description = "保存销售AI秘书机器人配置占位接口")
    @PostMapping("/bot/config/save")
    public ApiResponse<FeishuOperationResponse> saveBotConfig(@Valid @RequestBody FeishuBotConfigSaveRequest request) {
        return ApiResponse.success(feishuMockService.accepted("FEISHU_BOT_CONFIG_SAVE"));
    }
}
