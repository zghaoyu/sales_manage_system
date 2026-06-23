package com.xianjin.spm.process.sfa;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.process.dto.SfaSalesResponse;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "sfa", name = "mode", havingValue = "real")
public class RealSfaAdapter implements SfaAdapter {
    @Override
    public List<SfaSalesResponse> sales(String periodCode) {
        throw new BusinessException(501, "real SFA adapter requires tenant credentials and field mapping");
    }
}
