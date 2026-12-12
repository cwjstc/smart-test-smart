package com.xly.casecontroller.config;

import com.xly.casecontroller.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类，注册全局拦截器与路径策略。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthService authService;
    private final String[] allowedOrigins;

    /**
     * 注入认证服务与允许的前端来源。
     */
    public WebConfig(AuthService authService,
                     @Value("${app.cors.allowed-origins}") String allowedOrigins) {
        this.authService = authService;
        this.allowedOrigins = allowedOrigins.split("\\s*,\\s*");
    }

    /**
     * 将登录拦截器应用到 所有 API 路径，登录接口放行--这样才能登录。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(authService))
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/register", "/error");
    }

    /**
     * 配置跨域访问，来源由 app.cors.allowed-origins 控制。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
