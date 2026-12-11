package com.xly.casecontroller.config;

import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时把历史明文密码就地升级为 BCrypt 哈希，保证旧账号仍可登录且库中不再存明文。
 */
@Component
public class PasswordMigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordMigrationRunner.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 构造迁移器，注入用户 Mapper 与密码编码器。
     */
    public PasswordMigrationRunner(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 扫描全部用户，仅对非 BCrypt 格式的密码重新编码。
     */
    @Override
    public void run(ApplicationArguments args) {
        List<User> users = userMapper.selectAll();
        int migrated = 0;
        for (User user : users) {
            String password = user.getPassword();
            if (password == null || password.isBlank() || isBcrypt(password)) {
                continue;
            }
            userMapper.updatePassword(user.getId(), passwordEncoder.encode(password));
            migrated++;
        }
        if (migrated > 0) {
            log.info("已将 {} 个明文密码迁移为 BCrypt 哈希", migrated);
        }
    }

    /**
     * BCrypt 哈希统一以 $2a$ / $2b$ / $2y$ 开头。
     */
    private boolean isBcrypt(String password) {
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }
}
