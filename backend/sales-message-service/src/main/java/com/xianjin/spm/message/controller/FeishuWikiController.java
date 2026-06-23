package com.xianjin.spm.message.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.message.dto.FeishuOperationResponse;
import com.xianjin.spm.message.dto.FeishuWikiDocumentRequest;
import com.xianjin.spm.message.dto.FeishuWikiDocumentResponse;
import com.xianjin.spm.message.dto.FeishuWikiGenerateRequest;
import com.xianjin.spm.message.dto.FeishuWikiNodeRequest;
import com.xianjin.spm.message.dto.FeishuWikiNodeResponse;
import com.xianjin.spm.message.dto.FeishuWikiSpaceRequest;
import com.xianjin.spm.message.dto.FeishuWikiSpaceResponse;
import com.xianjin.spm.message.dto.FeishuWikiSyncLogResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 飞书知识库集成接口。
 *
 * <p>边界: 当前只提供知识空间、节点、文档和同步日志的 API 契约。向量化由 AI 服务负责，
 * 本服务只保留触发入口和同步状态边界。</p>
 */
@Tag(name = "知识库", description = "飞书知识空间、知识库节点、知识文档和同步日志接口")
@Validated
@RestController
@RequestMapping("/api/v1/feishu")
public class FeishuWikiController {
    private final FeishuMockService feishuMockService;

    public FeishuWikiController(FeishuMockService feishuMockService) {
        this.feishuMockService = feishuMockService;
    }

    /**
     * 查询知识空间列表。
     *
     * @return 知识空间列表
     */
    @Operation(summary = "知识空间列表", description = "查询飞书知识空间列表，覆盖销售话术库、优秀案例库、政策制度库等")
    @GetMapping("/wiki-space/list")
    public ApiResponse<List<FeishuWikiSpaceResponse>> wikiSpaces() {
        return ApiResponse.success(feishuMockService.wikiSpaces());
    }

    /**
     * 创建知识空间。
     *
     * @param request 知识空间请求
     * @return 操作结果
     */
    @Operation(summary = "创建知识空间", description = "创建飞书知识空间占位接口")
    @PostMapping("/wiki-space/create")
    public ApiResponse<FeishuOperationResponse> createWikiSpace(@Valid @RequestBody FeishuWikiSpaceRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_SPACE_CREATE"));
    }

    /**
     * 修改知识空间。
     *
     * @param request 知识空间请求
     * @return 操作结果
     */
    @Operation(summary = "修改知识空间", description = "修改飞书知识空间占位接口")
    @PutMapping("/wiki-space/update")
    public ApiResponse<FeishuOperationResponse> updateWikiSpace(@Valid @RequestBody FeishuWikiSpaceRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_SPACE_UPDATE"));
    }

    /**
     * 同步飞书知识空间。
     *
     * @return 操作结果
     */
    @Operation(summary = "同步飞书知识空间", description = "从飞书同步知识空间；当前返回 mock 成功")
    @PostMapping("/wiki-space/sync")
    public ApiResponse<FeishuOperationResponse> syncWikiSpace() {
        return ApiResponse.success(feishuMockService.accepted("WIKI_SPACE_SYNC"));
    }

    /**
     * 查询知识库节点树。
     *
     * @return 节点树
     */
    @Operation(summary = "知识库节点树", description = "查询飞书知识库节点树")
    @GetMapping("/wiki-node/tree")
    public ApiResponse<List<FeishuWikiNodeResponse>> wikiNodeTree() {
        return ApiResponse.success(feishuMockService.wikiNodeTree());
    }

    /**
     * 创建知识库节点。
     *
     * @param request 节点请求
     * @return 操作结果
     */
    @Operation(summary = "创建知识库节点", description = "创建飞书知识库节点占位接口")
    @PostMapping("/wiki-node/create")
    public ApiResponse<FeishuOperationResponse> createWikiNode(@Valid @RequestBody FeishuWikiNodeRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_NODE_CREATE"));
    }

    /**
     * 修改知识库节点。
     *
     * @param request 节点请求
     * @return 操作结果
     */
    @Operation(summary = "修改知识库节点", description = "修改飞书知识库节点占位接口")
    @PutMapping("/wiki-node/update")
    public ApiResponse<FeishuOperationResponse> updateWikiNode(@Valid @RequestBody FeishuWikiNodeRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_NODE_UPDATE"));
    }

    /**
     * 同步知识库节点。
     *
     * @return 操作结果
     */
    @Operation(summary = "同步知识库节点", description = "从飞书同步知识库节点；当前返回 mock 成功")
    @PostMapping("/wiki-node/sync")
    public ApiResponse<FeishuOperationResponse> syncWikiNode() {
        return ApiResponse.success(feishuMockService.accepted("WIKI_NODE_SYNC"));
    }

    /**
     * 查询知识文档列表。
     *
     * @return 文档列表
     */
    @Operation(summary = "知识文档列表", description = "查询飞书知识文档列表")
    @GetMapping("/wiki-document/list")
    public ApiResponse<List<FeishuWikiDocumentResponse>> wikiDocuments() {
        return ApiResponse.success(feishuMockService.wikiDocuments());
    }

    /**
     * 创建知识文档。
     *
     * @param request 文档请求
     * @return 文档响应
     */
    @Operation(summary = "创建知识文档", description = "创建飞书知识文档占位接口")
    @PostMapping("/wiki-document/create")
    public ApiResponse<FeishuWikiDocumentResponse> createWikiDocument(
            @Valid @RequestBody FeishuWikiDocumentRequest request) {
        return ApiResponse.success(feishuMockService.createWikiDocument(request));
    }

    /**
     * 修改知识文档。
     *
     * @param request 文档请求
     * @return 操作结果
     */
    @Operation(summary = "修改知识文档", description = "修改飞书知识文档占位接口")
    @PutMapping("/wiki-document/update")
    public ApiResponse<FeishuOperationResponse> updateWikiDocument(
            @Valid @RequestBody FeishuWikiDocumentRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_DOCUMENT_UPDATE"));
    }

    /**
     * 发布知识文档到飞书。
     *
     * @param id 文档 ID
     * @return 操作结果
     */
    @Operation(summary = "发布知识文档到飞书", description = "将本系统知识文档发布到飞书知识库；当前返回 mock 成功")
    @PostMapping("/wiki-document/publish/{id}")
    public ApiResponse<FeishuOperationResponse> publishWikiDocument(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_DOCUMENT_PUBLISH_" + id));
    }

    /**
     * 从飞书同步知识文档。
     *
     * @param id 文档 ID
     * @return 操作结果
     */
    @Operation(summary = "从飞书同步知识文档", description = "从飞书同步指定知识文档；当前返回 mock 成功")
    @PostMapping("/wiki-document/sync/{id}")
    public ApiResponse<FeishuOperationResponse> syncWikiDocument(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_DOCUMENT_SYNC_" + id));
    }

    /**
     * 从业务来源生成知识文档。
     *
     * @param request 生成请求
     * @return 操作结果
     */
    @Operation(summary = "从业务来源生成知识文档", description = "从优秀案例、会议纪要、AI生成内容等业务来源生成知识文档")
    @PostMapping("/wiki-document/generate-from-source")
    public ApiResponse<FeishuOperationResponse> generateFromSource(
            @Valid @RequestBody FeishuWikiGenerateRequest request) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_DOCUMENT_GENERATE"));
    }

    /**
     * 知识文档向量化。
     *
     * @param id 文档 ID
     * @return 操作结果
     */
    @Operation(summary = "知识文档向量化", description = "触发知识文档向量化；当前只保留 AI 服务集成入口")
    @PostMapping("/wiki-document/vectorize/{id}")
    public ApiResponse<FeishuOperationResponse> vectorizeWikiDocument(@PathVariable("id") Long id) {
        return ApiResponse.success(feishuMockService.accepted("WIKI_DOCUMENT_VECTORIZE_" + id));
    }

    /**
     * 知识库搜索。
     *
     * @param keyword 关键字
     * @return 文档列表
     */
    @Operation(summary = "知识库搜索", description = "按关键字搜索飞书知识文档；当前返回 mock 文档列表")
    @GetMapping("/wiki-document/search")
    public ApiResponse<List<FeishuWikiDocumentResponse>> searchWikiDocument(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return ApiResponse.success(feishuMockService.wikiDocuments());
    }

    /**
     * 查询知识库同步日志。
     *
     * @return 同步日志列表
     */
    @Operation(summary = "知识库同步日志", description = "查询飞书知识库同步日志占位列表")
    @GetMapping("/wiki-sync-log/list")
    public ApiResponse<List<FeishuWikiSyncLogResponse>> wikiSyncLogs() {
        return ApiResponse.success(feishuMockService.wikiSyncLogs());
    }
}
