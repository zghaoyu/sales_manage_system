package com.xianjin.spm.process.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
import com.xianjin.spm.process.dto.SfaCustomerResponse;
import com.xianjin.spm.process.dto.SfaCustomerSyncRequest;
import com.xianjin.spm.process.dto.SfaSalesResponse;
import com.xianjin.spm.process.dto.SfaVisitResponse;
import com.xianjin.spm.process.dto.SfaVisitSyncRequest;
import com.xianjin.spm.process.service.SfaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "SFA 集成", description = "SFA 客户、门店、拜访和销量最小 Adapter 接口")
@Validated
@RestController
@RequestMapping("/api/v1/sfa")
public class SfaController {
    private final SfaService sfaService;

    public SfaController(SfaService sfaService) {
        this.sfaService = sfaService;
    }

    @Operation(summary = "查询 SFA 客户", description = "查询本地引用的 SFA 客户数据，按当前用户数据权限过滤")
    @GetMapping("/customers")
    @DataPermissionRequired
    public ApiResponse<List<SfaCustomerResponse>> customers(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(sfaService.customers(permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询 SFA 门店", description = "门店/终端复用 crm_customer 本地引用表，按当前用户数据权限过滤")
    @GetMapping("/stores")
    @DataPermissionRequired
    public ApiResponse<List<SfaCustomerResponse>> stores(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(sfaService.stores(permission(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询 SFA 拜访记录", description = "查询本地引用的 SFA 拜访记录，按当前用户数据权限过滤")
    @GetMapping("/visits")
    @DataPermissionRequired
    public ApiResponse<List<SfaVisitResponse>> visits(
            @RequestParam(value = "customerId", required = false) Long customerId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(sfaService.visits(permission(currentUserId, dataScope, divisionId, officeId, customUserIds), customerId));
    }

    @Operation(summary = "查询 SFA 销量", description = "通过 SFA Adapter 查询销量；无真实凭证时返回明确 mock 标识")
    @GetMapping("/sales")
    @DataPermissionRequired
    public ApiResponse<List<SfaSalesResponse>> sales(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(sfaService.sales(permission(currentUserId, dataScope, divisionId, officeId, customUserIds), periodCode));
    }

    @Operation(summary = "同步 SFA 客户", description = "接收 SFA 客户/门店数据并按 customerCode 幂等写入本地引用表")
    @PostMapping("/customers/sync")
    public ApiResponse<Map<String, Long>> syncCustomer(@Valid @RequestBody SfaCustomerSyncRequest request) {
        return ApiResponse.success(Map.of("id", sfaService.syncCustomer(request)));
    }

    @Operation(summary = "同步 SFA 拜访", description = "接收 SFA 拜访数据并按 visitNo 幂等写入本地引用表")
    @PostMapping("/visits/sync")
    public ApiResponse<Map<String, Long>> syncVisit(@Valid @RequestBody SfaVisitSyncRequest request) {
        return ApiResponse.success(Map.of("id", sfaService.syncVisit(request)));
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

    private DataPermission permission(Long currentUserId, String dataScope, String divisionId,
                                      String officeId, String customUserIds) {
        return DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds);
    }
}
