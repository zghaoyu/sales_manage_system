package com.xianjin.spm.dashboard.feign;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.dashboard.dto.ScoreFeignResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "sales-evaluation-service")
public interface EvaluationFeignClient {
    @GetMapping("/api/v1/score/my")
    ApiResponse<List<ScoreFeignResponse>> myScore(@RequestHeader("X-User-Id") String userId);
}
