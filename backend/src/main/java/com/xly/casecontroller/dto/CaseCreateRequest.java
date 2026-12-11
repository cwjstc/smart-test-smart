package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新建用例请求入参，承载用例基础字段。
 */
public class CaseCreateRequest {

    @NotBlank(message = "用例标题不能为空")
    @Size(max = 255, message = "用例标题长度不能超过 255")
    private String title;

    private String priority;
    private String type;
    private Long moduleId;
    private Long folderId;
    private Long ownerId;
    private String precondition;
    private String steps;
    private String expectedResult;

    /**
     * 获取用例标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置用例标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 获取优先级。
     */
    public String getPriority() {
        return priority;
    }

    /**
     * 设置优先级。
     */
    public void setPriority(String priority) {
        this.priority = priority;
    }

    /**
     * 获取用例类型。
     */
    public String getType() {
        return type;
    }

    /**
     * 设置用例类型。
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 获取模块 ID。
     */
    public Long getModuleId() {
        return moduleId;
    }

    /**
     * 设置模块 ID。
     */
    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    /**
     * 获取目录 ID。
     */
    public Long getFolderId() {
        return folderId;
    }

    /**
     * 设置目录 ID。
     */
    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    /**
     * 获取负责人 ID。
     */
    public Long getOwnerId() {
        return ownerId;
    }

    /**
     * 设置负责人 ID。
     */
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * 获取前置条件。
     */
    public String getPrecondition() {
        return precondition;
    }

    /**
     * 设置前置条件。
     */
    public void setPrecondition(String precondition) {
        this.precondition = precondition;
    }

    /**
     * 获取测试步骤。
     */
    public String getSteps() {
        return steps;
    }

    /**
     * 设置测试步骤。
     */
    public void setSteps(String steps) {
        this.steps = steps;
    }

    /**
     * 获取预期结果。
     */
    public String getExpectedResult() {
        return expectedResult;
    }

    /**
     * 设置预期结果。
     */
    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }
}
