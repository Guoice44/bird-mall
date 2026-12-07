package com.guoxiaopeng.springboot.module.user.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录结果。
 *
 * <p>`sysUser` 是兼容旧前端 / 旧接口文档的别名，新前端统一读取 `user`。
 */
@Data
@AllArgsConstructor
public class LoginVO {

    private String token;
    private UserVO user;
    private UserVO sysUser;
}
