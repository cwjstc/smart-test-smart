package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.dto.AuthLoginRequest;
import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.dto.AuthRegisterRequest;
import com.xly.casecontroller.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录控制器，提供基础登录接口。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * 构造控制器并注入认证服务。
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 登录接口，校验账号密码并返回 token。
     */
    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        AuthLoginResponse response = authService.login(request.getUsername(), request.getPassword());
        if (response == null) {
            return ApiResponse.error("用户名或密码错误");
        }
        return ApiResponse.success(response);
    }

    /**
     * 自助注册接口，注册成功后直接返回 token。
     */
    @PostMapping("/register")
    public ApiResponse<AuthLoginResponse> register(@Valid @RequestBody AuthRegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }
}
