package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.dto.SfaTokenExchangeRequest;

public interface SfaAuthClient {
    SfaIdentity exchange(SfaTokenExchangeRequest request);
}
