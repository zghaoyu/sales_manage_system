package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "站内消息", description = "消息列表和未读数接口")
@RestController
@RequestMapping("/api/v1/message")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(summary = "消息列表", description = "按当前用户查询站内消息列表")
    @GetMapping("/list")
    public ApiResponse<List<FeishuMessageRecordResponse>> messages(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(messageService.messages(parseUserId(userId)));
    }

    @Operation(summary = "未读消息数", description = "按当前用户查询未读消息数")
    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(Map.of("unreadCount", messageService.unreadCount(parseUserId(userId))));
    }

    private Long parseUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(userId.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
