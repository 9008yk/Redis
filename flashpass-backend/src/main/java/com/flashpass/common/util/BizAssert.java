package com.flashpass.common.util;

import com.flashpass.common.exception.BizException;
import com.flashpass.common.result.ErrorCode;

import java.util.Collection;

/**
 * 轻量级业务前置断言工具。
 * <p>
 * 断言失败时统一抛出 {@link BizException}，减少 Service 层重复的 {@code if (...) throw} 样板代码。
 */
public final class BizAssert {

    private BizAssert() {
    }

    public static void isTrue(boolean expression, ErrorCode errorCode) {
        if (!expression) {
            throw new BizException(errorCode);
        }
    }

    public static void isTrue(boolean expression, ErrorCode errorCode, String message) {
        if (!expression) {
            throw new BizException(errorCode, message);
        }
    }

    public static void isFalse(boolean expression, ErrorCode errorCode) {
        isTrue(!expression, errorCode);
    }

    public static void isFalse(boolean expression, ErrorCode errorCode, String message) {
        isTrue(!expression, errorCode, message);
    }

    public static <T> T notNull(T value, ErrorCode errorCode) {
        if (value == null) {
            throw new BizException(errorCode);
        }
        return value;
    }

    public static <T> T notNull(T value, ErrorCode errorCode, String message) {
        if (value == null) {
            throw new BizException(errorCode, message);
        }
        return value;
    }

    public static String notBlank(String value, ErrorCode errorCode) {
        if (value == null || value.isBlank()) {
            throw new BizException(errorCode);
        }
        return value;
    }

    public static String notBlank(String value, ErrorCode errorCode, String message) {
        if (value == null || value.isBlank()) {
            throw new BizException(errorCode, message);
        }
        return value;
    }

    public static <T extends Collection<?>> T notEmpty(T collection, ErrorCode errorCode) {
        if (collection == null || collection.isEmpty()) {
            throw new BizException(errorCode);
        }
        return collection;
    }

    public static <T extends Collection<?>> T notEmpty(T collection, ErrorCode errorCode, String message) {
        if (collection == null || collection.isEmpty()) {
            throw new BizException(errorCode, message);
        }
        return collection;
    }
}
