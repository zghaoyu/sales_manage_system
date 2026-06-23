package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.FeishuLoginRequest;

public interface FeishuAuthClient {
    FeishuIdentity resolveIdentity(FeishuLoginRequest request);
}
