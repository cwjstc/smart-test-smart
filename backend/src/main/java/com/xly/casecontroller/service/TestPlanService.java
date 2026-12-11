package com.xly.casecontroller.service;

import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.dto.PlanStatsResponse;
import com.xly.casecontroller.dto.TestPlanCreateRequest;
import com.xly.casecontroller.dto.TestPlanResponse;
import com.xly.casecontroller.dto.TestPlanUpdateRequest;

/**
 * 测试计划服务，提供计划 CRUD 与统计能力。
 */
public interface TestPlanService {

    /**
     * 分页查询测试计划列表。
     */
    PageResponse<TestPlanResponse> listPlans(int page, int size, String status);

    /**
     * 获取测试计划详情。
     */
    TestPlanResponse getPlanById(Long id);

    /**
     * 新增测试计划。
     */
    Long createPlan(TestPlanCreateRequest request);

    /**
     * 更新测试计划。
     */
    void updatePlan(Long id, TestPlanUpdateRequest request);

    /**
     * 删除测试计划。
     */
    void deletePlan(Long id);

    /**
     * 查询测试计划统计数据。
     */
    PlanStatsResponse getPlanStats(Long planId);
}
