package com.xly.casecontroller.dto;

/**
 * 更新计划用例执行信息请求入参。
 */
public class PlanCaseUpdateRequest {

    private Long executorId;
    private String executeStatus;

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

    /**
     * 获取执行状态。
     */
    public String getExecuteStatus() {
        return executeStatus;
    }

    /**
     * 设置执行状态。
     */
    public void setExecuteStatus(String executeStatus) {
        this.executeStatus = executeStatus;
    }
}
