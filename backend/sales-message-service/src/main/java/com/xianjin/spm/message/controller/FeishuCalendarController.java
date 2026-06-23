package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuCallbackRequest;
import com.xianjin.spm.message.dto.FeishuCalendarConfigRequest;
import com.xianjin.spm.message.dto.FeishuCalendarConfigResponse;
import com.xianjin.spm.message.dto.FeishuCalendarEventRequest;
import com.xianjin.spm.message.dto.FeishuCalendarEventResponse;
import com.xianjin.spm.message.dto.FeishuOperationResponse;
import com.xianjin.spm.message.service.FeishuMockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书日历集成接口。
 *
 * <p>边界: 只定义日历配置、日程创建和回调入口。会议时间冲突、参会人同步和飞书
 * 会议链接创建在后续真实集成阶段实现。</p>
 */
@Tag(name = "日历", description = "飞书日历配置、会议日程和日历事件回调接口")
@Validated
@RestController
@RequestMapping("/api/v1/feishu")
public class FeishuCalendarController {
    private final FeishuMockService feishuMockService;

    public FeishuCalendarController(FeishuMockService feishuMockService) {
        this.feishuMockService = feishuMockService;
    }

    /**
     * 查询日历配置列表。
     *
     * @return 日历配置列表
     */
    @Operation(summary = "日历配置列表", description = "查询飞书日历配置列表，覆盖周复盘、月经营会议和重点项目会议")
    @GetMapping("/calendar-config/list")
    public ApiResponse<List<FeishuCalendarConfigResponse>> calendarConfigs() {
        return ApiResponse.success(feishuMockService.calendarConfigs());
    }

    /**
     * 创建日历配置。
     *
     * @param request 日历配置请求
     * @return 操作结果
     */
    @Operation(summary = "创建日历配置", description = "创建飞书日历配置占位接口")
    @PostMapping("/calendar-config/create")
    public ApiResponse<FeishuOperationResponse> createCalendarConfig(
            @Valid @RequestBody FeishuCalendarConfigRequest request) {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_CONFIG_CREATE"));
    }

    /**
     * 修改日历配置。
     *
     * @param request 日历配置请求
     * @return 操作结果
     */
    @Operation(summary = "修改日历配置", description = "修改飞书日历配置占位接口")
    @PutMapping("/calendar-config/update")
    public ApiResponse<FeishuOperationResponse> updateCalendarConfig(
            @Valid @RequestBody FeishuCalendarConfigRequest request) {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_CONFIG_UPDATE"));
    }

    /**
     * 同步飞书日历。
     *
     * @return 操作结果
     */
    @Operation(summary = "同步飞书日历", description = "从飞书同步日历配置；当前返回 mock 成功")
    @PostMapping("/calendar-config/sync")
    public ApiResponse<FeishuOperationResponse> syncCalendarConfig() {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_CONFIG_SYNC"));
    }

    /**
     * 创建日程。
     *
     * @param request 日程请求
     * @return 日程响应
     */
    @Operation(summary = "创建日程", description = "创建普通飞书日程占位接口")
    @PostMapping("/calendar-event/create")
    public ApiResponse<FeishuCalendarEventResponse> createCalendarEvent(
            @Valid @RequestBody FeishuCalendarEventRequest request) {
        return ApiResponse.success(feishuMockService.createCalendarEvent(request));
    }

    /**
     * 修改日程。
     *
     * @param request 日程请求
     * @return 操作结果
     */
    @Operation(summary = "修改日程", description = "修改飞书日程占位接口")
    @PutMapping("/calendar-event/update")
    public ApiResponse<FeishuOperationResponse> updateCalendarEvent(
            @Valid @RequestBody FeishuCalendarEventRequest request) {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_EVENT_UPDATE"));
    }

    /**
     * 取消日程。
     *
     * @param id 日程 ID
     * @return 操作结果
     */
    @Operation(summary = "取消日程", description = "取消飞书日程占位接口")
    @PostMapping("/calendar-event/cancel/{id}")
    public ApiResponse<FeishuOperationResponse> cancelCalendarEvent(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_EVENT_CANCEL_" + id));
    }

    /**
     * 查询日程列表。
     *
     * @return 日程列表
     */
    @Operation(summary = "日程列表", description = "查询飞书日程占位列表")
    @GetMapping("/calendar-event/list")
    public ApiResponse<List<FeishuCalendarEventResponse>> calendarEvents() {
        return ApiResponse.success(feishuMockService.calendarEvents());
    }

    /**
     * 查询日程详情。
     *
     * @param id 日程 ID
     * @return 日程详情
     */
    @Operation(summary = "日程详情", description = "按日程 ID 查询飞书日程详情")
    @GetMapping("/calendar-event/{id}")
    public ApiResponse<FeishuCalendarEventResponse> calendarEvent(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.calendarEvents().get(0));
    }

    /**
     * 创建周复盘会议。
     *
     * @param request 日程请求
     * @return 日程响应
     */
    @Operation(summary = "创建周复盘会议", description = "创建周复盘会议日程，占位实现自动提醒")
    @PostMapping("/calendar-event/create-week-review")
    public ApiResponse<FeishuCalendarEventResponse> createWeekReview(
            @Valid @RequestBody FeishuCalendarEventRequest request) {
        return ApiResponse.success(feishuMockService.createCalendarEvent(request));
    }

    /**
     * 创建月度经营会议。
     *
     * @param request 日程请求
     * @return 日程响应
     */
    @Operation(summary = "创建月度经营会议", description = "创建月度经营会议日程，占位实现会前提醒")
    @PostMapping("/calendar-event/create-month-meeting")
    public ApiResponse<FeishuCalendarEventResponse> createMonthMeeting(
            @Valid @RequestBody FeishuCalendarEventRequest request) {
        return ApiResponse.success(feishuMockService.createCalendarEvent(request));
    }

    /**
     * 创建重点项目会议。
     *
     * @param request 日程请求
     * @return 日程响应
     */
    @Operation(summary = "创建重点项目会议", description = "创建重点项目会议日程，占位实现会前提醒")
    @PostMapping("/calendar-event/create-project-meeting")
    public ApiResponse<FeishuCalendarEventResponse> createProjectMeeting(
            @Valid @RequestBody FeishuCalendarEventRequest request) {
        return ApiResponse.success(feishuMockService.createCalendarEvent(request));
    }

    /**
     * 处理日历事件回调。
     *
     * @param request 回调请求
     * @return 操作结果
     */
    @Operation(summary = "日历事件回调", description = "接收飞书日历事件回调；当前仅做 mock 确认")
    @PostMapping("/calendar/callback")
    public ApiResponse<FeishuOperationResponse> calendarCallback(@RequestBody FeishuCallbackRequest request) {
        return ApiResponse.success(feishuMockService.accepted("CALENDAR_CALLBACK"));
    }
}
