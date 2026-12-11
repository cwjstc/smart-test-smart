package com.xly.casecontroller.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 目录树节点响应对象。
 */
public class ModuleNodeResponse {

    private Long id;
    private String name;
    private Long parentId;
    private Integer sort;
    private List<ModuleNodeResponse> children = new ArrayList<>();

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
     * 获取子节点列表。
     */
    public List<ModuleNodeResponse> getChildren() {
        return children;
    }

    /**
     * 设置子节点列表。
     */
    public void setChildren(List<ModuleNodeResponse> children) {
        this.children = children;
    }
}
