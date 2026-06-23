package com.xianjin.spm.evaluation.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.evaluation.dto.PointDetailResponse;
import com.xianjin.spm.evaluation.dto.PointSummaryResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.entity.PointDetail;
import com.xianjin.spm.evaluation.entity.PointSummary;
import com.xianjin.spm.evaluation.mapper.PointDetailMapper;
import com.xianjin.spm.evaluation.mapper.PointSummaryMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 积分明细和汇总数据访问。
 */
@Repository
public class PointRepository {
    static final String POINT_TYPE_SCORE = "SCORE";
    static final String BIZ_TYPE_WORK_SCORE = "WORK_SCORE";
    static final int POINT_DIRECTION_INCREASE = 1;

    private final PointDetailMapper pointDetailMapper;
    private final PointSummaryMapper pointSummaryMapper;

    public PointRepository(PointDetailMapper pointDetailMapper, PointSummaryMapper pointSummaryMapper) {
        this.pointDetailMapper = pointDetailMapper;
        this.pointSummaryMapper = pointSummaryMapper;
    }

    public boolean hasScorePoint(Long scoreId) {
        if (scoreId == null || scoreId <= 0) {
            return false;
        }
        Long count = pointDetailMapper.selectCount(new LambdaQueryWrapper<PointDetail>()
                .eq(PointDetail::getPointType, POINT_TYPE_SCORE)
                .eq(PointDetail::getSourceScoreId, scoreId));
        return count != null && count > 0;
    }

    public Long issueScorePoint(ScoreSubmission submission) {
        if (hasScorePoint(submission.scoreId())) {
            return 0L;
        }
        PointDetail detail = new PointDetail();
        detail.setPointNo("PT-SCORE-" + submission.scoreId());
        detail.setUserId(submission.userId());
        detail.setEmployeeNo(defaultEmployeeNo(submission));
        detail.setDivisionId(defaultLong(submission.divisionId()));
        detail.setOfficeId(defaultLong(submission.officeId()));
        detail.setPointPeriod(submission.periodCode());
        detail.setPointDate(LocalDate.now());
        detail.setPointType(POINT_TYPE_SCORE);
        detail.setPointDirection(POINT_DIRECTION_INCREASE);
        detail.setPointValue(defaultDecimal(submission.finalScore()));
        detail.setBizType(BIZ_TYPE_WORK_SCORE);
        detail.setBizId(submission.scoreId());
        detail.setSourceEvaluationId(0L);
        detail.setSourceScoreId(submission.scoreId());
        detail.setOperatorUserId(0L);
        detail.setReason("score submitted");
        detail.setRemark("score submitted");
        pointDetailMapper.insert(detail);
        increaseSummary(detail);
        return detail.getId();
    }

    public List<PointDetailResponse> findDetailsByScope(DataPermission permission) {
        LambdaQueryWrapper<PointDetail> wrapper = new LambdaQueryWrapper<PointDetail>()
                .orderByDesc(PointDetail::getPointDate)
                .orderByDesc(PointDetail::getId)
                .last("limit 100");
        if (!applyDetailScope(wrapper, safePermission(permission))) {
            return List.of();
        }
        return pointDetailMapper.selectList(wrapper).stream().map(this::toDetailResponse).toList();
    }

    public PointSummaryResponse findSummaryByScope(DataPermission permission) {
        DataPermission safe = safePermission(permission);
        LambdaQueryWrapper<PointSummary> wrapper = new LambdaQueryWrapper<>();
        if (!applySummaryScope(wrapper, safe)) {
            return emptySummary(safe);
        }
        PointSummary summary = pointSummaryMapper.selectList(wrapper).stream()
                .reduce(this::mergeSummary)
                .orElse(null);
        if (summary == null) {
            return emptySummary(safe);
        }
        return toSummaryResponse(summary);
    }

    private void increaseSummary(PointDetail detail) {
        PointSummary summary = pointSummaryMapper.selectOne(new LambdaQueryWrapper<PointSummary>()
                .eq(PointSummary::getUserId, detail.getUserId())
                .eq(PointSummary::getPointPeriod, detail.getPointPeriod())
                .last("limit 1"));
        if (summary == null) {
            summary = new PointSummary();
            summary.setPointPeriod(detail.getPointPeriod());
            summary.setUserId(detail.getUserId());
            summary.setEmployeeNo(detail.getEmployeeNo());
            summary.setDivisionId(defaultLong(detail.getDivisionId()));
            summary.setOfficeId(defaultLong(detail.getOfficeId()));
            summary.setEarnedPoints(defaultDecimal(detail.getPointValue()));
            summary.setDeductedPoints(BigDecimal.ZERO);
            summary.setTotalPoints(defaultDecimal(detail.getPointValue()));
            summary.setDetailCount(1);
            summary.setRankNo(0);
            summary.setLastPointTime(LocalDateTime.now());
            summary.setSummaryStatus(1);
            pointSummaryMapper.insert(summary);
            return;
        }
        summary.setEmployeeNo(detail.getEmployeeNo());
        summary.setDivisionId(defaultLong(detail.getDivisionId()));
        summary.setOfficeId(defaultLong(detail.getOfficeId()));
        summary.setEarnedPoints(defaultDecimal(summary.getEarnedPoints()).add(defaultDecimal(detail.getPointValue())));
        summary.setTotalPoints(defaultDecimal(summary.getTotalPoints()).add(defaultDecimal(detail.getPointValue())));
        summary.setDetailCount(defaultInt(summary.getDetailCount()) + 1);
        summary.setLastPointTime(LocalDateTime.now());
        summary.setSummaryStatus(1);
        pointSummaryMapper.updateById(summary);
    }

    private boolean applyDetailScope(LambdaQueryWrapper<PointDetail> wrapper, DataPermission permission) {
        if (permission.scope() == DataScope.ALL || permission.scope() == DataScope.MARKETING) {
            return true;
        }
        if (permission.scope() == DataScope.DIVISION) {
            wrapper.eq(PointDetail::getDivisionId, permission.divisionId());
            return true;
        }
        if (permission.scope() == DataScope.OFFICE) {
            wrapper.eq(PointDetail::getOfficeId, permission.officeId());
            return true;
        }
        if (permission.scope() == DataScope.CUSTOM) {
            if (!permission.hasCustomUsers()) {
                return false;
            }
            wrapper.in(PointDetail::getUserId, permission.customUserIds());
            return true;
        }
        wrapper.eq(PointDetail::getUserId, permission.userId());
        return true;
    }

    private boolean applySummaryScope(LambdaQueryWrapper<PointSummary> wrapper, DataPermission permission) {
        if (permission.scope() == DataScope.ALL || permission.scope() == DataScope.MARKETING) {
            return true;
        }
        if (permission.scope() == DataScope.DIVISION) {
            wrapper.eq(PointSummary::getDivisionId, permission.divisionId());
            return true;
        }
        if (permission.scope() == DataScope.OFFICE) {
            wrapper.eq(PointSummary::getOfficeId, permission.officeId());
            return true;
        }
        if (permission.scope() == DataScope.CUSTOM) {
            if (!permission.hasCustomUsers()) {
                return false;
            }
            wrapper.in(PointSummary::getUserId, permission.customUserIds());
            return true;
        }
        wrapper.eq(PointSummary::getUserId, permission.userId());
        return true;
    }

    private PointSummary mergeSummary(PointSummary left, PointSummary right) {
        left.setEarnedPoints(defaultDecimal(left.getEarnedPoints()).add(defaultDecimal(right.getEarnedPoints())));
        left.setDeductedPoints(defaultDecimal(left.getDeductedPoints()).add(defaultDecimal(right.getDeductedPoints())));
        left.setTotalPoints(defaultDecimal(left.getTotalPoints()).add(defaultDecimal(right.getTotalPoints())));
        left.setDetailCount(defaultInt(left.getDetailCount()) + defaultInt(right.getDetailCount()));
        if (left.getLastPointTime() == null
                || right.getLastPointTime() != null && right.getLastPointTime().isAfter(left.getLastPointTime())) {
            left.setLastPointTime(right.getLastPointTime());
        }
        return left;
    }

    private PointDetailResponse toDetailResponse(PointDetail detail) {
        return new PointDetailResponse(
                detail.getId(),
                detail.getPointNo(),
                detail.getUserId(),
                detail.getEmployeeNo(),
                detail.getDivisionId(),
                detail.getOfficeId(),
                detail.getPointPeriod(),
                detail.getPointDate(),
                detail.getPointType(),
                detail.getPointDirection(),
                detail.getPointValue(),
                detail.getBizType(),
                detail.getBizId(),
                detail.getSourceScoreId(),
                detail.getReason(),
                detail.getRemark());
    }

    private PointSummaryResponse toSummaryResponse(PointSummary summary) {
        return new PointSummaryResponse(
                summary.getPointPeriod(),
                summary.getUserId(),
                summary.getEmployeeNo(),
                summary.getDivisionId(),
                summary.getOfficeId(),
                defaultDecimal(summary.getEarnedPoints()),
                defaultDecimal(summary.getDeductedPoints()),
                defaultDecimal(summary.getTotalPoints()),
                defaultInt(summary.getDetailCount()),
                summary.getLastPointTime());
    }

    private PointSummaryResponse emptySummary(DataPermission permission) {
        return new PointSummaryResponse(null, permission.userId(), null, permission.divisionId(), permission.officeId(),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, null);
    }

    private DataPermission safePermission(DataPermission permission) {
        return permission == null ? DataPermission.self(0L) : permission;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Integer defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String defaultEmployeeNo(ScoreSubmission submission) {
        if (submission.employeeNo() != null && !submission.employeeNo().isBlank()) {
            return submission.employeeNo();
        }
        throw new BusinessException(400, "employeeNo is required");
    }
}
