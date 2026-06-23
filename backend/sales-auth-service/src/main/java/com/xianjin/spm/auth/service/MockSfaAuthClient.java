package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.SfaTokenExchangeRequest;
import com.xianjin.spm.common.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "auth.sfa", name = "mode", havingValue = "mock", matchIfMissing = true)
public class MockSfaAuthClient implements SfaAuthClient {
    @Override
    public SfaIdentity exchange(SfaTokenExchangeRequest request) {
        String token = request.sfaToken() == null ? "" : request.sfaToken().trim();
        if (!token.startsWith("mock-sfa:")) {
            throw new BusinessException(401, "invalid sfa token");
        }
        String employeeNo = token.substring("mock-sfa:".length()).trim();
        if (employeeNo.isBlank()) {
            throw new BusinessException(401, "invalid sfa token");
        }
        return new SfaIdentity(employeeNo, true, "MOCK");
    }
}
