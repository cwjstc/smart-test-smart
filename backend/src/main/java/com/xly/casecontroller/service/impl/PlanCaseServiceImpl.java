package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.PlanCaseAddRequest;
import com.xly.casecontroller.dto.PlanCaseResponse;
import com.xly.casecontroller.dto.PlanCaseUpdateRequest;
import com.xly.casecontroller.entity.PlanCase;
import com.xly.casecontroller.mapper.PlanCaseMapper;
import com.xly.casecontroller.service.PlanCaseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 计划用例服务实现，处理用例关联与执行维护。
 */
@Service
public class PlanCaseServiceImpl implements PlanCaseService {

    private final PlanCaseMapper planCaseMapper;

    /**
     * 构造服务并注入 Mapper。
     */
    public PlanCaseServiceImpl(PlanCaseMapper planCaseMapper) {
        this.planCaseMapper = planCaseMapper;
    }

    /**
     * 批量添加用例到计划，并初始化执行状态。
     */
    @Override
    @Transactional
    public void addCases(Long planId, PlanCaseAddRequest request) {
        if (request == null || request.getCaseIds() == null || request.getCaseIds().isEmpty()) {
            return;
        }
        List<PlanCase> items = new ArrayList<>();
        for (Long caseId : request.getCaseIds()) {
            PlanCase item = new PlanCase();
            item.setPlanId(planId);
            item.setCaseId(caseId);
            item.setExecutorId(request.getExecutorId());
            item.setExecuteStatus("未测");
            items.add(item);
        }
        planCaseMapper.insertBatch(items);
    }

    /**
     * 更新执行人或执行状态。
     */
    @Override
    public void updatePlanCase(Long planId, Long caseId, PlanCaseUpdateRequest request) {
        if (request == null) {
            return;
        }
        if (request.getExecutorId() == null && (request.getExecuteStatus() == null || request.getExecuteStatus().isBlank())) {
            return;
        }
        planCaseMapper.update(planId, caseId, request.getExecutorId(), request.getExecuteStatus());
    }

    /**
     * 查询计划下的用例执行列表。
     */
    @Override
    public List<PlanCaseResponse> listPlanCases(Long planId) {
        return planCaseMapper.selectByPlanId(planId);
    }

    /**
     * 从计划中批量移除用例。
     */
    @Override
    public void removeCases(Long planId, List<Long> caseIds) {
        if (caseIds == null || caseIds.isEmpty()) {
            return;
        }
        planCaseMapper.deleteByPlanAndCaseIds(planId, caseIds);
    }
}
