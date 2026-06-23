package com.xianjin.spm.common;

/**
 * 当前请求线程内的 traceId 上下文。
 *
 * <p>WHY: Controller、异常处理器和统一响应构造器需要在不同调用层拿到同一个
 * traceId，因此这里用 ThreadLocal 保存当前请求的 traceId。</p>
 */
public final class TraceIdContext {
    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();

    private TraceIdContext() {
    }

    /**
     * 获取当前请求的 traceId。
     *
     * @return 当前请求 traceId；如果当前线程没有请求上下文则返回空字符串
     */
    public static String getTraceId() {
        String traceId = TRACE_ID.get();
        return traceId == null ? "" : traceId;
    }

    static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }

    static void clear() {
        TRACE_ID.remove();
    }
}
