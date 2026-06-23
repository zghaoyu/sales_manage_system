package com.xianjin.spm.evaluation.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.evaluation.dto.PointDetailResponse;
import com.xianjin.spm.evaluation.dto.PointSummaryResponse;
import com.xianjin.spm.evaluation.dto.ScoreSubmission;
import com.xianjin.spm.evaluation.repository.PointRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 积分应用服务。
 */
@Service
public class PointService {
    private final PointRepository pointRepository;

    public PointService(PointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    public Long issueScorePoints(ScoreSubmission submission) {
        if (submission == null || submission.scoreId() == null || submission.scoreId() <= 0) {
            throw new BusinessException(400, "scoreId is required");
        }
        if (!submission.created()) {
            return 0L;
        }
        return pointRepository.issueScorePoint(submission);
    }

    public PointSummaryResponse mySummary(DataPermission permission) {
        return pointRepository.findSummaryByScope(permission);
    }

    public List<PointDetailResponse> myDetails(DataPermission permission) {
        return pointRepository.findDetailsByScope(permission);
    }
}
