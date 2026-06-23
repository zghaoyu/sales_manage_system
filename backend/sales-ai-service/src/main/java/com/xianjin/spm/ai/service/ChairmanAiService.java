package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.DataPermission;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ChairmanAiService {
    private final AiAuditService aiAuditService;

    public ChairmanAiService(AiAuditService aiAuditService) {
        this.aiAuditService = aiAuditService;
    }

    public Map<String, Object> overview(String traceId, DataPermission permission) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        Map<String, Object> result = Map.of(
                "dataMode", "EXPLICIT_MOCK",
                "mock", true,
                "mockReason", "董事长端真实经营指标需接入dashboard、SFA和财务数据后展示",
                "sections", List.of(
                        Map.of("name", "目标达成", "status", "待真实数据联调", "mock", true),
                        Map.of("name", "风险中心", "status", "待真实数据联调", "mock", true),
                        Map.of("name", "事业部PK", "status", "待真实数据联调", "mock", true)
                ));
        aiAuditService.record(traceId, "CHAIRMAN_OVERVIEW", p, "CONTROLLED_MOCK",
                "chairman overview", p.scope().name(), String.valueOf(result), true);
        return result;
    }
}
