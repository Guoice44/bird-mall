package com.guoxiaopeng.springboot.security;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.exception.BizException;

/**
 * 当前请求的登录用户上下文。
 *
 * <p>由 {@link JwtAuthInterceptor} 在请求进入时写入、请求结束时清理。
 * Controller / Service 通过 {@link #require()} 获取当前用户，
 * 从而彻底消除旧代码「每个方法都要手动解析 token + 查一次数据库」的重复劳动。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser getOrNull() {
        return HOLDER.get();
    }

    /** 获取当前登录用户，未登录直接抛 401 */
    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw BizException.unauthorized("请先登录");
        }
        return user;
    }

    public static Long userId() {
        return require().userId();
    }

    public static String role() {
        return require().role();
    }

    /** 断言当前用户角色，不匹配抛 403 */
    public static LoginUser requireRole(String... roles) {
        LoginUser user = require();
        for (String role : roles) {
            if (role.equals(user.role())) {
                return user;
            }
        }
        throw BizException.forbidden("无权限执行该操作");
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 便捷判断，避免各处重复写 equals */
    public static boolean isConsumer() {
        LoginUser user = getOrNull();
        return user != null && Role.CONSUMER.equals(user.role());
    }
}
