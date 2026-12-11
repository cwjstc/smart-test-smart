package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.dto.ModuleCreateRequest;
import com.xly.casecontroller.dto.ModuleNodeResponse;
import com.xly.casecontroller.dto.ModuleUpdateRequest;
import com.xly.casecontroller.service.CaseModuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用例目录控制器，提供目录树查询与维护接口。
 */
@RestController
@RequestMapping("/api/folders")
public class CaseModuleController {

    private final CaseModuleService caseModuleService;

    /**
     * 构造控制器并注入目录服务。
     */
    public CaseModuleController(CaseModuleService caseModuleService) {
        this.caseModuleService = caseModuleService;
    }

    /**
     * 获取目录树结构。
     */
    @GetMapping("/tree")
    public ApiResponse<List<ModuleNodeResponse>> getTree() {
        return ApiResponse.success(caseModuleService.getTree());
    }

    /**
     * 新建目录。
     */
    @PostMapping
    public ApiResponse<Long> createModule(@Valid @RequestBody ModuleCreateRequest request) {
        return ApiResponse.success(caseModuleService.createModule(request));
    }

    /**
     * 更新目录。
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> updateModule(@PathVariable Long id, @Valid @RequestBody ModuleUpdateRequest request) {
        caseModuleService.updateModule(id, request);
        return ApiResponse.success(null);
    }

    /**
     * 删除目录，若存在子目录则返回错误。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteModule(@PathVariable Long id) {
        boolean deleted = caseModuleService.deleteModule(id);
        if (!deleted) {
            return ApiResponse.error("目录存在子节点或用例，无法删除");
        }
        return ApiResponse.success(null);
    }
}
