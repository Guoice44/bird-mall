package com.guoxiaopeng.springboot.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注在 Controller 类或方法上，声明访问所需角色。
 * 由 {@link JwtAuthInterceptor} 在鉴权通过后校验。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许的角色，任意命中即可（见 Role 常量） */
    String[] value();
}
