package com.flashpass.common.exception;

import com.flashpass.common.result.ErrorCode;
import com.flashpass.common.result.Result;
import com.flashpass.common.result.ResultCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器。
 * <p>
 * 统一将业务异常、参数校验异常、HTTP 异常与未预期系统异常转换为
 * 语义化 HTTP 状态码 + {@link Result} JSON 响应体。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：4xx 仅记录 WARN 摘要（防高并发业务拒绝刷屏堆栈）；5xx 记录完整 ERROR 堆栈。
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBizException(BizException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        if (errorCode.getHttpStatus().is5xxServerError()) {
            log.error("Business server error: code={}, message={}", errorCode.getCode(), ex.getMessage(), ex);
        } else {
            log.warn("Business exception: code={}, message={}", errorCode.getCode(), ex.getMessage());
        }
        return buildResponse(errorCode, ex.getMessage());
    }

    /**
     * 请求体/表单对象校验与绑定异常（同时覆盖 MethodArgumentNotValidException 与 BindException）。
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException ex) {
        String message = extractBindErrorMessage(ex);
        log.warn("Parameter binding/validation failed: {}", message);
        return buildResponse(ResultCode.PARAM_VALIDATION_FAILED, message);
    }

    /**
     * Spring Boot 3.2+ 控制器方法参数校验异常（如 @RequestParam/@PathVariable 上的约束注解）。
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Result<Void>> handleHandlerMethodValidation(HandlerMethodValidationException ex) {
        String message = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(msg -> msg != null && !msg.isBlank())
                .findFirst()
                .orElse(ResultCode.PARAM_VALIDATION_FAILED.getMessage());
        log.warn("Handler method validation failed: {}", message);
        return buildResponse(ResultCode.PARAM_VALIDATION_FAILED, message);
    }

    /**
     * Service 层等处的 Jakarta 参数校验异常。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .filter(msg -> msg != null && !msg.isBlank())
                .findFirst()
                .orElse(ResultCode.PARAM_VALIDATION_FAILED.getMessage());
        log.warn("Constraint violation: {}", message);
        return buildResponse(ResultCode.PARAM_VALIDATION_FAILED, message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result<Void>> handleMissingParameter(MissingServletRequestParameterException ex) {
        String message = "缺少必要参数: " + ex.getParameterName();
        log.warn("Missing request parameter: {}", ex.getParameterName());
        return buildResponse(ResultCode.PARAM_MISSING, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "参数类型错误: " + ex.getName();
        log.warn("Parameter type mismatch: name={}, value={}", ex.getName(), ex.getValue());
        return buildResponse(ResultCode.BAD_REQUEST, message);
    }

    /**
     * JSON 格式错误、枚举值无法解析等：避免向前端暴露 Jackson 内部类名与字段解析细节。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("HTTP message not readable: {}", ex.getMessage());
        return buildResponse(ResultCode.MESSAGE_NOT_READABLE, ResultCode.MESSAGE_NOT_READABLE.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        String message = "不支持的请求方法: " + ex.getMethod();
        log.warn("HTTP method not supported: {}", ex.getMethod());
        return buildResponse(ResultCode.METHOD_NOT_ALLOWED, message);
    }

    /**
     * Spring Boot 3.2+ 未知路径/静态资源异常：仅记录 DEBUG，避免 /favicon.ico 或扫描请求污染告警日志。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        log.debug("Resource not found: {}", ex.getResourcePath());
        return buildResponse(ResultCode.NOT_FOUND, ResultCode.NOT_FOUND.getMessage());
    }

    /**
     * 兜底未预期系统异常：完整记录堆栈供通过 traceId 排查，对外仅返回安全提示。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnexpectedException(Exception ex) {
        log.error("Unhandled exception", ex);
        return buildResponse(ResultCode.INTERNAL_ERROR, ResultCode.INTERNAL_ERROR.getMessage());
    }

    private String extractBindErrorMessage(BindException ex) {
        FieldError fieldError = ex.getFieldError();
        if (fieldError != null) {
            String detail = fieldError.getDefaultMessage();
            return (detail == null || detail.isBlank())
                    ? fieldError.getField() + " 参数不合法"
                    : fieldError.getField() + ": " + detail;
        }
        ObjectError globalError = ex.getGlobalError();
        if (globalError != null && globalError.getDefaultMessage() != null && !globalError.getDefaultMessage().isBlank()) {
            return globalError.getDefaultMessage();
        }
        return ResultCode.PARAM_VALIDATION_FAILED.getMessage();
    }

    private ResponseEntity<Result<Void>> buildResponse(ErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(Result.fail(errorCode, message));
    }
}
