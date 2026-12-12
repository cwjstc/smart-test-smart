package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.GlobalExceptionHandler;
import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 登录控制器 MockMvc 测试，验证 HTTP 层入参与统一返回结构。
 */
class AuthControllerTest {

    private MockMvc mockMvc;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_shouldReturnToken_whenCredentialsValid() throws Exception {
        when(authService.login("zyd", "123456"))
                .thenReturn(new AuthLoginResponse("token-1", 1L, "ZYD"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"zyd\",\"password\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").value("token-1"))
                .andExpect(jsonPath("$.data.name").value("ZYD"));
    }

    @Test
    void login_shouldReturnBusinessError_whenCredentialsInvalid() throws Exception {
        when(authService.login("zyd", "bad")).thenReturn(null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"zyd\",\"password\":\"bad\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));
    }

    @Test
    void register_shouldReturnToken_whenRequestValid() throws Exception {
        when(authService.register(any()))
                .thenReturn(new AuthLoginResponse("token-2", 2L, "新用户"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"new_user\",\"password\":\"secret123\",\"name\":\"新用户\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").value("token-2"))
                .andExpect(jsonPath("$.data.name").value("新用户"));
    }

    @Test
    void register_shouldReturnBusinessError_whenUsernameExists() throws Exception {
        when(authService.register(any()))
                .thenThrow(new IllegalArgumentException("账号已存在，请直接登录"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"zyd\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.message").value("账号已存在，请直接登录"));
    }
}
