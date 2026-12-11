package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 新建测试计划请求入参。
 */
public class TestPlanCreateRequest {

    @NotBlank(message = "计划名称不能为空")
    @Size(max = 255, message = "计划名称长度不能超过 255")
    private String name;
    private Long ownerId;
    private String status;
    private String phase;
    private String project;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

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
