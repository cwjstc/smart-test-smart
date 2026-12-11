package com.xly.casecontroller.mapper;

import com.xly.casecontroller.dto.CaseResponse;
import com.xly.casecontroller.entity.Case;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用例 Mapper，负责用例数据访问。
 */
public interface CaseMapper {

    /**
     * 新增用例记录。
     */
    int insert(Case entity);

    /**
     * 更新用例记录。
     */
    int update(Case entity);

    /**
     * 根据 ID 删除用例。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 批量删除用例。
     */
    int deleteByIds(@Param("ids") List<Long> ids);

    /**
     * 批量移动用例到目标模块。
     */
    int moveModule(@Param("ids") List<Long> ids, @Param("moduleId") Long moduleId);

    /**
     * Batch move cases to target folder.
     */
    int moveFolder(@Param("ids") List<Long> ids, @Param("folderId") Long folderId);

    /**
     * 根据 ID 查询用例详情。
     */
    CaseResponse selectById(@Param("id") Long id);

    /**
     * 分页查询用例列表，支持条件筛选。
     */
    List<CaseResponse> selectPage(@Param("offset") int offset,
                                  @Param("size") int size,
                                  @Param("keyword") String keyword,
                                  @Param("priority") String priority,
                                  @Param("type") String type,
                                  @Param("ownerId") Long ownerId,
                                  @Param("moduleId") Long moduleId,
                                  @Param("folderId") Long folderId);

    /**
     * 统计筛选条件下的用例总数。
     */
    long count(@Param("keyword") String keyword,
               @Param("priority") String priority,
               @Param("type") String type,
               @Param("ownerId") Long ownerId,
               @Param("moduleId") Long moduleId,
               @Param("folderId") Long folderId);

    /**
     * 统计目录下用例数量，用于删除校验。
     */
    int countByFolderId(@Param("folderId") Long folderId);

    /**
     * 判断用例是否存在。
     */
    int existsById(@Param("id") Long id);

    /**
     * 统计同目录下相同标题的用例数量。
     */
    int countByTitleAndFolder(@Param("title") String title, @Param("folderId") Long folderId);
}
