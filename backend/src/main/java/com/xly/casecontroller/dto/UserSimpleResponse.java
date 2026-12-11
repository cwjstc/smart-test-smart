package com.xly.casecontroller.dto;

/**
 * 用户下拉选择的简化响应对象。
 */
public class UserSimpleResponse {

    private Long id;
    private String name;

    /**
     * 默认构造用于序列化。
     */
    public UserSimpleResponse() {
    }

    /**
     * 构造简化响应。
     */
    public UserSimpleResponse(Long id, String name) {
        this.id = id;
        this.name = name;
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
