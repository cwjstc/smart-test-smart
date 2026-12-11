package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求入参，承载账号密码。
 */
public class AuthLoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 获取用户名。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置用户名。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取密码。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置密码。
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
