package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 员工状态更新请求入参。
 */
public class UserStatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    private String status;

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
