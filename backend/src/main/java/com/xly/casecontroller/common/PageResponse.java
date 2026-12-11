package com.xly.casecontroller.common;

import java.util.List;

/**
 * 通用分页返回对象，封装分页数据与总量信息。
 */
public class PageResponse<T> {

    private long total;
    private int page;
    private int size;
    private List<T> list;

    public PageResponse() {
    }

    /**
     * 构造分页返回，传入分页参数与数据列表。
     */
    public PageResponse(long total, int page, int size, List<T> list) {
        this.total = total;
        this.page = page;
        this.size = size;
        this.list = list;
    }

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
     * 获取页码。
     */
    public int getPage() {
        return page;
    }

    /**
     * 设置页码。
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * 获取每页大小。
     */
    public int getSize() {
        return size;
    }

    /**
     * 设置每页大小。
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * 获取数据列表。
     */
    public List<T> getList() {
        return list;
    }

    /**
     * 设置数据列表。
     */
    public void setList(List<T> list) {
        this.list = list;
    }
}
