package com.xly.casecontroller.mapper;

import com.xly.casecontroller.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper，负责用户数据访问。
 */
public interface UserMapper {

    /**
     * 根据用户名查询用户信息，用于登录校验。
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据用户 ID 查询用户信息。
     */
    User selectById(@Param("id") Long id);

    /**
     * 查询全部用户列表，用于下拉选择。
     */
    List<User> selectAll();

    /**
     * 查询启用用户列表。
     */
    List<User> selectEnabled();

    /**
     * 新增用户。
     */
    int insert(User user);

    /**
     * 更新用户基础信息。
     */
    int updateBase(User user);

    /**
     * 更新用户密码。
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 删除用户。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 分页查询员工管理列表。
     */
    List<User> selectManagePage(@Param("offset") int offset,
                                @Param("size") int size,
                                @Param("keyword") String keyword,
                                @Param("status") String status);

    /**
     * 统计员工管理列表数量。
     */
    long countManage(@Param("keyword") String keyword, @Param("status") String status);

    /**
     * 根据用户名统计数量。
     */
    int countByUsername(@Param("username") String username);

    /**
     * 根据用户名统计数量（排除指定 ID）。
     */
    int countByUsernameExcludeId(@Param("username") String username, @Param("id") Long id);
}
