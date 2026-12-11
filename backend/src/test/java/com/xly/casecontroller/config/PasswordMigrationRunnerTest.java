package com.xly.casecontroller.config;

import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 密码迁移器单元测试，验证仅明文密码会被就地升级为 BCrypt。
 */
@ExtendWith(MockitoExtension.class)
class PasswordMigrationRunnerTest {

    @Mock
    private UserMapper userMapper;

    @Test
    void run_shouldMigrateOnlyPlaintextPasswords() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        User plain = user(1L, "123456");
        User alreadyHashed = user(2L, encoder.encode("888888"));
        when(userMapper.selectAll()).thenReturn(Arrays.asList(plain, alreadyHashed));

        new PasswordMigrationRunner(userMapper, encoder).run(null);

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(userMapper).updatePassword(eq(1L), hashCaptor.capture());
        assertThat(hashCaptor.getValue()).startsWith("$2");
        assertThat(encoder.matches("123456", hashCaptor.getValue())).isTrue();
        verify(userMapper, never()).updatePassword(eq(2L), org.mockito.ArgumentMatchers.anyString());
    }

    private User user(Long id, String password) {
        User user = new User();
        user.setId(id);
        user.setPassword(password);
        return user;
    }
}
