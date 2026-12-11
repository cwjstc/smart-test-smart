package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.dto.PlanCaseAddRequest;
import com.xly.casecontroller.dto.PlanCaseResponse;
import com.xly.casecontroller.dto.PlanCaseRemoveRequest;
import com.xly.casecontroller.dto.PlanCaseUpdateRequest;
import com.xly.casecontroller.service.PlanCaseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 计划用例控制器，维护计划下用例关联与执行状态。
 */
@RestController
@RequestMapping("/api/plans/{planId}/cases")
public class PlanCaseController {

    private final PlanCaseService planCaseService;

    /**
     * 构造控制器并注入计划用例服务。
     */
    public PlanCaseController(PlanCaseService planCaseService) {
        this.planCaseService = planCaseService;
    }

    /**
     * 添加用例到计划。
     */
    @PostMapping
    public ApiResponse<Void> addPlanCases(@PathVariable Long planId, @Valid @RequestBody PlanCaseAddRequest request) {
        planCaseService.addCases(planId, request);
        return ApiResponse.success(null);
    }

    /**
     * 更新计划用例执行信息。
     */
    @PutMapping("/{caseId}")
    public ApiResponse<Void> updatePlanCase(@PathVariable Long planId,
                                            @PathVariable Long caseId,
                                            @Valid @RequestBody PlanCaseUpdateRequest request) {
        planCaseService.updatePlanCase(planId, caseId, request);
        return ApiResponse.success(null);
    }

    /**
     * 查询计划下用例执行列表。
     */
    @GetMapping
    public ApiResponse<List<PlanCaseResponse>> listPlanCases(@PathVariable Long planId) {
        return ApiResponse.success(planCaseService.listPlanCases(planId));
    }

    /**
     * 从计划中移除用例。
     */
    @PostMapping("/remove")
    public ApiResponse<Void> removePlanCases(@PathVariable Long planId,
                                             @Valid @RequestBody PlanCaseRemoveRequest request) {
        planCaseService.removeCases(planId, request.getCaseIds());
        return ApiResponse.success(null);
    }
}
