package com.guoxiaopeng.springboot.module.user.service;

import com.guoxiaopeng.springboot.module.user.vo.SendCodeVO;

/**
 * 找回密码服务：邮箱验证码的发送与校验。
 */
public interface PasswordResetService {

    /** 向邮箱发送 6 位验证码（未注册邮箱也会返回成功，避免被用来枚举账号） */
    SendCodeVO sendCode(String email);

    /** 校验验证码并重置密码 */
    void resetPassword(String email, String code, String newPassword);
}
