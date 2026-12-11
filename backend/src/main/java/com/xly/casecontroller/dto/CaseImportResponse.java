package com.xly.casecontroller.dto;

import java.util.List;

/**
 * 用例导入结果响应对象。
 */
public class CaseImportResponse {

    private int importedCount;
    private List<CaseImportDuplicate> duplicates;

    /**
     * 获取导入成功数量。
     */
    public int getImportedCount() {
        return importedCount;
    }

    /**
     * 设置导入成功数量。
     */
    public void setImportedCount(int importedCount) {
        this.importedCount = importedCount;
    }

    /**
     * 获取重复用例列表。
     */
    public List<CaseImportDuplicate> getDuplicates() {
        return duplicates;
    }

    /**
     * 设置重复用例列表。
     */
    public void setDuplicates(List<CaseImportDuplicate> duplicates) {
        this.duplicates = duplicates;
    }
}
