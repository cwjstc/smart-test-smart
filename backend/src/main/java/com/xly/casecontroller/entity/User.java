package com.xly.casecontroller.entity;

import java.time.LocalDateTime;

/**
 * 员工实体，映射用户基础信息。
 */
public class User {

    private Long id;
    private String username;
    private String password;
    private String name;
    private String status;
    private LocalDateTime createdTime;

    /**
     * 获取用户 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置用户 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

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
     * 获取状态（启用/禁用）。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态（启用/禁用）。
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取创建时间。
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 设置创建时间。
     */
    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}
