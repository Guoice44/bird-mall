package com.guoxiaopeng.springboot.module.user.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 发送验证码的结果。
 *
 * <p>devMode=true 表示当前没有配置 SMTP 授权码，验证码只打印在后端日志里，
 * 前端会提示用户去控制台查看（仅本地演示使用）。
 */
@Data
@AllArgsConstructor
public class SendCodeVO {

    private boolean devMode;
    private int expireMinutes;
    private int resendSeconds;
}
