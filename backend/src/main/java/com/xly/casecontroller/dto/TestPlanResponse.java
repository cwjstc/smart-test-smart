package com.xly.casecontroller.dto;

import java.time.LocalDateTime;

/**
 * 测试计划响应对象，包含负责人姓名与时间范围。
 */
public class TestPlanResponse {

    private Long id;
    private String name;
    private Long ownerId;
    private String ownerName;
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
     * 获取负责人姓名。
     */
    public String getOwnerName() {
        return ownerName;
    }

    /**
     * 设置负责人姓名。
     */
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /**
     * 获取状态。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态。
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取阶段。
     */
    public String getPhase() {
        return phase;
    }

    /**
     * 设置阶段。
     */
    public void setPhase(String phase) {
        this.phase = phase;
    }

    /**
     * 获取项目名称。
     */
    public String getProject() {
        return project;
    }

    /**
     * 设置项目名称。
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
