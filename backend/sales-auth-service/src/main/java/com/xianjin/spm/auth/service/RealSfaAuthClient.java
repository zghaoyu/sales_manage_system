package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.config.SfaAuthProperties;
import com.xianjin.spm.auth.dto.SfaTokenExchangeRequest;
import com.xianjin.spm.common.BusinessException;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "auth.sfa", name = "mode", havingValue = "real")
public class RealSfaAuthClient implements SfaAuthClient {
    private final SfaAuthProperties properties;
    private final RestClient restClient;

    public RealSfaAuthClient(SfaAuthProperties properties) {
        this.properties = properties;
        if (properties.normalizedEndpoint().isBlank()) {
            throw new BusinessException(400, "auth.sfa.endpoint is required in real mode");
        }
        this.restClient = RestClient.builder().baseUrl(properties.normalizedEndpoint()).build();
    }

    @Override
    public SfaIdentity exchange(SfaTokenExchangeRequest request) {
        Map<?, ?> response = restClient.post()
                .uri("/token/exchange")
                .body(Map.of(
                        "token", request.sfaToken(),
                        "appKey", properties.appKey() == null ? "" : properties.appKey()))
                .retrieve()
                .body(Map.class);
        if (response == null) {
            throw new BusinessException(502, "sfa token exchange failed");
        }
        Object data = response.get("data");
        Map<?, ?> payload = data instanceof Map<?, ?> map ? map : response;
        String employeeNo = text(payload.get("employee_no"));
        if (employeeNo == null) {
            throw new BusinessException(401, "sfa employee_no is empty");
        }
        return new SfaIdentity(employeeNo, false, "SFA");
    }

    private String text(Object value) {
        return value == null || value.toString().isBlank() ? null : value.toString().trim();
    }
}
