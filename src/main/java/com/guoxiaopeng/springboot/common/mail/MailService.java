package com.guoxiaopeng.springboot.common.mail;

import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 邮件发送服务。
 *
 * <p>当前只用于「找回密码验证码」。两种模式：
 * <ul>
 *   <li><b>真实发送</b>：配置了 QQ 邮箱的 SMTP 授权码（环境变量 MAIL_AUTH_CODE）；</li>
 *   <li><b>开发模式</b>：未配置授权码时，把验证码打印到后端日志，方便本地演示，
 *       接口会返回 devMode=true，前端据此提示"验证码已输出到后端控制台"。</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;
    private final AppProperties properties;

    /**
     * 发送找回密码验证码。
     *
     * @return true 表示处于开发模式（邮件未真实发出，验证码已写入日志）
     */
    public boolean sendResetCode(String to, String code) {
        AppProperties.Mail mail = properties.getMail();
        if (!mail.enabled()) {
            // 用纯 ASCII 输出，避免控制台编码问题导致找不到验证码
            log.warn("[DEV MODE] password reset code for {} is {} (valid {} min). "
                            + "Set env MAIL_AUTH_CODE to send real emails.",
                    to, code, mail.getCodeTtlMinutes());
            return true;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mail.getSender());
        message.setTo(to);
        message.setSubject("【拾光集】找回密码验证码");
        message.setText("""
                您好：

                您正在找回拾光集账号的登录密码，本次验证码为：%s

                验证码 %d 分钟内有效。如非本人操作，请忽略本邮件，并建议尽快修改密码。

                —— 拾光集 SHIGUANG SELECT
                """.formatted(code, mail.getCodeTtlMinutes()));
        try {
            mailSender.send(message);
            log.info("找回密码验证码已发送至 {}", to);
            return false;
        } catch (MailException e) {
            log.error("验证码邮件发送失败: {}", e.getMessage());
            throw new BizException(503, "验证码邮件发送失败，请稍后重试或联系管理员");
        }
    }
}
