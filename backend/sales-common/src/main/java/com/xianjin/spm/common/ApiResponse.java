package com.xianjin.spm.common;

/**
 * 所有后端接口的统一响应体。
 *
 * <p>WHY: 前端、网关日志和接口测试都依赖同一套响应结构，避免各微服务各自定义
 * code/message/data/traceId 的格式。</p>
 *
 * @param code 业务响应码，0 表示成功
 * @param message 面向调用方的简短结果说明
 * @param data 接口返回数据
 * @param traceId 请求链路追踪 ID
 * @param <T> data 的实际类型
 */
public record ApiResponse<T>(int code, String message, T data, String traceId) {
    /**
     * 构造成功响应，并自动带上当前请求的 traceId。
     *
     * @param data 接口返回数据
     * @param <T> data 的实际类型
     * @return 统一成功响应
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "success", data, TraceIdContext.getTraceId());
    }

    /**
     * 构造失败响应，并自动带上当前请求的 traceId。
     *
     * @param code 业务错误码
     * @param message 错误说明
     * @param <T> data 的实际类型
     * @return 统一失败响应
     */
    public static <T> ApiResponse<T> failure(int code, String message) {
        return new ApiResponse<>(code, message, null, TraceIdContext.getTraceId());
    }
}
