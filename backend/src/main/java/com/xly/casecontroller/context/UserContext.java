package com.xly.casecontroller.context;

/**
 * 登录用户上下文，基于线程变量保存当前请求用户信息。
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前请求用户 ID。
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前请求用户 ID。
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 清理线程变量，避免线程复用导致脏数据。
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}
