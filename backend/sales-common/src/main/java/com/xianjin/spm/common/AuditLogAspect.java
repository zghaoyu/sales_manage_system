package com.xianjin.spm.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * 统一操作日志和审计日志切面。
 */
@Aspect
public class AuditLogAspect {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final AuditLogRecorder recorder;

    public AuditLogAspect(AuditLogRecorder recorder) {
        this.recorder = recorder;
    }

    @Around("@annotation(operationLog)")
    public Object recordOperation(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            recorder.recordOperation(operationLog, operationLog.content() + " success");
            return result;
        } catch (Throwable ex) {
            recorder.recordOperation(operationLog, operationLog.content() + " failed: " + ex.getMessage());
            throw ex;
        }
    }

    @Around("@annotation(auditLog)")
    public Object recordAudit(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        String beforeData = writeJson(joinPoint.getArgs());
        Object result = joinPoint.proceed();
        recorder.recordAudit(auditLog, beforeData, writeJson(result));
        return result;
    }

    private String writeJson(Object value) {
        try {
            if (value instanceof Object[] values) {
                return OBJECT_MAPPER.writeValueAsString(Arrays.asList(values));
            }
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (Exception ignored) {
            return String.valueOf(value);
        }
    }
}
