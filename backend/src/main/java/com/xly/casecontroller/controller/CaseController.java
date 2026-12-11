package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.dto.CaseBatchDeleteRequest;
import com.xly.casecontroller.dto.CaseBatchMoveFolderRequest;
import com.xly.casecontroller.dto.CaseBatchMoveRequest;
import com.xly.casecontroller.dto.CaseCreateRequest;
import com.xly.casecontroller.dto.CaseImportResponse;
import com.xly.casecontroller.dto.CaseResponse;
import com.xly.casecontroller.dto.CaseUpdateRequest;
import com.xly.casecontroller.service.CaseService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用例控制器，提供用例 CRUD 与导入导出接口。
 */
@RestController
@RequestMapping("/api/cases")
public class CaseController {

    private final CaseService caseService;

    /**
     * 构造控制器并注入用例服务。
     */
    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    /**
     * 分页查询用例列表。
     */
    @GetMapping
    public ApiResponse<PageResponse<CaseResponse>> listCases(@RequestParam(defaultValue = "1") int page,
                                                             @RequestParam(defaultValue = "10") int size,
                                                             @RequestParam(required = false) String keyword,
                                                             @RequestParam(required = false) String priority,
                                                             @RequestParam(required = false) String type,
                                                             @RequestParam(required = false) Long ownerId,
                                                             @RequestParam(required = false) Long moduleId,
                                                             @RequestParam(required = false) Long folderId) {
        return ApiResponse.success(caseService.listCases(page, size, keyword, priority, type, ownerId, moduleId, folderId));
    }

    /**
     * 查询用例详情。
     */
    @GetMapping("/{id}")
    public ApiResponse<CaseResponse> getCase(@PathVariable Long id) {
        CaseResponse response = caseService.getCaseById(id);
        if (response == null) {
            return ApiResponse.error("用例不存在");
        }
        return ApiResponse.success(response);
    }

    /**
     * 新建用例。
     */
    @PostMapping
    public ApiResponse<Long> createCase(@Valid @RequestBody CaseCreateRequest request) {
        Long id = caseService.createCase(request);
        return ApiResponse.success(id);
    }

    /**
     * 更新用例。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> updateCase(@PathVariable Long id, @Valid @RequestBody CaseUpdateRequest request) {
        CaseResponse existing = caseService.getCaseById(id);
        if (existing == null) {
            return ApiResponse.error("用例不存在");
        }
        caseService.updateCase(id, request);
        return ApiResponse.success(null);
    }

    /**
     * 删除用例。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCase(@PathVariable Long id) {
        CaseResponse existing = caseService.getCaseById(id);
        if (existing == null) {
            return ApiResponse.error("用例不存在");
        }
        caseService.deleteCase(id);
        return ApiResponse.success(null);
    }

    /**
     * 批量删除用例。
     */
    @PostMapping("/batch/delete")
    public ApiResponse<Void> deleteCases(@Valid @RequestBody CaseBatchDeleteRequest request) {
        caseService.deleteCases(request.getIds());
        return ApiResponse.success(null);
    }

    /**
     * 批量移动用例。
     */
    @PostMapping("/batch/move")
    public ApiResponse<Void> moveCases(@Valid @RequestBody CaseBatchMoveRequest request) {
        caseService.moveCases(request.getIds(), request.getModuleId());
        return ApiResponse.success(null);
    }

    @PostMapping("/batch/move-folder")
    public ApiResponse<Void> moveCasesToFolder(@Valid @RequestBody CaseBatchMoveFolderRequest request) {
        caseService.moveCasesToFolder(request.getIds(), request.getFolderId());
        return ApiResponse.success(null);
    }

    /**
     * Excel 导入用例。
     */
    @PostMapping("/import/excel")
    public ApiResponse<CaseImportResponse> importExcel(@RequestParam("file") MultipartFile file,
                                                      @RequestParam(required = false) Long baseFolderId) {
        CaseImportResponse result = caseService.importFromExcel(file, baseFolderId);
        return ApiResponse.success(result);
    }

    /**
     * XMind 导入用例。
     */
    @PostMapping("/import/xmind")
    public ApiResponse<CaseImportResponse> importXmind(@RequestParam("file") MultipartFile file,
                                                       @RequestParam(required = false) Long baseFolderId) {
        CaseImportResponse result = caseService.importFromXmind(file, baseFolderId);
        return ApiResponse.success(result);
    }

    /**
     * Excel 导出用例。
     */
    @GetMapping("/export/excel")
    public void exportExcel(HttpServletResponse response,
                            @RequestParam(required = false) Long folderId,
                            @RequestParam(value = "folder_id", required = false) Long folderIdLegacy) {
        Long effectiveFolderId = folderId != null ? folderId : folderIdLegacy;
        caseService.exportToExcel(response, effectiveFolderId);
    }

    /**
     * XMind 导出用例。
     */
    @GetMapping("/export/xmind")
    public void exportXmind(HttpServletResponse response,
                            @RequestParam(required = false) Long folderId) {
        caseService.exportToXmind(response, folderId);
    }
}
