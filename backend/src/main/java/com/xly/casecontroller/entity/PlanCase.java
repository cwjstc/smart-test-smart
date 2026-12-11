package com.xly.casecontroller.entity;

/**
 * 计划用例关联实体，记录执行人和执行状态。
 */
public class PlanCase {

    private Long planId;
    private Long caseId;
    private Long executorId;
    private String executeStatus;

    /**
     * 获取计划 ID。
     */
    public Long getPlanId() {
        return planId;
    }

    /**
     * 设置计划 ID。
     */
    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    /**
     * 获取用例 ID。
     */
    public Long getCaseId() {
        return caseId;
    }

    /**
     * 设置用例 ID。
     */
    public void setCaseId(Long caseId) {
        this.caseId = caseId;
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
