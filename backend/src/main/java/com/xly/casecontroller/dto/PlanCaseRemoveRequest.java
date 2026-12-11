package com.xly.casecontroller.dto;

import java.util.List;

/**
 * 计划移除用例请求入参。
 */
public class PlanCaseRemoveRequest {

    private List<Long> caseIds;

    /**
     * 获取用例 ID 列表。
     */
    public List<Long> getCaseIds() {
        return caseIds;
    }

    /**
     * 设置用例 ID 列表。
     */
    public void setCaseIds(List<Long> caseIds) {
        this.caseIds = caseIds;
    }
}
