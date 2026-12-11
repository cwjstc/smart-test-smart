package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.dto.PlanStatsResponse;
import com.xly.casecontroller.dto.PlanStatusCount;
import com.xly.casecontroller.dto.TestPlanCreateRequest;
import com.xly.casecontroller.dto.TestPlanResponse;
import com.xly.casecontroller.dto.TestPlanUpdateRequest;
import com.xly.casecontroller.entity.TestPlan;
import com.xly.casecontroller.mapper.PlanCaseMapper;
import com.xly.casecontroller.mapper.TestPlanMapper;
import com.xly.casecontroller.service.TestPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试计划服务实现，处理计划 CRUD 与统计计算。
 */
@Service
public class TestPlanServiceImpl implements TestPlanService {

    private final TestPlanMapper testPlanMapper;
    private final PlanCaseMapper planCaseMapper;

    /**
     * 构造服务并注入 Mapper。
     */
    public TestPlanServiceImpl(TestPlanMapper testPlanMapper, PlanCaseMapper planCaseMapper) {
        this.testPlanMapper = testPlanMapper;
        this.planCaseMapper = planCaseMapper;
    }

    /**
     * 分页查询测试计划列表。
     */
    @Override
    public PageResponse<TestPlanResponse> listPlans(int page, int size, String status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;
        List<TestPlanResponse> list = testPlanMapper.selectPage(offset, safeSize, status);
        long total = testPlanMapper.count(status);
        return new PageResponse<>(total, safePage, safeSize, list);
    }

    /**
     * 获取测试计划详情。
     */
    @Override
    public TestPlanResponse getPlanById(Long id) {
        return testPlanMapper.selectById(id);
    }

    /**
     * 新增测试计划。
     */
    @Override
    public Long createPlan(TestPlanCreateRequest request) {
        TestPlan plan = new TestPlan();
        plan.setName(request.getName());
        plan.setOwnerId(request.getOwnerId());
        plan.setStatus(request.getStatus());
        plan.setPhase(request.getPhase());
        plan.setProject(request.getProject());
        plan.setStartTime(request.getStartTime());
        plan.setEndTime(request.getEndTime());
        plan.setPassRate(null);
        testPlanMapper.insert(plan);
        return plan.getId();
    }

    /**
     * 更新测试计划。
     */
    @Override
    public void updatePlan(Long id, TestPlanUpdateRequest request) {
        TestPlan plan = new TestPlan();
        plan.setId(id);
        plan.setName(request.getName());
        plan.setOwnerId(request.getOwnerId());
        plan.setStatus(request.getStatus());
        plan.setPhase(request.getPhase());
        plan.setProject(request.getProject());
        plan.setStartTime(request.getStartTime());
        plan.setEndTime(request.getEndTime());
        plan.setPassRate(null);
        testPlanMapper.update(plan);
    }

    /**
     * 删除测试计划，并清理计划用例关联。
     */
    @Override
    @Transactional
    public void deletePlan(Long id) {
        planCaseMapper.deleteByPlanId(id);
        testPlanMapper.deleteById(id);
    }

    /**
     * 统计计划用例执行情况并计算通过率。
     */
    @Override
    public PlanStatsResponse getPlanStats(Long planId) {
        List<PlanStatusCount> stats = planCaseMapper.selectStatusStats(planId);
        Map<String, Long> distribution = new HashMap<>();
        long total = 0;
        long pass = 0;
        long fail = 0;
        long blocked = 0;
        long untested = 0;
        for (PlanStatusCount item : stats) {
            String status = item.getExecuteStatus() == null ? "未测" : item.getExecuteStatus();
            long count = item.getCount() == null ? 0L : item.getCount();
            distribution.put(status, count);
            total += count;
            if ("通过".equals(status)) {
                pass += count;
            } else if ("失败".equals(status)) {
                fail += count;
            } else if ("阻塞".equals(status)) {
                blocked += count;
            } else if ("未测".equals(status)) {
                untested += count;
            }
        }
        long tested = total - untested;
        double passRate = total == 0 ? 0.0 : (pass * 100.0 / total);
        passRate = Math.round(passRate * 100.0) / 100.0;
        PlanStatsResponse response = new PlanStatsResponse();
        response.setTotal(total);
        response.setTested(tested);
        response.setPass(pass);
        response.setFail(fail);
        response.setBlocked(blocked);
        response.setUntested(untested);
        response.setPassRate(passRate);
        response.setStatusDistribution(distribution);
        return response;
    }
}
