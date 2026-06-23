package com.xianjin.spm.dashboard.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.PageRequest;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.MyRankResponse;
import com.xianjin.spm.dashboard.dto.RankingRefreshResponse;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import com.xianjin.spm.dashboard.repository.RankingRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RankingService {
    private static final String DEFAULT_RANKING_TYPE = "POINT";

    private final RankingRepository rankingRepository;

    public RankingService(RankingRepository rankingRepository) {
        this.rankingRepository = rankingRepository;
    }

    @Transactional
    public RankingRefreshResponse refresh(String periodCode, String rankingType, Long operatorId) {
        if (operatorId == null || operatorId <= 0) {
            throw new BusinessException(401, "missing user context");
        }
        String normalizedPeriod = normalizePeriodCode(periodCode);
        String normalizedType = normalizeRankingType(rankingType);
        LocalDate snapshotDate = LocalDate.now();
        int refreshed = rankingRepository.refreshSnapshots(normalizedPeriod, normalizedType, snapshotDate, operatorId);
        return new RankingRefreshResponse(normalizedPeriod, normalizedType, snapshotDate, refreshed);
    }

    public PageResult<RankingResponse> list(
            String periodCode,
            String rankingType,
            Integer scopeType,
            Integer pageNo,
            Integer pageSize,
            DataPermission permission) {
        assertPermission(permission);
        return rankingRepository.findRankings(
                normalizePeriodCode(periodCode),
                normalizeRankingType(rankingType),
                normalizeScopeType(scopeType),
                permission,
                new PageRequest(pageNo, pageSize));
    }

    public MyRankResponse myRank(String periodCode, String rankingType, DataPermission permission) {
        assertPermission(permission);
        RankingResponse ranking = rankingRepository.findMyRank(
                        normalizePeriodCode(periodCode),
                        normalizeRankingType(rankingType),
                        permission.userId())
                .orElse(null);
        return new MyRankResponse(ranking != null, ranking);
    }

    private String normalizePeriodCode(String periodCode) {
        if (periodCode == null || periodCode.isBlank()) {
            return YearMonth.now().toString();
        }
        return periodCode.trim();
    }

    private String normalizeRankingType(String rankingType) {
        if (rankingType == null || rankingType.isBlank()) {
            return DEFAULT_RANKING_TYPE;
        }
        return rankingType.trim().toUpperCase();
    }

    private Integer normalizeScopeType(Integer scopeType) {
        if (scopeType == null) {
            return 1;
        }
        if (scopeType == 1 || scopeType == 3 || scopeType == 4) {
            return scopeType;
        }
        throw new BusinessException(400, "unsupported ranking scope type");
    }

    private void assertPermission(DataPermission permission) {
        if (permission == null || permission.userId() == null || permission.userId() <= 0) {
            throw new BusinessException(401, "missing user context");
        }
    }
}
