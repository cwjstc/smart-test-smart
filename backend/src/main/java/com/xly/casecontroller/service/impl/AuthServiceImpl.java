package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.dto.AuthRegisterRequest;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import com.xly.casecontroller.service.AuthService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录鉴权实现，使用内存 token 保存登录态。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, User> tokenStore = new ConcurrentHashMap<>();

    /**
     * 构造服务并注入用户 Mapper 与密码编码器。
     */
    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 校验用户名密码并生成 token。
     */
    @Override
    public AuthLoginResponse login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        if (password == null || user.getPassword() == null
                || !passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, user);
        return new AuthLoginResponse(token, user.getId(), user.getName());
    }

    /**
     * 自助注册：校验账号唯一性、加密密码并直接签发 token。
     */
    @Override
    public AuthLoginResponse register(AuthRegisterRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String password = request.getPassword();
        String name = request.getName() == null ? "" : request.getName().trim();
        if (username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("账号或密码不能为空");
        }
        if (name.isBlank()) {
            name = username;
        }
        if (userMapper.countByUsername(username) > 0) {
            throw new IllegalArgumentException("账号已存在，请直接登录");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setStatus("ENABLED");
        user.setCreatedTime(LocalDateTime.now());
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("账号已存在，请直接登录");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, user);
        return new AuthLoginResponse(token, user.getId(), user.getName());
    }

    /**
     * 根据 token 获取用户信息，用于拦截器校验。
     */
    @Override
    public User getUserByToken(String token) {
        return tokenStore.get(token);
    }
}
