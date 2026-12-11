package com.xly.casecontroller.dto;

/**
 * 计划用例状态统计结果。
 */
public class PlanStatusCount {

    private String executeStatus;
    private Long count;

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

    /**
     * 获取数量。
     */
    public Long getCount() {
        return count;
    }

    /**
     * 设置数量。
     */
    public void setCount(Long count) {
        this.count = count;
    }
}
