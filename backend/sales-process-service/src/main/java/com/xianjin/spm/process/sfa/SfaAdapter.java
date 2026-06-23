package com.xianjin.spm.process.sfa;

import com.xianjin.spm.process.dto.SfaSalesResponse;
import java.util.List;

public interface SfaAdapter {
    List<SfaSalesResponse> sales(String periodCode);
}
