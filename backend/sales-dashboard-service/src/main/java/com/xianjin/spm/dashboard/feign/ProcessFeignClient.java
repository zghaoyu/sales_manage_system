package com.xianjin.spm.dashboard.feign;

import com.xianjin.spm.common.ApiResponse;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "sales-process-service")
public interface ProcessFeignClient {
    @GetMapping("/api/v1/work-plan/my-list")
    ApiResponse<List<Map<String, Object>>> myWorkPlans(@RequestHeader("X-User-Id") String userId);
}
