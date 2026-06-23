package com.xianjin.spm.dashboard.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import com.xianjin.spm.dashboard.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "办事处经理排行榜", description = "办事处经理团队积分排行榜接口")
@Validated
@RestController
@RequestMapping("/api/v1/office-manager")
public class OfficeManagerRankingController {
    private final RankingService rankingService;

    public OfficeManagerRankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Operation(summary = "办事处团队排行榜", description = "基于 ranking_snapshot 查询当前办事处销售主任积分排名")
    @GetMapping("/team-ranking")
    public ApiResponse<PageResult<RankingResponse>> teamRanking(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestParam(value = "rankingType", required = false) String rankingType,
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
                1,
                pageNo,
                pageSize,
                DataPermission.fromHeaders(parseLong(userId), dataScope, divisionId, officeId, customUserIds)));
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
