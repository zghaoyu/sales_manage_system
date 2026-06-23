package com.xianjin.spm.message.service;

import com.xianjin.spm.message.config.FeishuProperties;
import com.xianjin.spm.message.dto.FeishuApprovalDefinitionResponse;
import com.xianjin.spm.message.dto.FeishuApprovalInstanceCreateRequest;
import com.xianjin.spm.message.dto.FeishuApprovalInstanceResponse;
import com.xianjin.spm.message.dto.FeishuApprovalTaskResponse;
import com.xianjin.spm.message.dto.FeishuCalendarConfigResponse;
import com.xianjin.spm.message.dto.FeishuCalendarEventRequest;
import com.xianjin.spm.message.dto.FeishuCalendarEventResponse;
import com.xianjin.spm.message.dto.FeishuCallbackRequest;
import com.xianjin.spm.message.dto.FeishuIntegrationConfigResponse;
import com.xianjin.spm.message.dto.FeishuMessageRecordResponse;
import com.xianjin.spm.message.dto.FeishuOperationResponse;
import com.xianjin.spm.message.dto.FeishuWikiDocumentRequest;
import com.xianjin.spm.message.dto.FeishuWikiDocumentResponse;
import com.xianjin.spm.message.dto.FeishuWikiNodeResponse;
import com.xianjin.spm.message.dto.FeishuWikiSpaceResponse;
import com.xianjin.spm.message.dto.FeishuWikiSyncLogResponse;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 飞书集成 mock 服务。
 *
 * <p>边界: 当前阶段不调用飞书外网、不落库，只提供可联调的稳定响应。后续接入真实飞书
 * OpenAPI 时，应优先替换本类内部实现，保持 Controller 和 DTO 契约不变。</p>
 */
@Service
public class FeishuMockService {
    private final FeishuProperties properties;

    public FeishuMockService(FeishuProperties properties) {
        this.properties = properties;
    }

    /**
     * 查询飞书应用配置占位信息。
     *
     * @return 飞书配置响应
     */
    public FeishuIntegrationConfigResponse config() {
        return new FeishuIntegrationConfigResponse(
                properties.appId(),
                properties.tenantKey(),
                properties.callbackBaseUrl(),
                properties.mockEnabled(),
                properties.mockEnabled() ? "MOCK" : "ENABLED");
    }

    /**
     * 生成通用操作响应。
     *
     * @param operation 操作编码
     * @return 操作结果
     */
    public FeishuOperationResponse accepted(String operation) {
        return new FeishuOperationResponse(
                operation,
                true,
                properties.mockEnabled(),
                "mock-" + operation.toLowerCase().replace('_', '-'),
                "mock operation accepted");
    }

    /**
     * 接收飞书审批回调占位处理。
     *
     * @param request 飞书回调请求
     * @return 回调处理结果
     */
    public FeishuOperationResponse approvalCallback(FeishuCallbackRequest request) {
        String eventId = request == null || request.eventId() == null || request.eventId().isBlank()
                ? "mock-approval-callback"
                : request.eventId().trim();
        return new FeishuOperationResponse(
                "APPROVAL_CALLBACK",
                true,
                properties.mockEnabled(),
                eventId,
                "approval callback accepted");
    }

    /**
     * 查询飞书消息发送记录占位列表。
     *
     * @return 消息发送记录
     */
    public List<FeishuMessageRecordResponse> messageRecords() {
        return List.of(new FeishuMessageRecordResponse(
                1L,
                6L,
                "今日待办提醒",
                "待审核计划：5，待评价日报：12，待处理风险：2",
                1,
                "2026-06-17 18:00:00"));
    }

    /**
     * 查询飞书审批定义占位列表。
     *
     * @return 审批定义列表
     */
    public List<FeishuApprovalDefinitionResponse> approvalDefinitions() {
        return List.of(
                new FeishuApprovalDefinitionResponse(1L, "TARGET_ADJUST", "目标调整审批", "TARGET_ADJUST", "mock_target_adjust", 1),
                new FeishuApprovalDefinitionResponse(2L, "PLAN_CHANGE", "计划变更审批", "PLAN_CHANGE", "mock_plan_change", 1),
                new FeishuApprovalDefinitionResponse(3L, "SCORE_APPEAL", "评分申诉审批", "SCORE_APPEAL", "mock_score_appeal", 1));
    }

    /**
     * 创建飞书审批实例占位响应。
     *
     * @param request 发起审批请求
     * @return 审批实例响应
     */
    public FeishuApprovalInstanceResponse createApprovalInstance(FeishuApprovalInstanceCreateRequest request) {
        return new FeishuApprovalInstanceResponse(
                1L,
                "FAI202606170001",
                request.bizType(),
                request.approvalTitle(),
                "mock_instance_code",
                1,
                "2026-06-17 10:00:00");
    }

    /**
     * 查询飞书审批实例占位列表。
     *
     * @return 审批实例列表
     */
    public List<FeishuApprovalInstanceResponse> approvalInstances() {
        return List.of(new FeishuApprovalInstanceResponse(
                1L,
                "FAI202606170001",
                "TARGET_ADJUST",
                "6月动力火车目标调整",
                "mock_instance_code",
                1,
                "2026-06-17 10:00:00"));
    }

    /**
     * 查询飞书审批任务占位列表。
     *
     * @return 审批任务列表
     */
    public List<FeishuApprovalTaskResponse> approvalTasks() {
        return List.of(new FeishuApprovalTaskResponse(1L, 1L, "FAT202606170001", 5L, "mock_task_id", 0));
    }

    /**
     * 查询飞书日历配置占位列表。
     *
     * @return 日历配置列表
     */
    public List<FeishuCalendarConfigResponse> calendarConfigs() {
        return List.of(
                new FeishuCalendarConfigResponse(1L, "WEEK_REVIEW", "周复盘会议日历", "mock_week_calendar", 4, 1),
                new FeishuCalendarConfigResponse(2L, "MONTH_MEETING", "月度经营会议日历", "mock_month_calendar", 4, 1));
    }

    /**
     * 创建飞书日程占位响应。
     *
     * @param request 日程请求
     * @return 日程响应
     */
    public FeishuCalendarEventResponse createCalendarEvent(FeishuCalendarEventRequest request) {
        return new FeishuCalendarEventResponse(
                1L,
                "FCE202606170001",
                request.eventType(),
                request.eventTitle(),
                "mock_event_id",
                request.startTime(),
                request.endTime(),
                1);
    }

    /**
     * 查询飞书日程占位列表。
     *
     * @return 日程列表
     */
    public List<FeishuCalendarEventResponse> calendarEvents() {
        return List.of(new FeishuCalendarEventResponse(
                1L,
                "FCE202606170001",
                "MONTH_MEETING",
                "6月夜经济事业部经营会议",
                "mock_event_id",
                "2026-06-30 10:00:00",
                "2026-06-30 11:30:00",
                1));
    }

    /**
     * 查询飞书知识空间占位列表。
     *
     * @return 知识空间列表
     */
    public List<FeishuWikiSpaceResponse> wikiSpaces() {
        return List.of(
                new FeishuWikiSpaceResponse(1L, "SALES_KNOWLEDGE", "销售知识库", "mock_space_sales", 1, 1),
                new FeishuWikiSpaceResponse(2L, "EXCELLENT_CASE", "优秀案例库", "mock_space_case", 2, 1));
    }

    /**
     * 查询飞书知识库节点树占位数据。
     *
     * @return 节点树
     */
    public List<FeishuWikiNodeResponse> wikiNodeTree() {
        return List.of(new FeishuWikiNodeResponse(
                1L,
                1L,
                0L,
                "SALES_SCRIPT",
                "销售话术",
                1,
                "mock_node_token",
                List.of(new FeishuWikiNodeResponse(
                        2L, 1L, 1L, "DYHC_SCRIPT", "动力火车话术", 2, "mock_child_node_token", List.of()))));
    }

    /**
     * 创建飞书知识文档占位响应。
     *
     * @param request 文档请求
     * @return 文档响应
     */
    public FeishuWikiDocumentResponse createWikiDocument(FeishuWikiDocumentRequest request) {
        return new FeishuWikiDocumentResponse(
                1L,
                request.nodeId(),
                request.docNo(),
                request.docTitle(),
                request.docType(),
                "mock_doc_token",
                "https://xianjin.feishu.cn/wiki/mock",
                0,
                1);
    }

    /**
     * 查询飞书知识文档占位列表。
     *
     * @return 文档列表
     */
    public List<FeishuWikiDocumentResponse> wikiDocuments() {
        return List.of(new FeishuWikiDocumentResponse(
                1L,
                2L,
                "DOC202606170001",
                "优秀案例：佛山夜场动销",
                3,
                "mock_doc_token",
                "https://xianjin.feishu.cn/wiki/mock",
                0,
                1));
    }

    /**
     * 查询飞书知识库同步日志占位列表。
     *
     * @return 同步日志列表
     */
    public List<FeishuWikiSyncLogResponse> wikiSyncLogs() {
        return List.of(new FeishuWikiSyncLogResponse(
                1L,
                "FWS202606170001",
                "PUSH_DOC",
                1L,
                1,
                "2026-06-17 10:00:00",
                "2026-06-17 10:00:02"));
    }
}
