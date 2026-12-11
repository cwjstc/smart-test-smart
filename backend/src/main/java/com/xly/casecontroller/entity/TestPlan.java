package com.xly.casecontroller.entity;

import java.time.LocalDateTime;

/**
 * 测试计划实体，承载计划基础信息。
 */
public class TestPlan {

    private Long id;
    private String name;
    private Long ownerId;
    private String status;
    private String phase;
    private String project;
    private Double passRate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    /**
     * 获取计划 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置计划 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取计划名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置计划名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取负责人 ID。
     */
    public Long getOwnerId() {
        return ownerId;
    }

    /**
     * 设置负责人 ID。
     */
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * 获取计划状态。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置计划状态。
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取阶段信息。
     */
    public String getPhase() {
        return phase;
    }

    /**
     * 设置阶段信息。
     */
    public void setPhase(String phase) {
        this.phase = phase;
    }

    /**
     * 获取项目信息。
     */
    public String getProject() {
        return project;
    }

    /**
     * 设置项目信息。
     */
    public void setProject(String project) {
        this.project = project;
    }

    /**
     * 获取通过率。
     */
    public Double getPassRate() {
        return passRate;
    }

    /**
     * 设置通过率。
     */
    public void setPassRate(Double passRate) {
        this.passRate = passRate;
    }

    /**
     * 获取开始时间。
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * 设置开始时间。
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * 获取结束时间。
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * 设置结束时间。
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
