package com.xly.casecontroller.dto;

/**
 * 用例导入重复项，用于前端提示。
 */
public class CaseImportDuplicate {

    private String modulePath;
    private String title;

    /**
     * 获取模块路径。
     */
    public String getModulePath() {
        return modulePath;
    }

    /**
     * 设置模块路径。
     */
    public void setModulePath(String modulePath) {
        this.modulePath = modulePath;
    }

    /**
     * 获取用例标题。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 设置用例标题。
     */
    public void setTitle(String title) {
        this.title = title;
    }
}
