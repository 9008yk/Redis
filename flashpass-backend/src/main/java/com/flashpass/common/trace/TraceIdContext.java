package com.flashpass.common.trace;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * TraceId 常量与 MDC 上下文工具。
 */
public final class TraceIdContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String TRACE_ID_MDC_KEY = "traceId";

    /**
     * 仅允许 8~64 位字母、数字、下划线或连字符，防止 CRLF 日志注入与超大请求头。
     */
    private static final Pattern VALID_TRACE_ID = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    private TraceIdContext() {
    }

    public static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String resolveOrGenerate(String incomingTraceId) {
        if (incomingTraceId == null) {
            return generate();
        }
        String candidate = incomingTraceId.trim();
        return VALID_TRACE_ID.matcher(candidate).matches() ? candidate : generate();
    }

    public static String get() {
        return MDC.get(TRACE_ID_MDC_KEY);
    }

    public static void set(String traceId) {
        MDC.put(TRACE_ID_MDC_KEY, traceId);
    }

    /**
     * 仅移除当前键，避免误清其他 MDC 上下文。
     */
    public static void clear() {
        MDC.remove(TRACE_ID_MDC_KEY);
    }
}
