package com.xly.casecontroller.service;

import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.dto.CaseCreateRequest;
import com.xly.casecontroller.dto.CaseResponse;
import com.xly.casecontroller.dto.CaseUpdateRequest;
import com.xly.casecontroller.dto.CaseImportResponse;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * 用例服务，负责用例全生命周期操作。
 */
public interface CaseService {

    /**
     * 分页查询用例列表。
     */
    PageResponse<CaseResponse> listCases(int page, int size, String keyword, String priority,
                                        String type, Long ownerId, Long moduleId, Long folderId);

    /**
     * 获取用例详情。
     */
    CaseResponse getCaseById(Long id);

    /**
     * 新增用例。
     */
    Long createCase(CaseCreateRequest request);

    /**
     * 更新用例。
     */
    void updateCase(Long id, CaseUpdateRequest request);

    /**
     * 删除用例。
     */
    void deleteCase(Long id);

    /**
     * 批量删除用例。
     */
    void deleteCases(List<Long> ids);

    /**
     * 批量移动用例到指定模块。
     */
    void moveCases(List<Long> ids, Long moduleId);

    /**
     * Batch move cases to target folder.
     */
    void moveCasesToFolder(List<Long> ids, Long folderId);

    /**
     * 从 Excel 导入用例。
     */
    CaseImportResponse importFromExcel(MultipartFile file, Long baseFolderId);

    /**
     * 导出用例到 Excel。
     */
    void exportToExcel(HttpServletResponse response, Long folderId);

    /**
     * 从 XMind 导入用例。
     */
    CaseImportResponse importFromXmind(MultipartFile file, Long baseFolderId);

    /**
     * 导出用例到 XMind。
     */
    void exportToXmind(HttpServletResponse response, Long folderId);
}
