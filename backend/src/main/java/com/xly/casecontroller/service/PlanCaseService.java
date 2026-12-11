package com.xly.casecontroller.service;

import com.xly.casecontroller.dto.PlanCaseAddRequest;
import com.xly.casecontroller.dto.PlanCaseResponse;
import com.xly.casecontroller.dto.PlanCaseUpdateRequest;

import java.util.List;

/**
 * 计划用例服务，负责计划与用例的关联与执行维护。
 */
public interface PlanCaseService {

    /**
     * 批量添加用例到计划。
     */
    void addCases(Long planId, PlanCaseAddRequest request);

    /**
     * 更新计划用例执行信息。
     */
    void updatePlanCase(Long planId, Long caseId, PlanCaseUpdateRequest request);

    /**
     * 查询计划下的用例执行列表。
     */
    List<PlanCaseResponse> listPlanCases(Long planId);

    /**
     * 从计划中移除用例。
     */
    void removeCases(Long planId, List<Long> caseIds);
}
