package com.xianjin.spm.common;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 登录、操作和审计日志落库组件。
 */
public class AuditLogRecorder {
    private static final Logger log = LoggerFactory.getLogger(AuditLogRecorder.class);
    private static final int MAX_TEXT_LENGTH = 2000;

    private final NamedParameterJdbcOperations jdbcOperations;

    public AuditLogRecorder(NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    public void recordLogin(Long userId, String employeeNo, int loginType, boolean success, String errorMessage) {
        try {
            jdbcOperations.update("""
                            insert into sys_login_log
                            (user_id, employee_no, login_type, ip_address, user_agent, login_status, error_message, create_by, update_by)
                            values
                            (:userId, :employeeNo, :loginType, :ipAddress, :userAgent, :loginStatus, :errorMessage, :userId, :userId)
                            """,
                    new MapSqlParameterSource()
                            .addValue("userId", valueOrZero(userId))
                            .addValue("employeeNo", employeeNo)
                            .addValue("loginType", loginType)
                            .addValue("ipAddress", currentIpAddress())
                            .addValue("userAgent", currentUserAgent())
                            .addValue("loginStatus", success ? 1 : 0)
                            .addValue("errorMessage", truncate(errorMessage))
            );
        } catch (RuntimeException ex) {
            log.warn("failed to record login log", ex);
        }
    }

    public void recordOperation(OperationLog operationLog, String content) {
        try {
            Long userId = UserContext.currentUserId();
            jdbcOperations.update("""
                            insert into sys_operation_log
                            (user_id, module_name, operation_type, biz_type, biz_id, operation_content, ip_address, create_by, update_by)
                            values
                            (:userId, :moduleName, :operationType, :bizType, 0, :operationContent, :ipAddress, :userId, :userId)
                            """,
                    new MapSqlParameterSource()
                            .addValue("userId", userId)
                            .addValue("moduleName", operationLog.moduleName())
                            .addValue("operationType", operationLog.operationType())
                            .addValue("bizType", operationLog.bizType())
                            .addValue("operationContent", truncate(content))
                            .addValue("ipAddress", currentIpAddress())
            );
        } catch (RuntimeException ex) {
            log.warn("failed to record operation log", ex);
        }
    }

    public void recordAudit(AuditLog auditLog, String beforeData, String afterData) {
        try {
            Long userId = UserContext.currentUserId();
            jdbcOperations.update("""
                            insert into sys_audit_log
                            (audit_type, biz_type, biz_id, before_data, after_data, operator_id, create_by, update_by)
                            values
                            (:auditType, :bizType, 0, :beforeData, :afterData, :operatorId, :operatorId, :operatorId)
                            """,
                    new MapSqlParameterSource()
                            .addValue("auditType", auditLog.auditType())
                            .addValue("bizType", auditLog.bizType())
                            .addValue("beforeData", truncate(beforeData))
                            .addValue("afterData", truncate(afterData))
                            .addValue("operatorId", userId)
            );
        } catch (RuntimeException ex) {
            log.warn("failed to record audit log", ex);
        }
    }

    private Long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }

    private String currentIpAddress() {
        HttpServletRequest request = currentRequest();
        if (request == null) {
            return null;
        }
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String currentUserAgent() {
        HttpServletRequest request = currentRequest();
        return request == null ? null : request.getHeader("User-Agent");
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > MAX_TEXT_LENGTH ? value.substring(0, MAX_TEXT_LENGTH) : value;
    }
}
