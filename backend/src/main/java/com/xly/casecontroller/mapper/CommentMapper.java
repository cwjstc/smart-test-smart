package com.xly.casecontroller.mapper;

import com.xly.casecontroller.dto.CommentResponse;
import com.xly.casecontroller.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论 Mapper，负责用例评论数据访问。
 */
public interface CommentMapper {

    /**
     * 新增评论。
     */
    int insert(Comment comment);

    /**
     * 查询用例下的评论列表。
     */
    List<CommentResponse> selectByCaseId(@Param("caseId") Long caseId);

    /**
     * 删除用例下的评论。
     */
    int deleteByCaseId(@Param("caseId") Long caseId);

    /**
     * 批量删除用例评论。
     */
    int deleteByCaseIds(@Param("caseIds") List<Long> caseIds);
}
