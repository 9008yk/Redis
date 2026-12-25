package com.flashpass.common.result;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flashpass.common.trace.TraceIdContext;
import lombok.Getter;

import java.util.Objects;

/**
 * 统一 API 响应包装。
 *
 * @param <T> 响应数据载荷类型
 */
@Getter
public class Result<T> {

    /**
     * 业务状态码（0 表示成功，非 0 表示失败）。
     */
    private final int code;

    /**
     * 面向调用方的提示信息。
     */
    private final String message;

    /**
     * 响应数据载荷。
     */
    private final T data;

    /**
     * 请求链路追踪 ID（来自 MDC，便于报障定位日志）。
     */
    private final String traceId;

    /**
     * 响应生成时间戳（Unix 毫秒）。
     */
    private final long timestamp;

    private Result(int code, String message, T data, String traceId, long timestamp) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = traceId;
        this.timestamp = timestamp;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        return ok(ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return build(ResultCode.SUCCESS.getCode(), message, data);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        Objects.requireNonNull(errorCode, "errorCode must not be null");
        return build(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        Objects.requireNonNull(errorCode, "errorCode must not be null");
        String safeMessage = (message == null || message.isBlank()) ? errorCode.getMessage() : message;
        return build(errorCode.getCode(), safeMessage, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return build(code, message, null);
    }

    @JsonIgnore
    public boolean isSuccess() {
        return this.code == ResultCode.SUCCESS.getCode();
    }

    private static <T> Result<T> build(int code, String message, T data) {
        return new Result<>(code, message, data, TraceIdContext.get(), System.currentTimeMillis());
    }
}
