package com.xly.casecontroller.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码配置，统一提供 BCrypt 编码器，避免明文存储密码。
 */
@Configuration
public class PasswordConfig {

    /**
     * 创建 BCrypt 密码编码器 Bean。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
