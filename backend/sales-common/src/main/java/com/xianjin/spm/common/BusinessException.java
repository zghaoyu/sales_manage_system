package com.xianjin.spm.common;

/**
 * 业务异常基类。
 *
 * <p>WHY: Controller 和 Service 抛出该异常后，会被 {@link GlobalExceptionHandler}
 * 转成统一 JSON 响应，调用方不需要解析 Java 异常栈。</p>
 */
public class BusinessException extends RuntimeException {
    private final int code;

    /**
     * 创建一个可返回给接口调用方的业务异常。
     *
     * @param code 业务错误码
     * @param message 错误说明
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 获取业务错误码。
     *
     * @return 业务错误码
     */
    public int getCode() {
        return code;
    }
}
