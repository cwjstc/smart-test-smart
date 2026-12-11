package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.ModuleCreateRequest;
import com.xly.casecontroller.dto.ModuleNodeResponse;
import com.xly.casecontroller.dto.ModuleUpdateRequest;
import com.xly.casecontroller.entity.CaseModule;
import com.xly.casecontroller.mapper.CaseMapper;
import com.xly.casecontroller.mapper.CaseModuleMapper;
import com.xly.casecontroller.service.CaseModuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用例目录服务实现，负责目录树构建与维护。
 */
@Service
public class CaseModuleServiceImpl implements CaseModuleService {

    private final CaseModuleMapper caseModuleMapper;
    private final CaseMapper caseMapper;

    /**
     * 构造服务并注入 Mapper。
     */
    public CaseModuleServiceImpl(CaseModuleMapper caseModuleMapper, CaseMapper caseMapper) {
        this.caseModuleMapper = caseModuleMapper;
        this.caseMapper = caseMapper;
    }

    /**
     * 查询全部目录并构建树状结构，按 sort 升序组织节点。
     */
    @Override
    public List<ModuleNodeResponse> getTree() {
        List<CaseModule> modules = caseModuleMapper.selectAll();
        Map<Long, ModuleNodeResponse> nodeMap = new HashMap<>();
        List<ModuleNodeResponse> roots = new ArrayList<>();
        for (CaseModule module : modules) {
            ModuleNodeResponse node = new ModuleNodeResponse();
            node.setId(module.getId());
            node.setName(module.getName());
            node.setParentId(module.getParentId());
            node.setSort(module.getSort());
            nodeMap.put(module.getId(), node);
        }
        for (CaseModule module : modules) {
            ModuleNodeResponse node = nodeMap.get(module.getId());
            if (node == null) {
                continue;
            }
            Long parentId = node.getParentId();
            if (parentId == null || parentId == 0) {
                roots.add(node);
            } else {
                ModuleNodeResponse parent = nodeMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    /**
     * 新建目录并写入创建时间与排序信息。
     */
    @Override
    public Long createModule(ModuleCreateRequest request) {
        LocalDateTime now = LocalDateTime.now();
        int sort = request.getSort() == null ? 0 : request.getSort();
        CaseModule module = new CaseModule();
        module.setName(request.getName());
        module.setParentId(request.getParentId());
        module.setSort(sort);
        module.setCreatedTime(now);
        caseModuleMapper.insert(module);
        return module.getId();
    }

    /**
     * 更新目录基础信息与排序。
     */
    @Override
    public void updateModule(Long id, ModuleUpdateRequest request) {
        int sort = request.getSort() == null ? 0 : request.getSort();
        CaseModule module = new CaseModule();
        module.setId(id);
        module.setName(request.getName());
        module.setParentId(request.getParentId());
        module.setSort(sort);
        caseModuleMapper.update(module);
    }

    /**
     * 删除目录，存在子目录或挂载用例时禁止删除。
     */
    @Override
    @Transactional
    public boolean deleteModule(Long id) {
        int children = caseModuleMapper.countByParentId(id);
        if (children > 0) {
            return false;
        }
        int cases = caseMapper.countByFolderId(id);
        if (cases > 0) {
            return false;
        }
        caseModuleMapper.deleteById(id);
        return true;
    }
}
