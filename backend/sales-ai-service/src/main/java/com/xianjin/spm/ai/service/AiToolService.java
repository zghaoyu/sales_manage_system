package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class AiToolService {
    private final AiAuditService aiAuditService;

    private final List<Map<String, Object>> tools = List.of(
            tool("TARGET_READ", "目标读取", "api:target:monthly-my", "sales-target-service", false),
            tool("PROCESS_READ", "过程读取", "api:process:work-plan-list", "sales-process-service", false),
            tool("EVALUATION_READ", "评价读取", "api:evaluation:list", "sales-evaluation-service", false),
            tool("RANKING_READ", "排行榜读取", "api:ranking:list", "sales-dashboard-service", false),
            tool("SFA_READ", "SFA读取", "api:sfa:customer-list", "sales-process-service", true)
    );

    public AiToolService(AiAuditService aiAuditService) {
        this.aiAuditService = aiAuditService;
    }

    public List<Map<String, Object>> listTools() {
        return tools;
    }

    public Map<String, Object> invoke(String traceId, String toolCode, Map<String, Object> parameters,
                                      DataPermission permission, Set<String> apiPermissions) {
        Map<String, Object> tool = tools.stream()
                .filter(item -> toolCode.equals(item.get("toolCode")))
                .findFirst()
                .orElseThrow(() -> new BusinessException(404, "AI Tool not registered"));
        String requiredPermission = String.valueOf(tool.get("requiredPermission"));
        if (!apiPermissions.contains(requiredPermission)) {
            throw new BusinessException(403, "AI Tool permission denied");
        }
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        Map<String, Object> result = Map.of(
                "toolCode", toolCode,
                "sourceService", tool.get("sourceService"),
                "dataScope", p.scope().name(),
                "mock", tool.get("externalMock"),
                "records", List.of(),
                "message", "Tool registry已完成权限校验；跨服务真实读取需接入内部服务客户端后返回业务记录");
        aiAuditService.record(traceId, "AI_TOOL", p, "TOOL_REGISTRY",
                "invoke " + toolCode, String.valueOf(parameters), String.valueOf(result), true);
        return result;
    }

    private Map<String, Object> tool(String code, String name, String permission,
                                     String sourceService, boolean externalMock) {
        return Map.of(
                "toolCode", code,
                "toolName", name,
                "requiredPermission", permission,
                "sourceService", sourceService,
                "externalMock", externalMock);
    }
}
