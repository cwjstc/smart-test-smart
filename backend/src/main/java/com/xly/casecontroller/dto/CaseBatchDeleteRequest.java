package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 批量删除用例请求入参。
 */
public class CaseBatchDeleteRequest {

    @NotEmpty(message = "用例 ID 列表不能为空")
    private List<Long> ids;

    /**
     * 获取用例 ID 列表。
     */
    public List<Long> getIds() {
        return ids;
    }

    /**
     * 设置用例 ID 列表。
     */
    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
