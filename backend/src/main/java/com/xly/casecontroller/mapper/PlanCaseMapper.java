package com.xly.casecontroller.mapper;

import com.xly.casecontroller.dto.PlanCaseResponse;
import com.xly.casecontroller.dto.PlanStatusCount;
import com.xly.casecontroller.entity.PlanCase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 计划用例关联 Mapper，负责执行信息维护。
 */
public interface PlanCaseMapper {

    /**
     * 批量新增计划用例关联。
     */
    int insertBatch(@Param("items") List<PlanCase> items);

    /**
     * 更新执行人或执行状态。
     */
    int update(@Param("planId") Long planId,
               @Param("caseId") Long caseId,
               @Param("executorId") Long executorId,
               @Param("executeStatus") String executeStatus);

    /**
     * 查询计划下用例执行情况。
     */
    List<PlanCaseResponse> selectByPlanId(@Param("planId") Long planId);

    /**
     * 删除计划下全部关联，用于计划删除时清理。
     */
    int deleteByPlanId(@Param("planId") Long planId);

    /**
     * 根据用例批量清理关联，用于用例删除时保持一致性。
     */
    int deleteByCaseIds(@Param("caseIds") List<Long> caseIds);

    /**
     * 从计划中批量移除用例。
     */
    int deleteByPlanAndCaseIds(@Param("planId") Long planId, @Param("caseIds") List<Long> caseIds);

    /**
     * 统计计划用例执行状态分布。
     */
    List<PlanStatusCount> selectStatusStats(@Param("planId") Long planId);
}
