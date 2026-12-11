package com.xly.casecontroller.dto;

import java.time.LocalDateTime;

/**
 * 用例响应对象，包含用例详情与人员名称。
 */
public class CaseResponse {

    private Long id;
    private String title;
    private String priority;
    private String type;
    private Long moduleId;
    private Long folderId;
    private Long ownerId;
    private String ownerName;
    private String precondition;
    private String steps;
    private String expectedResult;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdTime;
    private Long updatedBy;
    private String updatedByName;
    private LocalDateTime updatedTime;

    /**
     * 获取用例 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置用例 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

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
     * 获取负责人姓名。
     */
    public String getOwnerName() {
        return ownerName;
    }

    /**
     * 设置负责人姓名。
     */
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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

    /**
     * 获取创建人 ID。
     */
    public Long getCreatedBy() {
        return createdBy;
    }

    /**
     * 设置创建人 ID。
     */
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * 获取创建人姓名。
     */
    public String getCreatedByName() {
        return createdByName;
    }

    /**
     * 设置创建人姓名。
     */
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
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

    /**
     * 获取更新人 ID。
     */
    public Long getUpdatedBy() {
        return updatedBy;
    }

    /**
     * 设置更新人 ID。
     */
    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * 获取更新人姓名。
     */
    public String getUpdatedByName() {
        return updatedByName;
    }

    /**
     * 设置更新人姓名。
     */
    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    /**
     * 获取更新时间。
     */
    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    /**
     * 设置更新时间。
     */
    public void setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
    }
}
