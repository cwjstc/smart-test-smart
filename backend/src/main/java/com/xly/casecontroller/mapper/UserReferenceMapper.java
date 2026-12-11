package com.xly.casecontroller.mapper;

import org.apache.ibatis.annotations.Param;

/**
 * 用户引用检查 Mapper，用于判断用户是否被业务数据引用。
 */
public interface UserReferenceMapper {

    /**
     * 统计用户在用例表中的引用数量。
     */
    long countCaseReferences(@Param("userId") Long userId);

    /**
     * 统计用户在评论表中的引用数量。
     */
    long countCommentReferences(@Param("userId") Long userId);

    /**
     * 统计用户在计划表中的引用数量。
     */
    long countPlanReferences(@Param("userId") Long userId);

    /**
     * 统计用户在计划用例表中的引用数量。
     */
    long countPlanCaseReferences(@Param("userId") Long userId);
}
