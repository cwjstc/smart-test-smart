package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.context.UserContext;
import com.xly.casecontroller.dto.CommentCreateRequest;
import com.xly.casecontroller.dto.CommentResponse;
import com.xly.casecontroller.entity.Comment;
import com.xly.casecontroller.mapper.CaseMapper;
import com.xly.casecontroller.mapper.CommentMapper;
import com.xly.casecontroller.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论服务实现，处理评论新增与查询。
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final CaseMapper caseMapper;

    /**
     * 构造服务并注入 Mapper。
     */
    public CommentServiceImpl(CommentMapper commentMapper, CaseMapper caseMapper) {
        this.commentMapper = commentMapper;
        this.caseMapper = caseMapper;
    }

    /**
     * 查询用例评论列表。
     */
    @Override
    public List<CommentResponse> listByCaseId(Long caseId) {
        return commentMapper.selectByCaseId(caseId);
    }

    /**
     * 新增评论，并校验用例存在性。
     */
    @Override
    @Transactional
    public Long addComment(Long caseId, CommentCreateRequest request) {
        int exists = caseMapper.existsById(caseId);
        if (exists == 0) {
            return null;
        }
        Comment entity = new Comment();
        entity.setCaseId(caseId);
        entity.setContent(request.getContent());
        entity.setCreatedBy(UserContext.getUserId());
        entity.setCreatedTime(LocalDateTime.now());
        commentMapper.insert(entity);
        return entity.getId();
    }
}
