package com.xianjin.spm.ai.controller;

import com.xianjin.spm.ai.service.PptGenerationService;
import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI PPT生成", description = "PPT生成任务、预览和下载接口")
@Validated
@RestController
@RequestMapping("/api/v1/ppt-generation")
public class PptGenerationController {
    private final PptGenerationService pptGenerationService;

    public PptGenerationController(PptGenerationService pptGenerationService) {
        this.pptGenerationService = pptGenerationService;
    }

    @Operation(summary = "创建PPT生成任务", description = "创建PPT任务；无真实生成器时返回显式Mock文件地址")
    @PostMapping("/create")
    @DataPermissionRequired
    public ApiResponse<Map<String, Object>> create(
            @Valid @RequestBody PptCreateRequest request,
            @RequestHeader(value = "X-Trace-Id", required = false) String traceId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(pptGenerationService.create(
                traceId,
                request.reportType(),
                request.periodCode(),
                request.scopeType(),
                request.scopeId(),
                request.title(),
                request.templateCode(),
                permission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询PPT生成任务列表", description = "按报告类型查询PPT生成记录")
    @GetMapping("/list")
    public ApiResponse<List<Map<String, Object>>> list(
            @RequestParam(value = "reportType", required = false) String reportType) {
        return ApiResponse.success(pptGenerationService.list(reportType));
    }

    @Operation(summary = "查询PPT生成任务详情", description = "查询PPT任务状态和文件地址")
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(pptGenerationService.detail(id));
    }

    @Operation(summary = "预览PPT", description = "返回PPT预览地址；Mock地址显式标识")
    @GetMapping("/preview/{id}")
    public ApiResponse<Map<String, Object>> preview(@PathVariable("id") Long id) {
        return ApiResponse.success(pptGenerationService.preview(id));
    }

    @Operation(summary = "下载PPT", description = "返回PPT下载地址；Mock地址显式标识")
    @GetMapping("/download/{id}")
    public ApiResponse<Map<String, Object>> download(@PathVariable("id") Long id) {
        return ApiResponse.success(pptGenerationService.download(id));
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

    public record PptCreateRequest(
            @NotBlank String reportType,
            @NotBlank String periodCode,
            Integer scopeType,
            Long scopeId,
            @NotBlank String title,
            String templateCode) {
    }
}
