package com.flashpass.common.result;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 通用基础设施状态码。
 * <p>
 * 编码约定：
 * <ul>
 *     <li>0：成功</li>
 *     <li>4xxxx：客户端请求/权限/频控错误</li>
 *     <li>5xxxx：服务端内部/依赖异常</li>
 * </ul>
 */
@Getter
@RequiredArgsConstructor
public enum ResultCode implements ErrorCode {

    SUCCESS(0, "ok", HttpStatus.OK),

    // ===== 4xxxx 客户端错误 =====
    BAD_REQUEST(40000, "请求参数错误", HttpStatus.BAD_REQUEST),
    PARAM_VALIDATION_FAILED(40001, "参数校验失败", HttpStatus.BAD_REQUEST),
    PARAM_MISSING(40002, "缺少必要请求参数", HttpStatus.BAD_REQUEST),
    MESSAGE_NOT_READABLE(40003, "请求体格式错误", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(40100, "未登录或登录已过期", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(40300, "无权限访问", HttpStatus.FORBIDDEN),
    NOT_FOUND(40400, "资源不存在", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(40500, "不支持的请求方法", HttpStatus.METHOD_NOT_ALLOWED),
    CONFLICT(40900, "请求冲突，请勿重复操作", HttpStatus.CONFLICT),
    TOO_MANY_REQUESTS(42900, "请求过于频繁，请稍后再试", HttpStatus.TOO_MANY_REQUESTS),

    // ===== 5xxxx 服务端错误 =====
    INTERNAL_ERROR(50000, "系统繁忙，请稍后再试", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE(50300, "服务暂不可用，请稍后再试", HttpStatus.SERVICE_UNAVAILABLE);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
