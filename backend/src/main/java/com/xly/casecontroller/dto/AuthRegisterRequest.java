package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求入参，承载账号、密码与展示姓名。
 */
public class AuthRegisterRequest {

    @NotBlank(message = "账号不能为空")
    @Size(min = 3, max = 64, message = "账号长度需为 3-64 位")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "账号只能包含字母、数字或下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需为 6-64 位")
    private String password;

    @Size(max = 64, message = "姓名长度不能超过 64 位")
    private String name;

    /**
     * 获取账号。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置账号。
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

    /**
     * 获取展示姓名。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置展示姓名。
     */
    public void setName(String name) {
        this.name = name;
    }
}
