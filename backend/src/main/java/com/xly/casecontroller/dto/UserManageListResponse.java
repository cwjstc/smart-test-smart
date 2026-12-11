package com.xly.casecontroller.dto;

import java.util.List;

/**
 * 员工管理列表响应对象。
 */
public class UserManageListResponse {

    private long total;
    private List<UserListItemResponse> items;

    /**
     * 获取总数。
     */
    public long getTotal() {
        return total;
    }

    /**
     * 设置总数。
     */
    public void setTotal(long total) {
        this.total = total;
    }

    /**
     * 获取列表项。
     */
    public List<UserListItemResponse> getItems() {
        return items;
    }

    /**
     * 设置列表项。
     */
    public void setItems(List<UserListItemResponse> items) {
        this.items = items;
    }
}
