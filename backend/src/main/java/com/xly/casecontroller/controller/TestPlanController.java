package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.dto.PlanStatsResponse;
import com.xly.casecontroller.dto.TestPlanCreateRequest;
import com.xly.casecontroller.dto.TestPlanResponse;
import com.xly.casecontroller.dto.TestPlanUpdateRequest;
import com.xly.casecontroller.service.TestPlanService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 测试计划控制器，提供计划 CRUD 与统计接口。
 */
@RestController
@RequestMapping("/api/plans")
public class TestPlanController {

    private final TestPlanService testPlanService;

    /**
     * 构造控制器并注入测试计划服务。
     */
    public TestPlanController(TestPlanService testPlanService) {
        this.testPlanService = testPlanService;
    }

    /**
     * 分页查询计划列表。
     */
    @GetMapping
    public ApiResponse<PageResponse<TestPlanResponse>> listPlans(@RequestParam(defaultValue = "1") int page,
                                                                 @RequestParam(defaultValue = "10") int size,
                                                                 @RequestParam(required = false) String status) {
        return ApiResponse.success(testPlanService.listPlans(page, size, status));
    }

    /**
     * 获取计划详情。
     */
    @GetMapping("/{id}")
    public ApiResponse<TestPlanResponse> getPlan(@PathVariable Long id) {
        TestPlanResponse plan = testPlanService.getPlanById(id);
        if (plan == null) {
            return ApiResponse.error("计划不存在");
        }
        return ApiResponse.success(plan);
    }

    /**
     * 新建测试计划。
     */
    @PostMapping
    public ApiResponse<Long> createPlan(@Valid @RequestBody TestPlanCreateRequest request,
                                        HttpServletResponse response) {
        if (isInvalidTimeRange(request.getStartTime(), request.getEndTime())) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("开始时间不能晚于结束时间");
        }
        Long id = testPlanService.createPlan(request);
        return ApiResponse.success(id);
    }

    /**
     * 更新测试计划。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> updatePlan(@PathVariable Long id,
                                        @Valid @RequestBody TestPlanUpdateRequest request,
                                        HttpServletResponse response) {
        if (isInvalidTimeRange(request.getStartTime(), request.getEndTime())) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("开始时间不能晚于结束时间");
        }
        TestPlanResponse existing = testPlanService.getPlanById(id);
        if (existing == null) {
            return ApiResponse.error("计划不存在");
        }
        testPlanService.updatePlan(id, request);
        return ApiResponse.success(null);
    }

    /**
     * 删除测试计划。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePlan(@PathVariable Long id) {
        TestPlanResponse existing = testPlanService.getPlanById(id);
        if (existing == null) {
            return ApiResponse.error("计划不存在");
        }
        testPlanService.deletePlan(id);
        return ApiResponse.success(null);
    }

    /**
     * 查询计划统计信息。
     */
    @GetMapping("/{planId}/stats")
    public ApiResponse<PlanStatsResponse> getPlanStats(@PathVariable Long planId) {
        return ApiResponse.success(testPlanService.getPlanStats(planId));
    }

    /**
     * 校验时间范围，开始时间不能晚于结束时间。
     */
    private boolean isInvalidTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return startTime != null && endTime != null && startTime.isAfter(endTime);
    }
}
