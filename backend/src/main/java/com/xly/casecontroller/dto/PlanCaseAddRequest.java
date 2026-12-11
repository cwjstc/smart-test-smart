package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 计划添加用例请求入参。
 */
public class PlanCaseAddRequest {

    @NotEmpty(message = "用例列表不能为空")
    private List<Long> caseIds;
    private Long executorId;

    /**
     * 获取用例 ID 列表。
     */
    public List<Long> getCaseIds() {
        return caseIds;
    }

    /**
     * 设置用例 ID 列表。
     */
    public void setCaseIds(List<Long> caseIds) {
        this.caseIds = caseIds;
    }

    /**
     * 获取执行人 ID。
     */
    public Long getExecutorId() {
        return executorId;
    }

    /**
     * 设置执行人 ID。
     */
    public void setExecutorId(Long executorId) {
        this.executorId = executorId;
    }
}
