package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 重置密码请求入参。
 */
public class UserPasswordResetRequest {

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 64, message = "密码长度需在 6~64 之间")
    private String password;

    /**
     * 获取新密码。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 设置新密码。
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
