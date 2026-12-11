package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * 登录服务单元测试，验证 BCrypt 密码校验与 token 生成逻辑。
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(userMapper, passwordEncoder);
    }

    private User existingUser(String rawPassword) {
        User user = new User();
        user.setId(1L);
        user.setUsername("zyd");
        user.setName("ZYD");
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus("ENABLED");
        return user;
    }

    @Test
    void login_shouldReturnToken_whenPasswordMatches() {
        when(userMapper.selectByUsername("zyd")).thenReturn(existingUser("123456"));

        AuthLoginResponse response = authService.login("zyd", "123456");

        assertThat(response).isNotNull();
        assertThat(response.getToken()).hasSize(32);
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("ZYD");
        assertThat(authService.getUserByToken(response.getToken())).isNotNull();
    }

    @Test
    void login_shouldReturnNull_whenPasswordWrong() {
        when(userMapper.selectByUsername("zyd")).thenReturn(existingUser("123456"));

        assertThat(authService.login("zyd", "wrong-password")).isNull();
    }

    @Test
    void login_shouldReturnNull_whenUserNotFound() {
        when(userMapper.selectByUsername("ghost")).thenReturn(null);

        assertThat(authService.login("ghost", "123456")).isNull();
    }

    @Test
    void login_shouldReturnNull_whenPasswordIsNull() {
        when(userMapper.selectByUsername("zyd")).thenReturn(existingUser("123456"));

        assertThat(authService.login("zyd", null)).isNull();
    }
}
