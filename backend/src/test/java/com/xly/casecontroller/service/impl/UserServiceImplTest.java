package com.xly.casecontroller.service.impl;

import com.xly.casecontroller.dto.UserCreateRequest;
import com.xly.casecontroller.dto.UserDetailResponse;
import com.xly.casecontroller.dto.UserPasswordResetRequest;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import com.xly.casecontroller.mapper.UserReferenceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 员工服务单元测试，重点验证密码写入前必须经过 BCrypt 编码。
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserReferenceMapper userReferenceMapper;

    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserServiceImpl(userMapper, userReferenceMapper, passwordEncoder);
    }

    @Test
    void createUser_shouldStoreBcryptHash() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("newuser");
        request.setPassword("123456");
        request.setName("新用户");
        request.setStatus("ENABLED");
        when(userMapper.countByUsername("newuser")).thenReturn(0);

        UserDetailResponse response = userService.createUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        String stored = captor.getValue().getPassword();
        assertThat(response).isNotNull();
        assertThat(stored).isNotEqualTo("123456");
        assertThat(passwordEncoder.matches("123456", stored)).isTrue();
    }

    @Test
    void createUser_shouldRejectDuplicateUsername() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("dup");
        request.setPassword("123456");
        request.setName("重复");
        request.setStatus("ENABLED");
        when(userMapper.countByUsername("dup")).thenReturn(1);

        assertThat(userService.createUser(request)).isNull();
        verify(userMapper, never()).insert(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createUser_shouldRejectBlankPassword() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("blank");
        request.setPassword("   ");
        request.setName("空密码");
        request.setStatus("ENABLED");

        assertThat(userService.createUser(request)).isNull();
    }

    @Test
    void resetPassword_shouldStoreBcryptHash() {
        UserPasswordResetRequest request = new UserPasswordResetRequest();
        request.setPassword("newpass123");
        when(userMapper.updatePassword(eq(1L), anyString())).thenReturn(1);

        userService.resetPassword(1L, request);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(userMapper).updatePassword(eq(1L), captor.capture());
        assertThat(captor.getValue()).isNotEqualTo("newpass123");
        assertThat(passwordEncoder.matches("newpass123", captor.getValue())).isTrue();
    }
}
