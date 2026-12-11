package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.dto.CommentCreateRequest;
import com.xly.casecontroller.dto.CommentResponse;
import com.xly.casecontroller.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器，仅用于用例详情下的评论管理。
 */
@RestController
@RequestMapping("/api/cases/{caseId}/comments")
public class CommentController {

    private final CommentService commentService;

    /**
     * 构造控制器并注入评论服务。
     */
    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 查询用例评论列表。
     */
    @GetMapping
    public ApiResponse<List<CommentResponse>> listComments(@PathVariable Long caseId) {
        return ApiResponse.success(commentService.listByCaseId(caseId));
    }

    /**
     * 新增用例评论。
     */
    @PostMapping
    public ApiResponse<Long> addComment(@PathVariable Long caseId, @Valid @RequestBody CommentCreateRequest request) {
        Long id = commentService.addComment(caseId, request);
        if (id == null) {
            return ApiResponse.error("用例不存在");
        }
        return ApiResponse.success(id);
    }
}
