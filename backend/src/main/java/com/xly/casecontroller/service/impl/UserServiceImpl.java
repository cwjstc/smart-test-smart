package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.context.UserContext;
import com.xly.casecontroller.dto.UserCreateRequest;
import com.xly.casecontroller.dto.UserDetailResponse;
import com.xly.casecontroller.dto.UserListItemResponse;
import com.xly.casecontroller.dto.UserManageListResponse;
import com.xly.casecontroller.dto.UserPasswordResetRequest;
import com.xly.casecontroller.dto.UserSimpleResponse;
import com.xly.casecontroller.dto.UserStatusUpdateRequest;
import com.xly.casecontroller.dto.UserUpdateRequest;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import com.xly.casecontroller.mapper.UserReferenceMapper;
import com.xly.casecontroller.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户服务实现，负责员工管理与下拉查询。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserReferenceMapper userReferenceMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 构造服务并注入 Mapper 与密码编码器。
     */
    public UserServiceImpl(UserMapper userMapper,
                           UserReferenceMapper userReferenceMapper,
                           PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userReferenceMapper = userReferenceMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 查询用户列表并转换为简化响应。
     */
    @Override
    public List<UserSimpleResponse> listUsers(boolean includeDisabled) {
        List<User> users = includeDisabled ? userMapper.selectAll() : userMapper.selectEnabled();
        List<UserSimpleResponse> result = new ArrayList<>();
        for (User user : users) {
            result.add(new UserSimpleResponse(user.getId(), user.getName()));
        }
        return result;
    }

    /**
     * 新增员工并校验用户名唯一性与必填字段。
     */
    @Override
    public UserDetailResponse createUser(UserCreateRequest request) {
        if (request == null) {
            return null;
        }
        String username = safeTrim(request.getUsername());
        String password = safeTrim(request.getPassword());
        String name = safeTrim(request.getName());
        if (username == null || username.isBlank() || password == null || password.isBlank() || name == null || name.isBlank()) {
            return null;
        }
        if (!isValidStatusInput(request.getStatus())) {
            return null;
        }
        int exists = userMapper.countByUsername(username);
        if (exists > 0) {
            return null;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setStatus(normalizeStatus(request.getStatus()));
        user.setCreatedTime(LocalDateTime.now());
        userMapper.insert(user);
        return toDetail(user);
    }

    /**
     * 更新员工信息（不修改密码）。
     */
    @Override
    public UserDetailResponse updateUser(Long id, UserUpdateRequest request) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        boolean changed = false;
        if (request.getName() != null) {
            existing.setName(request.getName());
            changed = true;
        }
        if (request.getStatus() != null) {
            if (!isValidStatusInput(request.getStatus())) {
                return null;
            }
            existing.setStatus(normalizeStatus(request.getStatus()));
            changed = true;
        }
        if (!changed) {
            return toDetail(existing);
        }
        userMapper.updateBase(existing);
        return toDetail(existing);
    }

    /**
     * 重置员工密码。
     */
    @Override
    public void resetPassword(Long id, UserPasswordResetRequest request) {
        if (request == null || request.getPassword() == null || request.getPassword().isBlank()) {
            return;
        }
        userMapper.updatePassword(id, passwordEncoder.encode(request.getPassword()));
    }

    /**
     * 查询员工详情。
     */
    @Override
    public UserDetailResponse getUserDetail(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        return toDetail(user);
    }

    /**
     * 查询员工管理列表。
     */
    @Override
    public UserManageListResponse listManage(int page, int size, String keyword, String status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;
        String normalizedStatus = normalizeStatusFilter(status);
        List<User> users = userMapper.selectManagePage(offset, safeSize, keyword, normalizedStatus);
        long total = userMapper.countManage(keyword, normalizedStatus);
        List<UserListItemResponse> items = new ArrayList<>();
        for (User user : users) {
            UserListItemResponse item = new UserListItemResponse();
            item.setId(user.getId());
            item.setUsername(user.getUsername());
            item.setName(user.getName());
            item.setStatus(normalizeStatus(user.getStatus()));
            item.setCreatedTime(user.getCreatedTime());
            items.add(item);
        }
        UserManageListResponse response = new UserManageListResponse();
        response.setTotal(total);
        response.setItems(items);
        return response;
    }

    /**
     * 删除员工，存在引用或删除自己时禁止删除。
     */
    @Override
    public void deleteUser(Long id) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            throw new IllegalStateException("用户不存在");
        }
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new IllegalStateException("禁止删除当前登录用户");
        }
        long references = userReferenceMapper.countCaseReferences(id)
                + userReferenceMapper.countCommentReferences(id)
                + userReferenceMapper.countPlanReferences(id)
                + userReferenceMapper.countPlanCaseReferences(id);
        if (references > 0) {
            throw new IllegalStateException("用户已被业务数据引用，禁止删除，可改为禁用");
        }
        userMapper.deleteById(id);
    }

    /**
     * 更新员工状态。
     */
    @Override
    public UserDetailResponse updateStatus(Long id, UserStatusUpdateRequest request) {
        User existing = userMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        if (!isValidStatusInput(request.getStatus())) {
            return null;
        }
        existing.setStatus(normalizeStatus(request.getStatus()));
        userMapper.updateBase(existing);
        return toDetail(existing);
    }

    /**
     * 转换为详情响应，避免返回密码。
     */
    private UserDetailResponse toDetail(User user) {
        UserDetailResponse response = new UserDetailResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setStatus(normalizeStatus(user.getStatus()));
        response.setCreatedTime(user.getCreatedTime());
        return response;
    }

    /**
     * 统一状态取值为 ENABLED/DISABLED，兼容旧值。
     */
    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ENABLED";
        }
        if ("启用".equals(status)) {
            return "ENABLED";
        }
        if ("禁用".equals(status)) {
            return "DISABLED";
        }
        return status;
    }

    /**
     * 校验状态输入合法性，仅允许 ENABLED/DISABLED 或中文兼容值。
     */
    private boolean isValidStatusInput(String status) {
        if (status == null || status.isBlank()) {
            return true;
        }
        return "ENABLED".equals(status) || "DISABLED".equals(status) || "启用".equals(status) || "禁用".equals(status);
    }

    /**
     * 状态筛选参数规范化，空值保持为空。
     */
    private String normalizeStatusFilter(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return normalizeStatus(status);
    }

    /**
     * 去除首尾空格，兼容空值。
     */
    private String safeTrim(String value) {
        return value == null ? null : value.trim();
    }
}
