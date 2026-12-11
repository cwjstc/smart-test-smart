package com.xly.casecontroller.dto;

/**
 * 修改员工请求入参（不包含密码）。
 */
public class UserUpdateRequest {

    private String name;
    private String status;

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
