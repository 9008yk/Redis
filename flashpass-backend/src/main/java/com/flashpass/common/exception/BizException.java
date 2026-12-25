package com.flashpass.common.exception;

import com.flashpass.common.result.ErrorCode;
import lombok.Getter;

import java.util.Objects;

/**
 * 业务异常基类。
 * <p>
 * 继承 {@link RuntimeException}，便于：
 * <ul>
 *     <li>业务层直接抛出，无需在方法签名上层层声明 {@code throws}</li>
 *     <li>触发 Spring 默认事务回滚规则</li>
 *     <li>配合全局异常处理器统一转换为 HTTP 状态码 + {@code Result} 响应体</li>
 * </ul>
 */
@Getter
public class BizException extends RuntimeException {

    /**
     * 对应的错误码契约（携带业务码、默认安全文案与 HTTP 语义状态码）。
     */
    private final ErrorCode errorCode;

    public BizException(ErrorCode errorCode) {
        this(errorCode, null, null);
    }

    public BizException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public BizException(ErrorCode errorCode, Throwable cause) {
        this(errorCode, null, cause);
    }

    public BizException(ErrorCode errorCode, String message, Throwable cause) {
        super(resolveMessage(errorCode, message), cause);
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    private static String resolveMessage(ErrorCode errorCode, String message) {
        Objects.requireNonNull(errorCode, "errorCode must not be null");
        return (message == null || message.isBlank()) ? errorCode.getMessage() : message;
    }
}
