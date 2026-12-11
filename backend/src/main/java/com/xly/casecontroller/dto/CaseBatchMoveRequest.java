package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 批量移动用例请求入参。
 */
public class CaseBatchMoveRequest {

    @NotEmpty(message = "用例 ID 列表不能为空")
    private List<Long> ids;
    private Long moduleId;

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

    /**
     * 获取目标模块 ID。
     */
    public Long getModuleId() {
        return moduleId;
    }

    /**
     * 设置目标模块 ID。
     */
    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }
}
