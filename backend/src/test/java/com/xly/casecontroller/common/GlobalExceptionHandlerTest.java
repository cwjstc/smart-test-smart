package com.xly.casecontroller.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 全局异常处理单元测试，验证业务异常与未知异常的状态码和返回体。
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusiness_shouldReturn200WithMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBusiness(new IllegalStateException("禁止删除当前登录用户"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(-1);
        assertThat(response.getBody().getMessage()).isEqualTo("禁止删除当前登录用户");
    }

    @Test
    void handleBadRequest_shouldReturnUnifiedMessage() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleBadRequest(new IllegalArgumentException("bad"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getMessage()).isEqualTo("请求参数格式错误");
    }

    @Test
    void handleUnexpected_shouldReturn500WithoutLeakingDetail() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleUnexpected(new RuntimeException("database exploded"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(-1);
        assertThat(response.getBody().getMessage()).isEqualTo("服务器内部错误");
    }
}
