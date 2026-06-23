package com.xianjin.spm.dashboard.feign;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.dashboard.dto.MonthlyTargetFeignResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "sales-target-service")
public interface TargetFeignClient {
    @GetMapping("/api/v1/target/monthly/list")
    ApiResponse<List<MonthlyTargetFeignResponse>> monthlyTargets(
            @RequestParam(value = "periodCode", required = false) String periodCode,
            @RequestParam(value = "divisionId", required = false) Long divisionId,
            @RequestParam(value = "officeId", required = false) Long officeId,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "indicatorId", required = false) Long indicatorId,
            @RequestParam(value = "auditStatus", required = false) Integer auditStatus);
}
