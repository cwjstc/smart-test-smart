package com.xly.casecontroller.service;

import com.xly.casecontroller.dto.UserCreateRequest;
import com.xly.casecontroller.dto.UserDetailResponse;
import com.xly.casecontroller.dto.UserManageListResponse;
import com.xly.casecontroller.dto.UserPasswordResetRequest;
import com.xly.casecontroller.dto.UserSimpleResponse;
import com.xly.casecontroller.dto.UserStatusUpdateRequest;
import com.xly.casecontroller.dto.UserUpdateRequest;

import java.util.List;

/**
 * 用户服务，提供用户基础查询与管理能力。
 */
public interface UserService {

    /**
     * 查询用户列表用于下拉选择。
     */
    List<UserSimpleResponse> listUsers(boolean includeDisabled);

    /**
     * 新增员工。
     */
    UserDetailResponse createUser(UserCreateRequest request);

    /**
     * 更新员工信息（不改密码）。
     */
    UserDetailResponse updateUser(Long id, UserUpdateRequest request);

    /**
     * 重置员工密码。
     */
    void resetPassword(Long id, UserPasswordResetRequest request);

    /**
     * 查询员工详情。
     */
    UserDetailResponse getUserDetail(Long id);

    /**
     * 查询员工管理列表。
     */
    UserManageListResponse listManage(int page, int size, String keyword, String status);

    /**
     * 删除员工。
     */
    void deleteUser(Long id);

    /**
     * 更新员工状态。
     */
    UserDetailResponse updateStatus(Long id, UserStatusUpdateRequest request);
}
