package com.xly.casecontroller.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Batch move cases to target folder.
 */
public class CaseBatchMoveFolderRequest {

    @NotEmpty(message = "用例 ID 列表不能为空")
    private List<Long> ids;
    private Long folderId;

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }
}
