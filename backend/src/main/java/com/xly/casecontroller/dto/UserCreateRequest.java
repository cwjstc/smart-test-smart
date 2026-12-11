package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新增员工请求入参。
 */
public class UserCreateRequest {

    @NotBlank(message = "登录账号不能为空")
    @Size(max = 64, message = "登录账号长度不能超过 64")
    private String username;

    @NotBlank(message = "登录密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需在 6~64 之间")
    private String password;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 64, message = "姓名长度不能超过 64")
    private String name;

    private String status;

    /**
     * 获取登录账号。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置登录账号。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取登录密码。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置登录密码。
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * 获取姓名。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置姓名。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取状态（ENABLED/DISABLED）。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态（ENABLED/DISABLED）。
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
