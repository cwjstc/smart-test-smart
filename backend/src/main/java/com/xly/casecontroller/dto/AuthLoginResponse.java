package com.xly.casecontroller.dto;

/**
 * 登录响应出参，包含 token 与用户基础信息。
 */
public class AuthLoginResponse {

    private String token;
    private Long id;
    private String name;

    /**
     * 默认构造用于序列化。
     */
    public AuthLoginResponse() {
    }

    /**
     * 构造响应对象，返回 token 与用户信息。
     */
    public AuthLoginResponse(String token, Long id, String name) {
        this.token = token;
        this.id = id;
        this.name = name;
    }

    /**
     * 获取 token。
     */
    public String getToken() {
        return token;
    }

    /**
     * 设置 token。
     */
    public void setToken(String token) {
        this.token = token;
    }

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
}
