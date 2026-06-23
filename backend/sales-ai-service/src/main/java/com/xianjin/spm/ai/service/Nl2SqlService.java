package com.xianjin.spm.ai.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class Nl2SqlService {
    private final AiAuditService aiAuditService;

    public Nl2SqlService(AiAuditService aiAuditService) {
        this.aiAuditService = aiAuditService;
    }

    public Map<String, Object> query(String traceId, String question, DataPermission permission) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        String table = resolveTable(question);
        String sql = "SELECT * FROM " + table + dataScopeClause(table, p) + " LIMIT 100";
        validateReadOnly(sql);
        Map<String, Object> result = Map.of(
                "question", question,
                "sql", sql,
                "readOnly", true,
                "executed", false,
                "dataScope", p.scope().name(),
                "rows", java.util.List.of(),
                "message", "已生成只读白名单SQL；当前接口不直接执行，避免未审计问数越权");
        aiAuditService.record(traceId, "NL2SQL", p, "SQL_SAFETY_ENGINE",
                "nl2sql readonly", question, String.valueOf(result), true);
        return result;
    }

    private String resolveTable(String question) {
        String q = question == null ? "" : question.toLowerCase(Locale.ROOT);
        if (q.contains("sfa") || q.contains("客户") || q.contains("拜访")) {
            return q.contains("拜访") ? "crm_visit_record" : "crm_customer";
        }
        if (q.contains("排行") || q.contains("积分")) {
            return "ranking_snapshot";
        }
        if (q.contains("评价") || q.contains("评分")) {
            return "work_evaluation";
        }
        if (q.contains("结果")) {
            return "work_result";
        }
        if (q.contains("计划")) {
            return "work_plan";
        }
        return "sales_target_monthly";
    }

    private String dataScopeClause(String table, DataPermission permission) {
        if (permission.scope() == DataScope.ALL || permission.scope() == DataScope.MARKETING) {
            return " WHERE is_deleted = 0";
        }
        if (permission.scope() == DataScope.DIVISION && permission.divisionId() > 0) {
            return " WHERE is_deleted = 0 AND division_id = " + permission.divisionId();
        }
        if (permission.scope() == DataScope.OFFICE && permission.officeId() > 0) {
            return " WHERE is_deleted = 0 AND office_id = " + permission.officeId();
        }
        String userColumn = table.equals("crm_customer") ? "owner_user_id" : "user_id";
        return " WHERE is_deleted = 0 AND " + userColumn + " = " + permission.userId();
    }

    private void validateReadOnly(String sql) {
        String normalized = sql.toLowerCase(Locale.ROOT);
        if (!normalized.startsWith("select ") || normalized.contains(";")
                || normalized.contains("--") || normalized.contains("/*")) {
            throw new BusinessException(400, "NL2SQL only supports single read-only SELECT");
        }
        for (String keyword : java.util.List.of(" insert ", " update ", " delete ", " drop ", " alter ", " truncate ")) {
            if (normalized.contains(keyword)) {
                throw new BusinessException(400, "Dangerous SQL keyword rejected");
            }
        }
    }
}
