package com.a02.boot.framework.common.domain;

import com.a02.boot.framework.common.enums.BasicEnum;
import com.a02.boot.framework.common.enums.ResponseEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseContractTest {

    @Test
    void codeAloneCannotRecoverTheOriginal500() {
        ApiResponse<Void> error = ApiResponse.failed(ResponseEnum.INTERNAL_SERVER_ERROR);
        assertEquals(500, error.getCode());
        assertSame(ResponseEnum.FAILED, BasicEnum.fromValue(error.getCode(), ResponseEnum.class));
        assertNotEquals(ResponseEnum.FAILED.getMessage(), error.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = ResponseEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "SUCCESS")
    void failurePreservesTheSelectedCodeAndMessage(ResponseEnum reason) {
        ApiResponse<Void> result = ApiResponse.failed(reason);
        assertEquals(reason.getCode().intValue(), result.getCode());
        assertEquals(reason.getMessage(), result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void customMessageSurvivesEvenForAnUnknownCode() {
        assertNull(BasicEnum.fromValue(499, ResponseEnum.class));
        ApiResponse<Void> result = ApiResponse.failed(499, "请求已取消");
        assertEquals(499, result.getCode());
        assertEquals("请求已取消", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void shortcutsKeepTheirBusinessCodes() {
        assertEquals(401, ApiResponse.unauthorized().getCode());
        assertEquals(403, ApiResponse.forbidden().getCode());
        ApiResponse<Void> denied = ApiResponse.failed("只读模式");
        assertEquals(403, denied.getCode());
        assertEquals("只读模式", denied.getMessage());
    }

    @Test
    void successKeepsPayloadAndMillisecondTimestamp() {
        long start = System.currentTimeMillis();
        ApiResponse<String> result = ApiResponse.success("ok");
        long end = System.currentTimeMillis();
        assertEquals(200, result.getCode());
        assertEquals("ok", result.getData());
        assertTrue(result.getTimestamp() >= start && result.getTimestamp() <= end);
        assertNull(ApiResponse.success().getData());
    }
}
