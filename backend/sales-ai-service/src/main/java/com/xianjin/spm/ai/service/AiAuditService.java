package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.DataPermission;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AiAuditService {
    private final JdbcTemplate jdbcTemplate;

    public AiAuditService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void record(String traceId, String sceneType, DataPermission permission, String modelName,
                       String promptText, String inputText, String outputText, boolean mock) {
        int promptTokens = estimateTokens(promptText) + estimateTokens(inputText);
        int completionTokens = estimateTokens(outputText);
        BigDecimal cost = mock ? BigDecimal.ZERO : BigDecimal.valueOf(promptTokens + completionTokens)
                .multiply(new BigDecimal("0.00002"));
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        jdbcTemplate.update("""
                INSERT INTO ai_call_audit (
                  trace_id, scene_type, user_id, data_scope, model_name, prompt_text,
                  input_text, output_text, prompt_tokens, completion_tokens, cost_amount,
                  mock_flag, create_by, update_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                safe(traceId, "NO_TRACE"),
                safe(sceneType, "UNKNOWN"),
                p.userId(),
                p.scope().name(),
                safe(modelName, "MOCK_MODEL"),
                promptText,
                inputText,
                outputText,
                promptTokens,
                completionTokens,
                cost,
                mock ? 1 : 0,
                p.userId(),
                p.userId());
    }

    public List<Map<String, Object>> list(String sceneType, Long userId) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, trace_id, scene_type, user_id, data_scope, model_name,
                       prompt_tokens, completion_tokens, cost_amount, mock_flag, create_time
                FROM ai_call_audit
                WHERE is_deleted = 0
                """);
        if (sceneType != null && !sceneType.isBlank() && userId != null && userId > 0) {
            sql.append(" AND scene_type = ? AND user_id = ? ORDER BY id DESC LIMIT 100");
            return jdbcTemplate.queryForList(sql.toString(), sceneType, userId);
        }
        if (sceneType != null && !sceneType.isBlank()) {
            sql.append(" AND scene_type = ? ORDER BY id DESC LIMIT 100");
            return jdbcTemplate.queryForList(sql.toString(), sceneType);
        }
        if (userId != null && userId > 0) {
            sql.append(" AND user_id = ? ORDER BY id DESC LIMIT 100");
            return jdbcTemplate.queryForList(sql.toString(), userId);
        }
        sql.append(" ORDER BY id DESC LIMIT 100");
        return jdbcTemplate.queryForList(sql.toString());
    }

    private int estimateTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(text.length() / 4.0));
    }

    private String safe(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
