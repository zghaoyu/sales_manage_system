package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.FeishuLoginRequest;
import com.xianjin.spm.common.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "auth.feishu", name = "mode", havingValue = "mock", matchIfMissing = true)
public class MockFeishuAuthClient implements FeishuAuthClient {
    @Override
    public FeishuIdentity resolveIdentity(FeishuLoginRequest request) {
        String code = normalize(request.code());
        String employeeNo = firstText(request.employeeNo(), prefixedValue(code, "emp:"),
                prefixedValue(code, "employee:"));
        String mobile = firstText(request.mobile(), prefixedValue(code, "mobile:"));
        String feishuUserId = firstText(request.feishuUserId(), prefixedValue(code, "fs:"),
                prefixedValue(code, "user:"));
        String feishuOpenId = firstText(request.feishuOpenId(), prefixedValue(code, "open:"));
        String feishuUnionId = firstText(request.feishuUnionId(), prefixedValue(code, "union:"));
        if (!hasText(employeeNo) && !hasText(mobile) && !hasText(feishuUserId)
                && !hasText(feishuOpenId) && !hasText(feishuUnionId)) {
            throw new BusinessException(400,
                    "mock feishu code must use emp:/mobile:/fs:/open:/union: prefix; check AUTH_FEISHU_MODE");
        }
        return new FeishuIdentity(employeeNo, mobile, feishuUserId, feishuOpenId, feishuUnionId, true, "MOCK");
    }

    private String prefixedValue(String code, String prefix) {
        if (!hasText(code) || !code.startsWith(prefix)) {
            return null;
        }
        return normalize(code.substring(prefix.length()));
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return normalize(value);
            }
        }
        return null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
