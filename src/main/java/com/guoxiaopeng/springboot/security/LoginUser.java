package com.guoxiaopeng.springboot.security;

/**
 * 登录用户上下文对象（JWT 解析后的最小信息集）。
 */
public record LoginUser(Long userId, String username, String role) {
}
