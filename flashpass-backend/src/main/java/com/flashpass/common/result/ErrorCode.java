package com.flashpass.common.result;

import org.springframework.http.HttpStatus;

/**
 * 统一错误码契约。
 * <p>
 * 通用基础设施错误码定义在 {@link ResultCode} 中；
 * 后续各业务模块可定义自己的枚举实现该接口，避免单个枚举无限膨胀。
 */
public interface ErrorCode {

    /**
     * 业务状态码（0 表示成功，非 0 表示失败）。
     */
    int getCode();

    /**
     * 面向调用方的安全提示文案，不包含内部堆栈或敏感信息。
     */
    String getMessage();

    /**
     * 对应的 HTTP 语义状态码。
     */
    default HttpStatus getHttpStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
