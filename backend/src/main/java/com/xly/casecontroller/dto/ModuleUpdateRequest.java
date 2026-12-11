package com.xly.casecontroller.dto;

import jakarta.validation.constraints.Size;

/**
 * 更新目录请求入参。
 */
public class ModuleUpdateRequest {

    @Size(max = 128, message = "目录名称长度不能超过 128")
    private String name;
    private Long parentId;
    private Integer sort;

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
}
