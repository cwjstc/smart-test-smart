package com.xly.casecontroller.service;

import com.xly.casecontroller.dto.ModuleCreateRequest;
import com.xly.casecontroller.dto.ModuleNodeResponse;
import com.xly.casecontroller.dto.ModuleUpdateRequest;

import java.util.List;

/**
 * 用例目录服务，提供目录树与维护能力。
 */
public interface CaseModuleService {

    /**
     * 获取目录树结构。
     */
    List<ModuleNodeResponse> getTree();

    /**
     * 新建目录。
     */
    Long createModule(ModuleCreateRequest request);

    /**
     * 更新目录。
     */
    void updateModule(Long id, ModuleUpdateRequest request);

    /**
     * 删除目录。
     */
    boolean deleteModule(Long id);
}
