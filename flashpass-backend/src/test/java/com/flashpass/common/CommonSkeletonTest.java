package com.flashpass.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashpass.common.config.JacksonConfig;
import com.flashpass.common.exception.BizException;
import com.flashpass.common.exception.GlobalExceptionHandler;
import com.flashpass.common.result.Result;
import com.flashpass.common.result.ResultCode;
import com.flashpass.common.trace.TraceIdContext;
import com.flashpass.common.trace.TraceIdFilter;
import com.flashpass.common.util.BizAssert;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 0.4 基础骨架自测（不依赖外部 MySQL / Redis）。
 */
class CommonSkeletonTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        new JacksonConfig().jacksonCustomizer().customize(builder);
        ObjectMapper objectMapper = builder.build();

        this.mockMvc = MockMvcBuilders.standaloneSetup(new SampleController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .addFilters(new TraceIdFilter())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void okResponseIncludesTraceIdAndFormattedLocalDateTime() throws Exception {
        mockMvc.perform(get("/_test/ok"))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceIdContext.TRACE_ID_HEADER, matchesPattern("^[a-f0-9]{32}$")))
                .andExpect(jsonPath("$.code").value(ResultCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.message").value(ResultCode.SUCCESS.getMessage()))
                .andExpect(jsonPath("$.traceId").value(matchesPattern("^[a-f0-9]{32}$")))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.success").doesNotExist())
                .andExpect(jsonPath("$.data").value("2026-12-25 17:30:00"));

        assertThat(TraceIdContext.get()).isNull();
    }

    @Test
    void incomingValidTraceIdIsPropagatedAndMaliciousHeaderIsReplaced() throws Exception {
        String customTraceId = "req-trace_123456";
        mockMvc.perform(get("/_test/ok").header(TraceIdContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceIdContext.TRACE_ID_HEADER, customTraceId))
                .andExpect(jsonPath("$.traceId").value(customTraceId));

        mockMvc.perform(get("/_test/ok").header(TraceIdContext.TRACE_ID_HEADER, "bad\r\nforged-log"))
                .andExpect(status().isOk())
                .andExpect(header().string(TraceIdContext.TRACE_ID_HEADER, matchesPattern("^[a-f0-9]{32}$")))
                .andExpect(jsonPath("$.traceId").value(matchesPattern("^[a-f0-9]{32}$")));

        assertThat(TraceIdContext.get()).isNull();
    }

    @Test
    void bizExceptionMapsToSemanticHttpStatus() throws Exception {
        mockMvc.perform(get("/_test/biz-error"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(ResultCode.CONFLICT.getCode()))
                .andExpect(jsonPath("$.message").value("请勿重复操作"))
                .andExpect(jsonPath("$.data").value(nullValue()));

        assertThat(TraceIdContext.get()).isNull();
    }

    @Test
    void validationFailureReturnsParamValidationCode() throws Exception {
        mockMvc.perform(post("/_test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ResultCode.PARAM_VALIDATION_FAILED.getCode()))
                .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    void unexpectedExceptionHidesInternalMessage() throws Exception {
        mockMvc.perform(get("/_test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(ResultCode.INTERNAL_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(ResultCode.INTERNAL_ERROR.getMessage()))
                .andExpect(jsonPath("$.traceId").isString());

        assertThat(TraceIdContext.get()).isNull();
    }

    @Test
    void bizAssertThrowsExpectedBizException() {
        assertThatThrownBy(() -> BizAssert.notBlank("  ", ResultCode.BAD_REQUEST, "名称不能为空"))
                .isInstanceOf(BizException.class)
                .hasMessage("名称不能为空");
    }

    @RestController
    @RequestMapping("/_test")
    static class SampleController {

        @GetMapping("/ok")
        Result<LocalDateTime> ok() {
            return Result.ok(LocalDateTime.of(2026, 12, 25, 17, 30, 0));
        }

        @GetMapping("/biz-error")
        Result<Void> bizError() {
            throw new BizException(ResultCode.CONFLICT, "请勿重复操作");
        }

        @PostMapping("/validate")
        Result<String> validate(@Valid @RequestBody SampleRequest request) {
            return Result.ok(request.name());
        }

        @GetMapping("/unexpected")
        Result<Void> unexpected() {
            throw new IllegalStateException("internal database detail");
        }
    }

    record SampleRequest(@NotBlank(message = "不能为空") String name) {
    }
}
