package com.xly.casecontroller.dto;

import java.time.LocalDateTime;

/**
 * 评论响应对象，包含创建人信息。
 */
public class CommentResponse {

    private Long id;
    private Long caseId;
    private String content;
    private Long createdBy;
    private String createdByName;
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
     * 获取用例 ID。
     */
    public Long getCaseId() {
        return caseId;
    }

    /**
     * 设置用例 ID。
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
}
