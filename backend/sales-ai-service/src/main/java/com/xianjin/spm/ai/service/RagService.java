package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.DataPermission;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RagService {
    private final AiAuditService aiAuditService;

    public RagService(AiAuditService aiAuditService) {
        this.aiAuditService = aiAuditService;
    }

    public Map<String, Object> search(String traceId, String query, DataPermission permission) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        List<Map<String, Object>> references = List.of(
                Map.of("sourceType", "DOC", "sourceId", "AGENTS.md", "title", "项目治理规范", "mock", true),
                Map.of("sourceType", "DOC", "sourceId", "recovery-roadmap.md", "title", "恢复路线图", "mock", true)
        );
        Map<String, Object> result = Map.of(
                "query", query,
                "answer", "当前未配置真实向量库，返回隔离 Mock Vector Adapter 检索结果。",
                "references", references,
                "mock", true,
                "mockReason", "未配置真实向量库和 Embedding 服务，待真实凭证联调");
        aiAuditService.record(traceId, "RAG", p, "MOCK_VECTOR_ADAPTER",
                "rag search", query, String.valueOf(result), true);
        return result;
    }
}
