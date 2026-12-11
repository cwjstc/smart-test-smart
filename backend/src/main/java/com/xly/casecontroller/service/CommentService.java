package com.xly.casecontroller.service;

import com.xly.casecontroller.dto.CommentCreateRequest;
import com.xly.casecontroller.dto.CommentResponse;

import java.util.List;

/**
 * 评论服务，提供用例评论管理能力。
 */
public interface CommentService {

    /**
     * 查询用例评论列表。
     */
    List<CommentResponse> listByCaseId(Long caseId);

    /**
     * 新增评论。
     */
    Long addComment(Long caseId, CommentCreateRequest request);
}
