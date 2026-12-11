package com.xly.casecontroller.mapper;

import com.xly.casecontroller.dto.TestPlanResponse;
import com.xly.casecontroller.entity.TestPlan;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 测试计划 Mapper，负责计划数据访问。
 */
public interface TestPlanMapper {

    /**
     * 新增测试计划。
     */
    int insert(TestPlan plan);

    /**
     * 更新测试计划。
     */
    int update(TestPlan plan);

    /**
     * 删除测试计划。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 查询测试计划详情。
     */
    TestPlanResponse selectById(@Param("id") Long id);

    /**
     * 分页查询测试计划列表。
     */
    List<TestPlanResponse> selectPage(@Param("offset") int offset,
                                      @Param("size") int size,
                                      @Param("status") String status);

    /**
     * 统计测试计划总数。
     */
    long count(@Param("status") String status);
}
