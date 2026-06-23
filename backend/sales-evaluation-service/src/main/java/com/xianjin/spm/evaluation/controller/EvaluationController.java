package com.xianjin.spm.evaluation.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataPermissionRequired;
import com.xianjin.spm.evaluation.dto.EvaluationCreateRequest;
import com.xianjin.spm.evaluation.dto.EvaluationResponse;
import com.xianjin.spm.evaluation.dto.PointDetailResponse;
import com.xianjin.spm.evaluation.dto.PointSummaryResponse;
import com.xianjin.spm.evaluation.dto.ScoreResponse;
import com.xianjin.spm.evaluation.dto.ScoreRuleResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmitRequest;
import com.xianjin.spm.evaluation.service.EvaluationService;
import com.xianjin.spm.evaluation.service.PointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评价评分只读接口。
 *
 * <p>边界: P1 只交付读查询；创建评价、提交评分写入放后续轮次与权限、操作日志绑定。</p>
 */
@Tag(name = "评价评分", description = "每日评价、周/月评分、评分规则查询接口")
@Validated
@RestController
@RequestMapping("/api/v1")
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final PointService pointService;

    public EvaluationController(EvaluationService evaluationService, PointService pointService) {
        this.evaluationService = evaluationService;
        this.pointService = pointService;
    }

    /**
     * 查询我的每日评价。
     *
     * @param userId gateway 透传的用户 ID
     * @return 评价列表
     */
    @Operation(summary = "查询我的评价", description = "按 X-User-Id 查询当前用户每日评价列表，按评价日期倒序")
    @DataPermissionRequired
    @GetMapping("/evaluation/my-list")
    public ApiResponse<List<EvaluationResponse>> myEvaluations(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(evaluationService.myEvaluations(
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询我的评分。
     *
     * @param userId gateway 透传的用户 ID
     * @return 评分列表
     */
    @Operation(summary = "查询我的评分", description = "按 X-User-Id 查询当前用户周/月评分列表")
    @DataPermissionRequired
    @GetMapping("/score/my")
    public ApiResponse<List<ScoreResponse>> myScore(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(evaluationService.myScores(
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    /**
     * 查询评分规则。
     *
     * @param ruleType 规则类型：1 计划，2 结果，3 目标，4 项目，5 综合
     * @return 评分规则列表
     */
    @Operation(summary = "查询评分规则", description = "查询启用评分规则，ruleType 为空返回全部")
    @GetMapping("/score-rule/list")
    public ApiResponse<List<ScoreRuleResponse>> scoreRules(
            @RequestParam(value = "ruleType", required = false) Integer ruleType) {
        return ApiResponse.success(evaluationService.scoreRules(ruleType));
    }

    @Operation(summary = "创建评价", description = "创建每日工作评价")
    @DataPermissionRequired
    @PostMapping("/evaluation/create")
    public ApiResponse<Map<String, Long>> createEvaluation(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestBody EvaluationCreateRequest request) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("id", evaluationService.createEvaluation(request,
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "提交评分", description = "提交周/月评分")
    @DataPermissionRequired
    @PostMapping("/score/submit")
    public ApiResponse<Map<String, Long>> submitScore(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds,
            @RequestBody ScoreSubmitRequest request) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(Map.of("id", evaluationService.submitScore(request,
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds))));
    }

    @Operation(summary = "查询我的积分汇总", description = "按数据权限查询当前用户或组织积分汇总")
    @DataPermissionRequired
    @GetMapping("/points/my-summary")
    public ApiResponse<PointSummaryResponse> myPointSummary(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(pointService.mySummary(
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds)));
    }

    @Operation(summary = "查询我的积分明细", description = "按数据权限查询当前用户或组织积分明细")
    @DataPermissionRequired
    @GetMapping("/points/my-detail")
    public ApiResponse<List<PointDetailResponse>> myPointDetails(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = DataPermission.DATA_SCOPE_HEADER, required = false) String dataScope,
            @RequestHeader(value = DataPermission.DIVISION_ID_HEADER, required = false) String divisionId,
            @RequestHeader(value = DataPermission.OFFICE_ID_HEADER, required = false) String officeId,
            @RequestHeader(value = DataPermission.CUSTOM_USER_IDS_HEADER, required = false) String customUserIds) {
        Long currentUserId = parseUserId(userId);
        return ApiResponse.success(pointService.myDetails(
                DataPermission.fromHeaders(currentUserId, dataScope, divisionId, officeId, customUserIds)));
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
