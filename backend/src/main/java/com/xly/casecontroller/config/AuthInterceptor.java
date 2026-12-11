package com.xly.casecontroller.config;

import com.xly.casecontroller.context.UserContext;
import com.xly.casecontroller.entity.User;
import com.xly.casecontroller.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器，负责校验 token 并注入用户上下文。
 */
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    /**
     * 构造拦截器，注入认证服务。
     */
    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 请求前置拦截，解析 token 并校验登录态。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = resolveToken(request);
        if (token == null || token.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        User user = authService.getUserByToken(token);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        UserContext.setUserId(user.getId());
        return true;
    }

    /**
     * 请求完成后清理上下文，保证线程安全。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 支持 Authorization Bearer、X-Token 或 query 参数 token 解析。
     */
    private String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring("Bearer ".length());
        }
        String token = request.getHeader("X-Token");
        if (token != null && !token.isBlank()) {
            return token;
        }
        return request.getParameter("token");
    }
}
