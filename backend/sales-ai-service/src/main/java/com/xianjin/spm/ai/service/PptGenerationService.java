package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

@Service
public class PptGenerationService {
    private static final DateTimeFormatter TASK_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final JdbcTemplate jdbcTemplate;
    private final AiAuditService aiAuditService;

    public PptGenerationService(JdbcTemplate jdbcTemplate, AiAuditService aiAuditService) {
        this.jdbcTemplate = jdbcTemplate;
        this.aiAuditService = aiAuditService;
    }

    public Map<String, Object> create(String traceId, String reportType, String periodCode, Integer scopeType,
                                      Long scopeId, String title, String templateCode, DataPermission permission) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        String taskNo = "PPT" + LocalDateTime.now().format(TASK_NO_FORMATTER);
        String fileUrl = "/mock-files/ppt/" + taskNo + ".pptx";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO ppt_generation_task (
                      task_no, report_type, period_code, scope_type, scope_id, title,
                      content_config_json, template_code, task_status, progress, file_url,
                      start_time, end_time, create_by, update_by
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 2, 100, ?, NOW(), NOW(), ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, taskNo);
            ps.setString(2, reportType);
            ps.setString(3, periodCode);
            ps.setInt(4, scopeType == null ? 4 : scopeType);
            ps.setLong(5, scopeId == null ? 0L : scopeId);
            ps.setString(6, title);
            ps.setString(7, "{\"mock\":true,\"mockReason\":\"待真实PPT生成器联调\"}");
            ps.setString(8, templateCode);
            ps.setString(9, fileUrl);
            ps.setLong(10, p.userId());
            ps.setLong(11, p.userId());
            return ps;
        }, keyHolder);
        Long id = keyHolder.getKey() == null ? 0L : keyHolder.getKey().longValue();
        Map<String, Object> result = detail(id);
        aiAuditService.record(traceId, "PPT", p, "MOCK_PPT_GENERATOR",
                "ppt create", title, String.valueOf(result), true);
        return result;
    }

    public List<Map<String, Object>> list(String reportType) {
        if (reportType != null && !reportType.isBlank()) {
            return jdbcTemplate.queryForList("""
                    SELECT id, task_no, report_type, period_code, scope_type, scope_id, title,
                           template_code, task_status, progress, file_url, error_message, create_time
                    FROM ppt_generation_task
                    WHERE is_deleted = 0 AND report_type = ?
                    ORDER BY id DESC LIMIT 100
                    """, reportType);
        }
        return jdbcTemplate.queryForList("""
                SELECT id, task_no, report_type, period_code, scope_type, scope_id, title,
                       template_code, task_status, progress, file_url, error_message, create_time
                FROM ppt_generation_task
                WHERE is_deleted = 0
                ORDER BY id DESC LIMIT 100
                """);
    }

    public Map<String, Object> detail(Long id) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT id, task_no, report_type, period_code, scope_type, scope_id, title,
                       content_config_json, template_code, task_status, progress, file_url,
                       error_message, create_time
                FROM ppt_generation_task
                WHERE is_deleted = 0 AND id = ?
                LIMIT 1
                """, id);
        if (rows.isEmpty()) {
            throw new BusinessException(404, "PPT task not found");
        }
        return rows.get(0);
    }

    public Map<String, Object> preview(Long id) {
        Map<String, Object> task = detail(id);
        return Map.of("id", id, "previewUrl", task.get("file_url"), "mock", true,
                "mockReason", "待真实PPT预览服务联调");
    }

    public Map<String, Object> download(Long id) {
        Map<String, Object> task = detail(id);
        return Map.of("id", id, "downloadUrl", task.get("file_url"), "mock", true,
                "mockReason", "待真实文件服务联调");
    }
}
