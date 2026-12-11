package com.xly.casecontroller.entity;

import java.time.LocalDateTime;

/**
 * 用例目录实体，用于构建树状结构。
 */
public class CaseModule {

    private Long id;
    private String name;
    private Long parentId;
    private Integer sort;
    private LocalDateTime createdTime;

    /**
     * 获取目录 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置目录 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取目录名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置目录名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取父目录 ID。
     */
    public Long getParentId() {
        return parentId;
    }

    /**
     * 设置父目录 ID。
     */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 获取排序值。
     */
    public Integer getSort() {
        return sort;
    }

    /**
     * 设置排序值。
     */
    public void setSort(Integer sort) {
        this.sort = sort;
    }

    /**
     * 获取创建时间。
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 设置创建时间。
     */
    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}
