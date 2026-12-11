package com.xly.casecontroller.dto;

import java.util.Map;

/**
 * 测试计划统计响应对象。
 */
public class PlanStatsResponse {

    private Long total;
    private Long tested;
    private Long pass;
    private Long fail;
    private Long blocked;
    private Long untested;
    private Double passRate;
    private Map<String, Long> statusDistribution;

    /**
     * 获取用例总数。
     */
    public Long getTotal() {
        return total;
    }

    /**
     * 设置用例总数。
     */
    public void setTotal(Long total) {
        this.total = total;
    }

    /**
     * 获取已测数量。
     */
    public Long getTested() {
        return tested;
    }

    /**
     * 设置已测数量。
     */
    public void setTested(Long tested) {
        this.tested = tested;
    }

    /**
     * 获取通过数量。
     */
    public Long getPass() {
        return pass;
    }

    /**
     * 设置通过数量。
     */
    public void setPass(Long pass) {
        this.pass = pass;
    }

    /**
     * 获取失败数量。
     */
    public Long getFail() {
        return fail;
    }

    /**
     * 设置失败数量。
     */
    public void setFail(Long fail) {
        this.fail = fail;
    }

    /**
     * 获取阻塞数量。
     */
    public Long getBlocked() {
        return blocked;
    }

    /**
     * 设置阻塞数量。
     */
    public void setBlocked(Long blocked) {
        this.blocked = blocked;
    }

    /**
     * 获取未测数量。
     */
    public Long getUntested() {
        return untested;
    }

    /**
     * 设置未测数量。
     */
    public void setUntested(Long untested) {
        this.untested = untested;
    }

    /**
     * 获取通过率（百分比）。
     */
    public Double getPassRate() {
        return passRate;
    }

    /**
     * 设置通过率（百分比）。
     */
    public void setPassRate(Double passRate) {
        this.passRate = passRate;
    }

    /**
     * 获取状态分布。
     */
    public Map<String, Long> getStatusDistribution() {
        return statusDistribution;
    }

    /**
     * 设置状态分布。
     */
    public void setStatusDistribution(Map<String, Long> statusDistribution) {
        this.statusDistribution = statusDistribution;
    }
}
