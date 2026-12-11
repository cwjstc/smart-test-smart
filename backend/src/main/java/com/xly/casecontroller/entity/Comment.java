package com.xly.casecontroller.entity;

import java.time.LocalDateTime;

/**
 * 评论实体，绑定测试用例的讨论内容。
 */
public class Comment {

    private Long id;
    private Long caseId;
    private String content;
    private Long createdBy;
    private LocalDateTime createdTime;

    /**
     * 获取评论 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置评论 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取关联用例 ID。
     */
    public Long getCaseId() {
        return caseId;
    }

    /**
     * 设置关联用例 ID。
     */
    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    /**
     * 获取评论内容。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置评论内容。
     */
    public void setContent(String content) {
        this.content = content;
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
