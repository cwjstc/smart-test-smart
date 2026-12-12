package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.AuthLoginResponse;
import com.xly.casecontroller.dto.AuthRegisterRequest;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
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

    @Test
    void register_shouldCreateEnabledUserWithEncodedPasswordAndToken() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("new_user");
        request.setPassword("secret123");
        request.setName("新用户");
        when(userMapper.countByUsername("new_user")).thenReturn(0);

        AuthLoginResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).hasSize(32);
        assertThat(response.getName()).isEqualTo("新用户");
        assertThat(authService.getUserByToken(response.getToken())).isNotNull();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("new_user");
        assertThat(saved.getStatus()).isEqualTo("ENABLED");
        assertThat(saved.getPassword()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", saved.getPassword())).isTrue();
    }

    @Test
    void register_shouldUseUsernameAsName_whenNameBlank() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("demo_user");
        request.setPassword("secret123");
        request.setName("  ");
        when(userMapper.countByUsername("demo_user")).thenReturn(0);

        AuthLoginResponse response = authService.register(request);

        assertThat(response.getName()).isEqualTo("demo_user");
    }

    @Test
    void register_shouldRejectDuplicateUsername() {
        AuthRegisterRequest request = new AuthRegisterRequest();
        request.setUsername("zyd");
        request.setPassword("secret123");
        when(userMapper.countByUsername("zyd")).thenReturn(1);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("账号已存在，请直接登录");
    }
}
