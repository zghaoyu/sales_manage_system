package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.service.AiAuditService;
import com.xianjin.spm.ai.service.AiToolService;
import com.xianjin.spm.ai.service.ChairmanAiService;
import com.xianjin.spm.ai.service.Nl2SqlService;
import com.xianjin.spm.ai.service.RagService;
import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI治理能力", description = "AI Tool、RAG、NL2SQL、审计和董事长端可控接口")
@Validated
@RestController
@RequestMapping("/api/v1/ai")
public class AiGovernanceController {
    private final AiToolService aiToolService;
    private final RagService ragService;
    private final Nl2SqlService nl2SqlService;
    private final AiAuditService aiAuditService;
    private final ChairmanAiService chairmanAiService;

    public AiGovernanceController(AiToolService aiToolService, RagService ragService,
                                  Nl2SqlService nl2SqlService, AiAuditService aiAuditService,
                                  ChairmanAiService chairmanAiService) {
        this.aiToolService = aiToolService;
        this.ragService = ragService;
        this.nl2SqlService = nl2SqlService;
        this.aiAuditService = aiAuditService;
        this.chairmanAiService = chairmanAiService;
    }

    @Operation(summary = "AI Tool列表", description = "查询受控 Tool Registry，返回权限码和数据来源")
    @GetMapping("/tools")
    public ApiResponse<List<Map<String, Object>>> tools() {
        return ApiResponse.success(aiToolService.listTools());
    }

    @Operation(summary = "调用AI Tool", description = "按网关透传权限和数据权限调用受控业务Tool")
    @PostMapping("/tools/invoke")
    @DataPermissionRequired
    public ApiResponse<Map<String, Object>> invokeTool(
            @Valid @RequestBody ToolInvokeRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "X-Api-Permissions", required = false) String apiPermissions,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(aiToolService.invoke(
                traceId,
                request.toolCode(),
                request.parameters() == null ? Map.of() : request.parameters(),
                permission(userId, dataScope, divisionId, officeId, customUserIds),
                permissions(apiPermissions)));
    }

    @Operation(summary = "RAG检索", description = "无向量库时返回带引用来源的隔离Mock检索结果")
    @PostMapping("/rag/search")
    @DataPermissionRequired
    public ApiResponse<Map<String, Object>> ragSearch(
            @Valid @RequestBody RagSearchRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(ragService.search(
                traceId,
                request.query(),
                permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "NL2SQL问数", description = "生成只读白名单SQL，绑定数据权限并记录审计")
    @PostMapping("/nl2sql/query")
    @DataPermissionRequired
    public ApiResponse<Map<String, Object>> nl2sql(
            @Valid @RequestBody Nl2SqlRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(nl2SqlService.query(
                traceId,
                request.question(),
                permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "AI调用审计列表", description = "查询AI输入、输出、模型、Token和成本审计摘要")
    @GetMapping("/audit/list")
    public ApiResponse<List<Map<String, Object>>> auditList(
            @RequestParam(value = "sceneType", required = false) String sceneType,
            @RequestParam(value = "userId", required = false) Long userId) {
        return ApiResponse.success(aiAuditService.list(sceneType, userId));
    }

    @Operation(summary = "董事长AI概览", description = "董事长端只返回真实或显式Mock标识数据")
    @GetMapping("/chairman/overview")
    @DataPermissionRequired
    public ApiResponse<Map<String, Object>> chairmanOverview(
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(chairmanAiService.overview(
                traceId,
                permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    private DataPermission permission(String userId, String dataScope, String divisionId,
                                      String officeId, String customUserIds) {
        return DataPermission.fromHeaders(parseUserId(userId), dataScope, divisionId, officeId, customUserIds);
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

    private Set<String> permissions(String apiPermissions) {
        if (apiPermissions == null || apiPermissions.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(apiPermissions.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toSet());
    }

    public record ToolInvokeRequest(
            @NotBlank String toolCode,
            Map<String, Object> parameters) {
    }

    public record RagSearchRequest(@NotBlank String query) {
    }

    public record Nl2SqlRequest(@NotBlank String question) {
    }
}
