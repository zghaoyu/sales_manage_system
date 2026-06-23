package com.xianjin.spm.org.feishu;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.org.config.OrgFeishuProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeishuContactAdapterTest {
    @Test
    void fetchContactShouldRejectMissingAppId() {
        OrgFeishuProperties properties = new OrgFeishuProperties();
        properties.setAppSecret("secret-from-env");
        FeishuContactAdapter adapter = new FeishuContactAdapter(properties);

        assertThatThrownBy(adapter::fetchContact)
                .isInstanceOf(BusinessException.class)
                .hasMessage("org.feishu.app-id is required");
    }

    @Test
    void fetchContactShouldRejectMissingAppSecret() {
        OrgFeishuProperties properties = new OrgFeishuProperties();
        properties.setAppId("cli_xxx");
        FeishuContactAdapter adapter = new FeishuContactAdapter(properties);

        assertThatThrownBy(adapter::fetchContact)
                .isInstanceOf(BusinessException.class)
                .hasMessage("org.feishu.app-secret is required");
    }
}
