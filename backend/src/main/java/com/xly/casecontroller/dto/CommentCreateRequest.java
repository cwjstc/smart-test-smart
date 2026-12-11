package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 新增评论请求入参。
 */
public class CommentCreateRequest {

    @NotBlank(message = "评论内容不能为空")
    private String content;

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
}
