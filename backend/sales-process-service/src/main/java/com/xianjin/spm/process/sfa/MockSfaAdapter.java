package com.xianjin.spm.process.sfa;

import com.xianjin.spm.process.dto.SfaSalesResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "sfa", name = "mode", havingValue = "mock", matchIfMissing = true)
public class MockSfaAdapter implements SfaAdapter {
    @Override
    public List<SfaSalesResponse> sales(String periodCode) {
        return List.of(new SfaSalesResponse(
                "mock-sfa-sales-" + (periodCode == null || periodCode.isBlank() ? "current" : periodCode),
                LocalDate.now(), 10L, 100L, 6L, "POWER_TRAIN",
                new BigDecimal("12800.00"), new BigDecimal("320.00"),
                true, "待真实 SFA 凭证联调"));
    }
}
