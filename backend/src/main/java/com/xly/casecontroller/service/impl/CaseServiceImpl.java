package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.common.PageResponse;
import com.xly.casecontroller.context.UserContext;
import com.xly.casecontroller.dto.CaseCreateRequest;
import com.xly.casecontroller.dto.CaseImportDuplicate;
import com.xly.casecontroller.dto.CaseImportResponse;
import com.xly.casecontroller.dto.CaseResponse;
import com.xly.casecontroller.dto.CaseUpdateRequest;
import com.xly.casecontroller.entity.Case;
import com.xly.casecontroller.mapper.CaseMapper;
import com.xly.casecontroller.mapper.CaseModuleMapper;
import com.xly.casecontroller.mapper.CommentMapper;
import com.xly.casecontroller.mapper.PlanCaseMapper;
import com.xly.casecontroller.service.CaseService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 用例服务实现，负责用例增删改查与导入导出。
 */
@Service
public class CaseServiceImpl implements CaseService {

    private final CaseMapper caseMapper;
    private final CaseModuleMapper caseModuleMapper;
    private final CommentMapper commentMapper;
    private final PlanCaseMapper planCaseMapper;
    private final DataFormatter dataFormatter = new DataFormatter();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构造服务并注入 Mapper。
     */
    public CaseServiceImpl(CaseMapper caseMapper,
                           CaseModuleMapper caseModuleMapper,
                           CommentMapper commentMapper,
                           PlanCaseMapper planCaseMapper) {
        this.caseMapper = caseMapper;
        this.caseModuleMapper = caseModuleMapper;
        this.commentMapper = commentMapper;
        this.planCaseMapper = planCaseMapper;
    }

    /**
     * 分页查询用例列表，支持关键字与条件过滤。
     */
    @Override
    public PageResponse<CaseResponse> listCases(int page, int size, String keyword, String priority,
                                                String type, Long ownerId, Long moduleId, Long folderId) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;
        List<CaseResponse> list = caseMapper.selectPage(offset, safeSize, keyword, priority, type, ownerId, moduleId, folderId);
        long total = caseMapper.count(keyword, priority, type, ownerId, moduleId, folderId);
        return new PageResponse<>(total, safePage, safeSize, list);
    }

    /**
     * 根据 ID 获取用例详情。
     */
    @Override
    public CaseResponse getCaseById(Long id) {
        return caseMapper.selectById(id);
    }

    /**
     * 新增用例并写入创建与修改信息。
     */
    @Override
    public Long createCase(CaseCreateRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = UserContext.getUserId();
        Case entity = new Case();
        entity.setTitle(request.getTitle());
        entity.setPriority(request.getPriority());
        entity.setType(request.getType());
        entity.setModuleId(request.getModuleId());
        entity.setFolderId(request.getFolderId());
        entity.setOwnerId(request.getOwnerId());
        entity.setPrecondition(request.getPrecondition());
        entity.setSteps(request.getSteps());
        entity.setExpectedResult(request.getExpectedResult());
        entity.setCreatedBy(userId);
        entity.setCreatedTime(now);
        entity.setUpdatedBy(userId);
        entity.setUpdatedTime(now);
        caseMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 更新用例并写入修改人信息。
     */
    @Override
    public void updateCase(Long id, CaseUpdateRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = UserContext.getUserId();
        Case entity = new Case();
        entity.setId(id);
        entity.setTitle(request.getTitle());
        entity.setPriority(request.getPriority());
        entity.setType(request.getType());
        entity.setModuleId(request.getModuleId());
        entity.setFolderId(request.getFolderId());
        entity.setOwnerId(request.getOwnerId());
        entity.setPrecondition(request.getPrecondition());
        entity.setSteps(request.getSteps());
        entity.setExpectedResult(request.getExpectedResult());
        entity.setUpdatedBy(userId);
        entity.setUpdatedTime(now);
        caseMapper.update(entity);
    }

    /**
     * 删除用例，同时清理评论与计划关联，保证数据一致性。
     */
    @Override
    @Transactional
    public void deleteCase(Long id) {
        caseMapper.deleteById(id);
        commentMapper.deleteByCaseId(id);
        List<Long> ids = new ArrayList<>();
        ids.add(id);
        planCaseMapper.deleteByCaseIds(ids);
    }

    /**
     * 批量删除用例，同时清理评论与计划关联。
     */
    @Override
    @Transactional
    public void deleteCases(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        caseMapper.deleteByIds(ids);
        commentMapper.deleteByCaseIds(ids);
        planCaseMapper.deleteByCaseIds(ids);
    }

    /**
     * 批量移动用例到目标模块。
     */
    @Override
    public void moveCases(List<Long> ids, Long moduleId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        caseMapper.moveModule(ids, moduleId);
    }

    @Override
    public void moveCasesToFolder(List<Long> ids, Long folderId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        caseMapper.moveFolder(ids, folderId);
    }

    /**
     * 从 Excel 导入用例，读取首个 sheet 的数据行。
     */
    @Override
    @Transactional
    public CaseImportResponse importFromExcel(MultipartFile file, Long baseFolderId) {
        if (file == null || file.isEmpty()) {
            CaseImportResponse empty = new CaseImportResponse();
            empty.setImportedCount(0);
            empty.setDuplicates(Collections.emptyList());
            return empty;
        }
        Long userId = UserContext.getUserId();
        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        List<CaseImportDuplicate> duplicates = new ArrayList<>();
        Set<String> duplicateKeys = new HashSet<>();
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String modulePath = getStringCell(row.getCell(0));
                String title = getStringCell(row.getCell(1));
                if (title == null || title.isBlank()) {
                    continue;
                }
                Long folderId = resolveFolderIdByPath(modulePath, baseFolderId, now);
                String key = (folderId == null ? "null" : folderId.toString()) + "::" + title;
                if (duplicateKeys.contains(key)) {
                    duplicates.add(buildDuplicate(modulePath, title));
                    continue;
                }
                int exists = caseMapper.countByTitleAndFolder(title, folderId);
                if (exists > 0) {
                    duplicates.add(buildDuplicate(modulePath, title));
                    duplicateKeys.add(key);
                    continue;
                }
                Case entity = new Case();
                entity.setTitle(title);
                entity.setPriority(getStringCell(row.getCell(2)));
                entity.setType(getStringCell(row.getCell(3)));
                entity.setFolderId(folderId);
                entity.setOwnerId(userId);
                entity.setPrecondition(getStringCell(row.getCell(4)));
                entity.setSteps(getStringCell(row.getCell(5)));
                entity.setExpectedResult(getStringCell(row.getCell(6)));
                entity.setCreatedBy(userId);
                entity.setCreatedTime(now);
                entity.setUpdatedBy(userId);
                entity.setUpdatedTime(now);
                caseMapper.insert(entity);
                count++;
                duplicateKeys.add(key);
            }
        } catch (IOException e) {
            throw new RuntimeException("Excel ????", e);
        }
        CaseImportResponse result = new CaseImportResponse();
        result.setImportedCount(count);
        result.setDuplicates(duplicates);
        return result;
    }

    /**
     * 导出用例到 Excel，写入响应流。
     */
    @Override
    public void exportToExcel(HttpServletResponse response, Long folderId) {
        List<CaseResponse> list = caseMapper.selectPage(0, Integer.MAX_VALUE,
                null, null, null, null, null, null);
        Map<Long, String> folderPathMap = buildFolderPathMap();
        List<Long> exportFolderIds = resolveExportFolderIds(folderId);
        if (!exportFolderIds.isEmpty()) {
            List<CaseResponse> filtered = new ArrayList<>();
            for (CaseResponse item : list) {
                if (item.getFolderId() != null && exportFolderIds.contains(item.getFolderId())) {
                    filtered.add(item);
                }
            }
            list = filtered;
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("cases");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("模块");//module
            header.createCell(1).setCellValue("用例标题");//title
            header.createCell(2).setCellValue("优先级");//priority
            header.createCell(3).setCellValue("类型");//type
            header.createCell(4).setCellValue("前置条件");//precondition
            header.createCell(5).setCellValue("测试步骤");//steps
            header.createCell(6).setCellValue("预期结果");//expectedResult
            int rowIndex = 1;
            for (CaseResponse item : list) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(resolveFolderPath(folderPathMap, item.getFolderId()));
                row.createCell(1).setCellValue(nullToEmpty(item.getTitle()));
                row.createCell(2).setCellValue(nullToEmpty(item.getPriority()));
                row.createCell(3).setCellValue(nullToEmpty(item.getType()));
                row.createCell(4).setCellValue(nullToEmpty(item.getPrecondition()));
                row.createCell(5).setCellValue(nullToEmpty(item.getSteps()));
                row.createCell(6).setCellValue(nullToEmpty(item.getExpectedResult()));
            }
            // 自动调整列宽并设置最小宽度，避免表头过于拥挤
            for (int i = 0; i <= 6; i++) {
                sheet.autoSizeColumn(i);
                int currentWidth = sheet.getColumnWidth(i);
                int minWidth = 15 * 256;
                if (currentWidth < minWidth) {
                    sheet.setColumnWidth(i, minWidth);
                }
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = "cases_" + System.currentTimeMillis() + ".xlsx";
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            workbook.write(response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException("Excel 导出失败", e);
        }
    }

    /**
     * XMind 导入用例，按节点结构构建目录并解析用例字段。
     */
    @Override
    @Transactional
    public CaseImportResponse importFromXmind(MultipartFile file, Long baseFolderId) {
        if (file == null || file.isEmpty()) {
            CaseImportResponse empty = new CaseImportResponse();
            empty.setImportedCount(0);
            empty.setDuplicates(Collections.emptyList());
            return empty;
        }
        List<XmindCaseItem> items = parseXmindCases(file, baseFolderId == null);
        if (items.isEmpty()) {
            CaseImportResponse empty = new CaseImportResponse();
            empty.setImportedCount(0);
            empty.setDuplicates(Collections.emptyList());
            return empty;
        }
        Long userId = UserContext.getUserId();
        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        List<CaseImportDuplicate> duplicates = new ArrayList<>();
        Set<String> duplicateKeys = new HashSet<>();
        for (XmindCaseItem item : items) {
            Long folderId = resolveFolderIdByPath(item.getModulePath(), baseFolderId, now);
            String key = (folderId == null ? "null" : folderId.toString()) + "::" + item.getTitle();
            if (duplicateKeys.contains(key)) {
                duplicates.add(buildDuplicate(item.getModulePath(), item.getTitle()));
                continue;
            }
            int exists = caseMapper.countByTitleAndFolder(item.getTitle(), folderId);
            if (exists > 0) {
                duplicates.add(buildDuplicate(item.getModulePath(), item.getTitle()));
                duplicateKeys.add(key);
                continue;
            }
            Case entity = new Case();
            entity.setTitle(item.getTitle());
            entity.setPriority(item.getPriority());
            entity.setType(item.getType());
            entity.setFolderId(folderId);
            entity.setOwnerId(userId);
            entity.setPrecondition(item.getPrecondition());
            entity.setSteps(item.getSteps());
            entity.setExpectedResult(item.getExpectedResult());
            entity.setCreatedBy(userId);
            entity.setCreatedTime(now);
            entity.setUpdatedBy(userId);
            entity.setUpdatedTime(now);
            caseMapper.insert(entity);
            count++;
            duplicateKeys.add(key);
        }
        CaseImportResponse result = new CaseImportResponse();
        result.setImportedCount(count);
        result.setDuplicates(duplicates);
        return result;
    }

    /**
     * XMind 导出用例，按目录树拼装节点结构。
     */
    @Override
    public void exportToXmind(HttpServletResponse response, Long folderId) {
        List<CaseResponse> list = caseMapper.selectPage(0, Integer.MAX_VALUE,
                null, null, null, null, null, null);
        Map<Long, String> folderPathMap = buildFolderPathMap();
        List<Long> exportFolderIds = resolveExportFolderIds(folderId);
        if (!exportFolderIds.isEmpty()) {
            List<CaseResponse> filtered = new ArrayList<>();
            for (CaseResponse item : list) {
                if (item.getFolderId() != null && exportFolderIds.contains(item.getFolderId())) {
                    filtered.add(item);
                }
            }
            list = filtered;
        }
        Map<Long, com.xly.casecontroller.entity.CaseModule> moduleMap = buildModuleMap();
        String rootTitle = "全部模块";
        List<String> rootPathSegments = Collections.emptyList();
        List<String> parentPathSegments = Collections.emptyList();
        if (folderId != null) {
            com.xly.casecontroller.entity.CaseModule rootModule = moduleMap.get(folderId);
            if (rootModule != null && rootModule.getName() != null && !rootModule.getName().isBlank()) {
                rootTitle = rootModule.getName();
                String rootPath = buildPath(rootModule, moduleMap, folderPathMap);
                rootPathSegments = splitPath(rootPath);
                if (rootPathSegments.size() > 1) {
                    parentPathSegments = rootPathSegments.subList(0, rootPathSegments.size() - 1);
                }
            }
        }
        XmindTopic root = new XmindTopic(rootTitle);
        XmindTopic attachRoot = root;
        if (folderId != null && !parentPathSegments.isEmpty()) {
            ParentWrapResult wrapResult = wrapWithParentTopics(root, parentPathSegments);
            root = wrapResult.getRoot();
            attachRoot = wrapResult.getLeaf();
        }
        for (CaseResponse item : list) {
            String modulePath = resolveFolderPath(folderPathMap, item.getFolderId());
            List<String> segments = splitPath(modulePath);
            if (folderId != null && !rootPathSegments.isEmpty()) {
                segments = stripCommonPrefixSegments(segments, rootPathSegments);
            } else {
                int rootIndex = segments.indexOf(rootTitle);
                if (rootIndex >= 0 && rootIndex < segments.size() - 1) {
                    segments = segments.subList(rootIndex + 1, segments.size());
                } else if (rootIndex == segments.size() - 1) {
                    segments = Collections.emptyList();
                }
            }
            XmindTopic moduleNode = attachRoot;
            for (String segment : segments) {
                moduleNode = moduleNode.getOrCreateChild(segment);
            }
            XmindTopic caseTopic = new XmindTopic("TC: " + nullToEmpty(item.getTitle()));
            String marker = resolveMarkerByPriority(item.getPriority());
            if (marker != null) {
                caseTopic.addMarker(marker);
            }
            addFieldChild(caseTopic, "CO", item.getPrecondition());
            addFieldChild(caseTopic, "ST", item.getSteps());
            addFieldChild(caseTopic, "EX", item.getExpectedResult());
            moduleNode.addChild(caseTopic);
        }
        try {
            response.setContentType("application/vnd.xmind.workbook");
            String fileName = "cases_" + System.currentTimeMillis() + ".xmind";
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            writeXmindFile(root, response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException("XMind 导出失败", e);
        }
    }

    /**
     * 读取字符串单元格内容。
     */
    private String getStringCell(Cell cell) {
        if (cell == null) {
            return null;
        }
        return dataFormatter.formatCellValue(cell);
    }

    /**
     * 空值转空字符串，保证导出内容稳定。
     */
    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    /**
     * 构建目录路径映射，用于导出模块路径字段。
     */
    private Map<Long, String> buildFolderPathMap() {
        List<com.xly.casecontroller.entity.CaseModule> modules = caseModuleMapper.selectAll();
        Map<Long, com.xly.casecontroller.entity.CaseModule> moduleMap = new HashMap<>();
        for (com.xly.casecontroller.entity.CaseModule module : modules) {
            moduleMap.put(module.getId(), module);
        }
        Map<Long, String> pathMap = new HashMap<>();
        for (com.xly.casecontroller.entity.CaseModule module : modules) {
            pathMap.put(module.getId(), buildPath(module, moduleMap, pathMap));
        }
        return pathMap;
    }

    /**
     * 构建目录 ID -> 实体映射，便于获取根目录名称。
     */
    private Map<Long, com.xly.casecontroller.entity.CaseModule> buildModuleMap() {
        List<com.xly.casecontroller.entity.CaseModule> modules = caseModuleMapper.selectAll();
        Map<Long, com.xly.casecontroller.entity.CaseModule> moduleMap = new HashMap<>();
        for (com.xly.casecontroller.entity.CaseModule module : modules) {
            moduleMap.put(module.getId(), module);
        }
        return moduleMap;
    }

    /**
     * 去除路径的公共前缀段，保留从当前目录开始的层级。
     */
    private List<String> stripCommonPrefixSegments(List<String> segments, List<String> prefix) {
        if (segments == null || prefix == null || segments.isEmpty()) {
            return segments;
        }
        int index = 0;
        while (index < segments.size() && index < prefix.size()) {
            if (!segments.get(index).equals(prefix.get(index))) {
                break;
            }
            index++;
        }
        return new ArrayList<>(segments.subList(index, segments.size()));
    }

    /**
     * 生成父级节点链条，确保当前目录导出时展示完整父路径。
     */
    private ParentWrapResult wrapWithParentTopics(XmindTopic leafRoot, List<String> parentSegments) {
        XmindTopic current = leafRoot;
        for (int i = parentSegments.size() - 1; i >= 0; i--) {
            XmindTopic parent = new XmindTopic(parentSegments.get(i));
            parent.addChild(current);
            current = parent;
        }
        ParentWrapResult result = new ParentWrapResult();
        result.root = current;
        result.leaf = leafRoot;
        return result;
    }

    /**
     * 父级包装结果，root 为最上层节点，leaf 为当前目录节点。
     */
    private static class ParentWrapResult {
        private XmindTopic root;
        private XmindTopic leaf;

        public XmindTopic getRoot() {
            return root;
        }

        public XmindTopic getLeaf() {
            return leaf;
        }
    }

    /**
     * 获取指定目录及其所有子目录 ID 列表，用于导出过滤。
     */
    private List<Long> resolveExportFolderIds(Long folderId) {
        if (folderId == null) {
            return java.util.Collections.emptyList();
        }
        List<com.xly.casecontroller.entity.CaseModule> modules = caseModuleMapper.selectAll();
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (com.xly.casecontroller.entity.CaseModule module : modules) {
            Long parentId = module.getParentId();
            if (parentId == null) {
                continue;
            }
            childrenMap.computeIfAbsent(parentId, key -> new ArrayList<>()).add(module.getId());
        }
        List<Long> result = new ArrayList<>();
        java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
        queue.add(folderId);
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            result.add(current);
            List<Long> children = childrenMap.get(current);
            if (children != null) {
                queue.addAll(children);
            }
        }
        return result;
    }

    /**
     * 递归计算目录路径，使用缓存避免重复计算。
     */
    private String buildPath(com.xly.casecontroller.entity.CaseModule module,
                             Map<Long, com.xly.casecontroller.entity.CaseModule> moduleMap,
                             Map<Long, String> cache) {
        if (module == null) {
            return "";
        }
        String cached = cache.get(module.getId());
        if (cached != null) {
            return cached;
        }
        Long parentId = module.getParentId();
        if (parentId == null || parentId == 0) {
            String path = nullToEmpty(module.getName());
            cache.put(module.getId(), path);
            return path;
        }
        com.xly.casecontroller.entity.CaseModule parent = moduleMap.get(parentId);
        String parentPath = buildPath(parent, moduleMap, cache);
        String path = parentPath.isBlank() ? nullToEmpty(module.getName()) : parentPath + "/" + nullToEmpty(module.getName());
        cache.put(module.getId(), path);
        return path;
    }

    /**
     * 根据目录 ID 获取完整路径，若无目录则返回空字符串。
     */
    private String resolveFolderPath(Map<Long, String> pathMap, Long folderId) {
        if (folderId == null) {
            return "";
        }
        String path = pathMap.get(folderId);
        return path == null ? "" : path;
    }

    /**
     * 解析 XMind 文件并提取用例条目。
     */
    private List<XmindCaseItem> parseXmindCases(MultipartFile file, boolean includeRoot) {
        try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {
            byte[] contentBytes = null;
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();
                if (entryName.endsWith("content.json")) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    int len;
                    while ((len = zis.read(buffer)) > -1) {
                        bos.write(buffer, 0, len);
                    }
                    contentBytes = bos.toByteArray();
                    break;
                }
            }
            if (contentBytes == null) {
                return Collections.emptyList();
            }
            JsonNode rootNode = objectMapper.readTree(new String(contentBytes, StandardCharsets.UTF_8));
            XmindTopic rootTopic = parseRootTopic(rootNode);
            if (rootTopic == null) {
                return Collections.emptyList();
            }
            List<XmindCaseItem> items = new ArrayList<>();
            if (includeRoot) {
                collectXmindCases(rootTopic, new ArrayList<>(), items, true);
            } else {
                for (XmindTopic child : rootTopic.getChildren()) {
                    collectXmindCases(child, new ArrayList<>(), items, true);
                }
            }
            return items;
        } catch (IOException e) {
            throw new RuntimeException("XMind 解析失败", e);
        }
    }

    /**
     * 解析 XMind 根节点，兼容单 Sheet/多 Sheet 格式。
     */
    private XmindTopic parseRootTopic(JsonNode rootNode) {
        if (rootNode == null) {
            return null;
        }
        if (rootNode.isArray() && !rootNode.isEmpty()) {
            JsonNode sheetNode = rootNode.get(0);
            JsonNode rootTopicNode = sheetNode.path("rootTopic");
            return parseTopic(rootTopicNode);
        }
        JsonNode rootTopicNode = rootNode.path("rootTopic");
        if (!rootTopicNode.isMissingNode()) {
            return parseTopic(rootTopicNode);
        }
        return null;
    }

    /**
     * 递归解析 Topic 节点。
     */
    private XmindTopic parseTopic(JsonNode node) {
        if (node == null || node.isMissingNode()) {
            return null;
        }
        String title = node.path("title").asText("");
        XmindTopic topic = new XmindTopic(title);
        JsonNode markers = node.path("markers");
        if (markers.isArray()) {
            for (JsonNode marker : markers) {
                if (marker.isObject()) {
                    String markerId = marker.path("markerId").asText(null);
                    if (markerId != null && !markerId.isBlank()) {
                        topic.addMarker(markerId);
                    }
                } else if (marker.isTextual()) {
                    topic.addMarker(marker.asText());
                }
            }
        }
        JsonNode markerRefs = node.path("marker-refs");
        if (markerRefs.isArray()) {
            for (JsonNode marker : markerRefs) {
                if (marker.isTextual()) {
                    topic.addMarker(marker.asText());
                } else if (marker.isObject()) {
                    String markerId = marker.path("markerId").asText(null);
                    if (markerId != null && !markerId.isBlank()) {
                        topic.addMarker(markerId);
                    }
                }
            }
        }
        JsonNode childrenNode = node.path("children").path("attached");
        if (childrenNode.isArray()) {
            for (JsonNode childNode : childrenNode) {
                XmindTopic child = parseTopic(childNode);
                if (child != null) {
                    topic.addChild(child);
                }
            }
        }
        return topic;
    }

    /**
     * 收集 XMind 用例节点，并构建模块路径。
     */
    private void collectXmindCases(XmindTopic topic, List<String> path, List<XmindCaseItem> items, boolean includeSelf) {
        if (topic == null) {
            return;
        }
        String title = topic.getTitle() == null ? "" : topic.getTitle().trim();
        if (isCaseTopic(title)) {
            String caseTitle = trimPrefix(title, "TC");
            String modulePath = String.join("/", path);
            String priority = resolvePriorityFromMarkers(topic.getMarkers());
            XmindCaseItem item = new XmindCaseItem();
            item.setModulePath(modulePath);
            item.setTitle(caseTitle);
            item.setPriority(priority);
            item.setType("功能");
            item.setPrecondition(findChildValue(topic, "CO"));
            item.setSteps(findChildValue(topic, "ST"));
            item.setExpectedResult(findChildValue(topic, "EX"));
            items.add(item);
            return;
        }
        if (includeSelf && !title.isBlank()) {
            path.add(title);
        }
        for (XmindTopic child : topic.getChildren()) {
            collectXmindCases(child, path, items, true);
        }
        if (includeSelf && !title.isBlank()) {
            path.remove(path.size() - 1);
        }
    }

    /**
     * 查找用例子节点的字段内容，如 CO/ST/EX。
     */
    private String findChildValue(XmindTopic topic, String prefix) {
        for (XmindTopic child : topic.getChildren()) {
            String title = child.getTitle() == null ? "" : child.getTitle().trim();
            if (title.startsWith(prefix + ":") || title.startsWith(prefix + "：")) {
                String value = title.substring(prefix.length() + 1).trim();
                return normalizeNumberedTextForImport(value);
            }
        }
        return null;
    }

    /**
     * 判断当前节点是否为用例节点。
     */
    private boolean isCaseTopic(String title) {
        return title.startsWith("TC:") || title.startsWith("TC：");
    }

    /**
     * 去除 TC/CO 等前缀并返回内容。
     */
    private String trimPrefix(String title, String prefix) {
        if (title == null) {
            return "";
        }
        if (title.startsWith(prefix + ":")) {
            return title.substring(prefix.length() + 1).trim();
        }
        if (title.startsWith(prefix + "：")) {
            return title.substring(prefix.length() + 1).trim();
        }
        return title.trim();
    }

    /**
     * 根据 XMind 标记解析优先级。
     */
    private String resolvePriorityFromMarkers(List<String> markers) {
        if (markers == null) {
            return null;
        }
        for (String marker : markers) {
            if (marker == null) {
                continue;
            }
            if (marker.startsWith("priority-")) {
                String index = marker.substring("priority-".length());
                if ("1".equals(index)) {
                    return "P0";
                }
                if ("2".equals(index)) {
                    return "P1";
                }
                if ("3".equals(index)) {
                    return "P2";
                }
                if ("4".equals(index)) {
                    return "P3";
                }
            }
        }
        return null;
    }

    /**
     * 根据优先级生成 XMind 标记值。
     */
    private String resolveMarkerByPriority(String priority) {
        if (priority == null) {
            return null;
        }
        switch (priority) {
            case "P0":
                return "priority-1";
            case "P1":
                return "priority-2";
            case "P2":
                return "priority-3";
            case "P3":
                return "priority-4";
            default:
                return null;
        }
    }

    /**
     * 添加 CO/ST/EX 子节点。
     */
    private void addFieldChild(XmindTopic parent, String prefix, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        String formatted = formatNumberedTextForExport(value);
        parent.addChild(new XmindTopic(prefix + ": " + formatted));
    }

    /**
     * 导出时将序号内容换行展示，提升可读性。
     */
    private String formatNumberedTextForExport(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        String trimmed = value.trim();
        boolean startsWithNumber = Pattern.compile("^(\\d+\\.|\\d+、|（\\d+）)").matcher(trimmed).find();
        List<Integer> positions = new ArrayList<>();
        Matcher matcher = Pattern.compile("(^|\\s)(\\d+\\.|\\d+、|（\\d+）)").matcher(trimmed);
        while (matcher.find()) {
            positions.add(matcher.start(2));
        }
        if (positions.size() <= 1) {
            return startsWithNumber ? "\n" + trimmed : trimmed;
        }
        StringBuilder builder = new StringBuilder(trimmed);
        int offset = 0;
        for (int i = 1; i < positions.size(); i++) {
            int insertPos = positions.get(i) + offset;
            if (insertPos > 0 && builder.charAt(insertPos - 1) == ' ') {
                builder.deleteCharAt(insertPos - 1);
                insertPos -= 1;
                offset -= 1;
            }
            builder.insert(insertPos, "\n");
            offset += 1;
        }
        if (startsWithNumber) {
            builder.insert(0, "\n");
        }
        return builder.toString();
    }

    /**
     * 导入时将序号换行内容拼接，避免前端展示断裂。
     */
    private String normalizeNumberedTextForImport(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.replace("\r\n", " ").replace("\n", " ").trim();
        return normalized.replaceAll("\\s{2,}", " ");
    }

    /**
     * 拆分模块路径为层级列表。
     */
    private List<String> splitPath(String path) {
        if (path == null || path.isBlank()) {
            return Collections.emptyList();
        }
        String[] parts = path.split("/");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String trimmed = part.trim();
            if (!trimmed.isBlank()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    /**
     * 写入 XMind 文件。
     */
    private void writeXmindFile(XmindTopic rootTopic, OutputStream outputStream) throws IOException {
        Map<String, Object> sheet = new LinkedHashMap<>();
        sheet.put("id", UUID.randomUUID().toString());
        sheet.put("revisionId", UUID.randomUUID().toString());
        sheet.put("class", "sheet");
        sheet.put("rootTopic", rootTopic.toMap(true));
        sheet.put("title", rootTopic.getTitle());
        sheet.put("topicOverlapping", "overlap");
        List<Map<String, Object>> extensions = new ArrayList<>();
        Map<String, Object> extension = new LinkedHashMap<>();
        extension.put("provider", "org.xmind.ui.skeleton.structure.style");
        Map<String, Object> extContent = new LinkedHashMap<>();
        extContent.put("centralTopic", "org.xmind.ui.logic.right");
        extension.put("content", extContent);
        extensions.add(extension);
        sheet.put("extensions", extensions);
        List<Object> content = new ArrayList<>();
        content.add(sheet);
        String contentJson = objectMapper.writeValueAsString(content);
        String metadataJson = "{\"dataStructureVersion\":\"2\",\"creator\":{\"name\":\"CaseController\",\"version\":\"1.0\"},"
                + "\"layoutEngineVersion\":\"4\"}";
        String manifestJson = "{\"file-entries\":{\"content.json\":{},\"metadata.json\":{},"
                + "\"Thumbnails/thumbnail.png\":{}}}";
        byte[] thumbnailBytes = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGNgYAAAAAMAASsJTYQAAAAASUVORK5CYII=");
        try (ZipOutputStream zos = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            ZipEntry contentEntry = new ZipEntry("content.json");
            zos.putNextEntry(contentEntry);
            zos.write(contentJson.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            ZipEntry metadataEntry = new ZipEntry("metadata.json");
            zos.putNextEntry(metadataEntry);
            zos.write(metadataJson.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            ZipEntry manifestEntry = new ZipEntry("manifest.json");
            zos.putNextEntry(manifestEntry);
            zos.write(manifestJson.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            ZipEntry thumbnailEntry = new ZipEntry("Thumbnails/thumbnail.png");
            zos.putNextEntry(thumbnailEntry);
            zos.write(thumbnailBytes);
            zos.closeEntry();
        }
    }

    /**
     * ??????????????? ID?
     */
    private Long resolveFolderIdByPath(String modulePath, Long baseFolderId, java.time.LocalDateTime now) {
        String path = modulePath == null ? "" : modulePath.trim();
        java.util.List<com.xly.casecontroller.entity.CaseModule> modules = caseModuleMapper.selectAll();
        java.util.Map<String, Long> keyToId = new java.util.HashMap<>();
        for (com.xly.casecontroller.entity.CaseModule module : modules) {
            keyToId.put(buildFolderKey(module.getParentId(), module.getName()), module.getId());
        }
        if (path.isBlank()) {
            return baseFolderId;
        }
        String[] parts = path.split("/");
        Long parentId = baseFolderId;
        for (String part : parts) {
            String name = part == null ? "" : part.trim();
            if (name.isBlank()) {
                continue;
            }
            String key = buildFolderKey(parentId, name);
            Long currentId = keyToId.get(key);
            if (currentId == null) {
                com.xly.casecontroller.entity.CaseModule module = new com.xly.casecontroller.entity.CaseModule();
                module.setName(name);
                module.setParentId(parentId);
                module.setSort(0);
                module.setCreatedTime(now);
                caseModuleMapper.insert(module);
                currentId = module.getId();
                keyToId.put(key, currentId);
            }
            parentId = currentId;
        }
        return parentId;
    }

    /**
     * ??????????
     */
    private String buildFolderKey(Long parentId, String name) {
        return (parentId == null ? "null" : parentId.toString()) + "::" + nullToEmpty(name);
    }

    /**
     * ????????
     */
    private CaseImportDuplicate buildDuplicate(String modulePath, String title) {
        CaseImportDuplicate duplicate = new CaseImportDuplicate();
        duplicate.setModulePath(modulePath == null ? "" : modulePath.trim());
        duplicate.setTitle(title == null ? "" : title.trim());
        return duplicate;
    }

    /**
     * XMind 导入临时对象。
     */
    private static class XmindCaseItem {
        private String modulePath;
        private String title;
        private String priority;
        private String type;
        private String precondition;
        private String steps;
        private String expectedResult;

        public String getModulePath() {
            return modulePath;
        }

        public void setModulePath(String modulePath) {
            this.modulePath = modulePath;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getPrecondition() {
            return precondition;
        }

        public void setPrecondition(String precondition) {
            this.precondition = precondition;
        }

        public String getSteps() {
            return steps;
        }

        public void setSteps(String steps) {
            this.steps = steps;
        }

        public String getExpectedResult() {
            return expectedResult;
        }

        public void setExpectedResult(String expectedResult) {
            this.expectedResult = expectedResult;
        }
    }

    /**
     * XMind 节点对象。
     */
    private static class XmindTopic {
        private final String id;
        private final String title;
        private final List<String> markers = new ArrayList<>();
        private final List<XmindTopic> children = new ArrayList<>();

        public XmindTopic(String title) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        public List<String> getMarkers() {
            return markers;
        }

        public void addMarker(String marker) {
            if (marker == null || marker.isBlank()) {
                return;
            }
            markers.add(marker);
        }

        public List<XmindTopic> getChildren() {
            return children;
        }

        public void addChild(XmindTopic child) {
            if (child != null) {
                children.add(child);
            }
        }

        public XmindTopic getOrCreateChild(String name) {
            for (XmindTopic child : children) {
                if (child.title.equals(name)) {
                    return child;
                }
            }
            XmindTopic created = new XmindTopic(name);
            children.add(created);
            return created;
        }

        public Map<String, Object> toMap(boolean root) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", id);
            map.put("class", "topic");
            map.put("title", title);
            if (!markers.isEmpty()) {
                List<Map<String, String>> markerRefs = new ArrayList<>();
                for (String marker : markers) {
                    Map<String, String> markerEntry = new LinkedHashMap<>();
                    markerEntry.put("markerId", marker);
                    markerRefs.add(markerEntry);
                }
                map.put("markers", markerRefs);
            }
            if (!children.isEmpty()) {
                List<Map<String, Object>> attached = new ArrayList<>();
                for (XmindTopic child : children) {
                    attached.add(child.toMap(false));
                }
                Map<String, Object> childrenMap = new LinkedHashMap<>();
                childrenMap.put("attached", attached);
                map.put("children", childrenMap);
            }
            if (root) {
                map.put("structureClass", "org.xmind.ui.logic.right");
            }
            return map;
        }
    }
}
