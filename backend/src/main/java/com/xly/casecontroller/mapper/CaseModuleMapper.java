package com.xly.casecontroller.mapper;

import com.xly.casecontroller.entity.CaseModule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用例目录 Mapper，负责目录数据访问。
 */
public interface CaseModuleMapper {

    /**
     * 新增目录。
     */
    int insert(CaseModule module);

    /**
     * 更新目录。
     */
    int update(CaseModule module);

    /**
     * 删除目录。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 查询全部目录列表，用于构建树。
     */
    List<CaseModule> selectAll();

    /**
     * 统计子目录数量，用于删除校验。
     */
    int countByParentId(@Param("parentId") Long parentId);
}
