package com.xly.casecontroller.controller;

import com.xly.casecontroller.common.ApiResponse;
import com.xly.casecontroller.dto.UserCreateRequest;
import com.xly.casecontroller.dto.UserDetailResponse;
import com.xly.casecontroller.dto.UserManageListResponse;
import com.xly.casecontroller.dto.UserPasswordResetRequest;
import com.xly.casecontroller.dto.UserSimpleResponse;
import com.xly.casecontroller.dto.UserStatusUpdateRequest;
import com.xly.casecontroller.dto.UserUpdateRequest;
import com.xly.casecontroller.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器，提供员工管理与下拉选择接口。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    /**
     * 构造控制器并注入用户服务。
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 查询用户列表，用于负责人/执行人选择。
     * includeDisabled=true 时返回全部用户，用于兼容历史行为。
     */
    @GetMapping
    public ApiResponse<List<UserSimpleResponse>> listUsers(@RequestParam(defaultValue = "true") boolean includeDisabled) {
        return ApiResponse.success(userService.listUsers(includeDisabled));
    }

    /**
     * 新增员工。
     */
    @PostMapping
    public ApiResponse<UserDetailResponse> createUser(@Valid @RequestBody UserCreateRequest request, HttpServletResponse response) {
        UserDetailResponse created = userService.createUser(request);
        if (created == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("用户名重复或参数不合法");
        }
        return ApiResponse.success(created);
    }

    /**
     * 修改员工（不改密码）。
     */
    @PutMapping("/{id}")
    public ApiResponse<UserDetailResponse> updateUser(@PathVariable Long id,
                                                      @Valid @RequestBody UserUpdateRequest request,
                                                      HttpServletResponse response) {
        UserDetailResponse updated = userService.updateUser(id, request);
        if (updated == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("用户不存在或参数不合法");
        }
        return ApiResponse.success(updated);
    }

    /**
     * 重置密码。
     */
    @PutMapping("/{id}/password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id,
                                           @Valid @RequestBody UserPasswordResetRequest request,
                                           HttpServletResponse response) {
        UserDetailResponse existing = userService.getUserDetail(id);
        if (existing == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("用户不存在");
        }
        if (request == null || request.getPassword() == null || request.getPassword().isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("密码不能为空");
        }
        userService.resetPassword(id, request);
        return ApiResponse.success(null);
    }

    /**
     * 查询员工管理列表。
     */
    @GetMapping("/manage")
    public ApiResponse<UserManageListResponse> listManage(@RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          @RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status) {
        return ApiResponse.success(userService.listManage(page, size, keyword, status));
    }

    /**
     * 查询员工详情。
     */
    @GetMapping("/{id}")
    public ApiResponse<UserDetailResponse> getDetail(@PathVariable Long id, HttpServletResponse response) {
        UserDetailResponse detail = userService.getUserDetail(id);
        if (detail == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("用户不存在");
        }
        return ApiResponse.success(detail);
    }

    /**
     * 删除员工。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id, HttpServletResponse response) {
        try {
            userService.deleteUser(id);
        } catch (IllegalStateException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error(ex.getMessage());
        }
        return ApiResponse.success(null);
    }

    /**
     * 更新员工状态。
     */
    @PutMapping("/{id}/status")
    public ApiResponse<UserDetailResponse> updateStatus(@PathVariable Long id,
                                                        @Valid @RequestBody UserStatusUpdateRequest request,
                                                        HttpServletResponse response) {
        if (request == null || request.getStatus() == null || request.getStatus().isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("状态不能为空");
        }
        UserDetailResponse updated = userService.updateStatus(id, request);
        if (updated == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return ApiResponse.error("用户不存在或状态不合法");
        }
        return ApiResponse.success(updated);
    }
}
