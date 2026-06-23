package com.xianjin.spm.dashboard.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.MyRankResponse;
import com.xianjin.spm.dashboard.dto.RankingRefreshResponse;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import com.xianjin.spm.dashboard.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "排行榜", description = "基于积分快照生成、查询排行榜")
@Validated
@RestController
@RequestMapping("/api/v1/ranking")
public class RankingController {
    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Operation(summary = "刷新排行榜快照", description = "基于 point_summary/point_detail 刷新 ranking_snapshot")
    @PostMapping("/snapshot/refresh")
    public ApiResponse<RankingRefreshResponse> refresh(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestParam(value = "rankingType", required = false) String rankingType,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ApiResponse.success(rankingService.refresh(periodCode, rankingType, parseLong(userId)));
    }

    @Operation(summary = "查询排行榜", description = "按 SELF/OFFICE/DIVISION/ALL 数据权限收敛排行榜")
    @GetMapping({"/snapshot/list", "/list"})
    public ApiResponse<PageResult<RankingResponse>> list(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestParam(value = "rankingType", required = false) String rankingType,
            @RequestParam(value = "scopeType", required = false) Integer scopeType,
            @RequestParam(value = "pageNo", required = false) Integer pageNo,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(rankingService.list(
                periodCode,
                rankingType,
                scopeType,
                pageNo,
                pageSize,
                dataPermission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询我的排名", description = "查询当前登录人在指定周期的个人积分排名")
    @GetMapping("/my-rank")
    public ApiResponse<MyRankResponse> myRank(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestParam(value = "rankingType", required = false) String rankingType,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        return ApiResponse.success(rankingService.myRank(
                periodCode,
                rankingType,
                dataPermission(userId, dataScope, divisionId, officeId, customUserIds)));
    }

    private DataPermission dataPermission(
            String userId,
            String dataScope,
            String divisionId,
            String officeId,
            String customUserIds) {
        return DataPermission.fromHeaders(parseLong(userId), dataScope, divisionId, officeId, customUserIds);
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
