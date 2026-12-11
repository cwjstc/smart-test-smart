package com.xly.casecontroller.dto;

/**
 * 计划用例执行响应对象，包含执行人姓名与用例标题。
 */
public class PlanCaseResponse {

    private Long planId;
    private Long caseId;
    private String caseTitle;
    private Long executorId;
    private String executorName;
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
     * 获取用例标题。
     */
    public String getCaseTitle() {
        return caseTitle;
    }

    /**
     * 设置用例标题。
     */
    public void setCaseTitle(String caseTitle) {
        this.caseTitle = caseTitle;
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
     * 获取执行人姓名。
     */
    public String getExecutorName() {
        return executorName;
    }

    /**
     * 设置执行人姓名。
     */
    public void setExecutorName(String executorName) {
        this.executorName = executorName;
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
