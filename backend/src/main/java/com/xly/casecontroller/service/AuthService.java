package com.xly.casecontroller.service;

import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.dto.AuthRegisterRequest;
import com.xly.casecontroller.entity.User;

/**
 * 登录鉴权服务，负责用户校验与 token 管理。
 */
public interface AuthService {

    /**
     * 用户登录并生成 token。
     */
    AuthLoginResponse login(String username, String password);

    /**
     * 自助注册并直接返回登录 token。
     */
    AuthLoginResponse register(AuthRegisterRequest request);

    /**
     * 根据 token 解析用户信息。
     */
    User getUserByToken(String token);
}
