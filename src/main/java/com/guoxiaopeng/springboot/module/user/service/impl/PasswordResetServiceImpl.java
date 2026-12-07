package com.guoxiaopeng.springboot.module.user.service.impl;

import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.mail.MailService;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.config.AppProperties;
import com.guoxiaopeng.springboot.module.user.entity.PasswordResetCode;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import com.guoxiaopeng.springboot.module.user.mapper.PasswordResetCodeMapper;
import com.guoxiaopeng.springboot.module.user.mapper.SysUserMapper;
import com.guoxiaopeng.springboot.module.user.service.PasswordResetService;
import com.guoxiaopeng.springboot.module.user.vo.SendCodeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Date;

/**
 * 找回密码实现。
 *
 * <p>安全细节：
 * 1. 未注册邮箱也返回"发送成功"，避免被用来探测哪些邮箱已注册；
 * 2. 同一邮箱 60 秒内只能发一次，重新发送会作废旧验证码；
 * 3. 验证码 10 分钟有效，连续输错 5 次作废；
 * 4. 重置成功后立即作废该邮箱所有未使用验证码。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SysUserMapper sysUserMapper;
    private final PasswordResetCodeMapper codeMapper;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    @Override
    public SendCodeVO sendCode(String email) {
        String target = Validators.email(email);
        AppProperties.Mail mail = properties.getMail();

        SysUser user = sysUserMapper.findByEmail(target);
        if (user == null) {
            // 不暴露邮箱是否注册，前端统一提示"若邮箱已注册，验证码已发送"
            log.info("找回密码请求：邮箱 {} 未绑定账号，已忽略", target);
            return new SendCodeVO(false, mail.getCodeTtlMinutes(), mail.getResendSeconds());
        }

        PasswordResetCode latest = codeMapper.findLatestUnused(target);
        if (latest != null && latest.getCreateTime() != null) {
            long elapsed = System.currentTimeMillis() - latest.getCreateTime().getTime();
            long waitSeconds = mail.getResendSeconds() - elapsed / 1000;
            if (waitSeconds > 0) {
                throw BizException.badRequest("发送过于频繁，请 " + waitSeconds + " 秒后再试");
            }
        }

        // 作废旧验证码，避免多个验证码同时有效
        codeMapper.invalidateAll(target);

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        PasswordResetCode entity = new PasswordResetCode();
        entity.setEmail(target);
        entity.setCode(code);
        entity.setUsed(0);
        entity.setAttempts(0);
        entity.setCreateTime(new Date());
        entity.setExpireTime(new Date(System.currentTimeMillis() + mail.getCodeTtlMinutes() * 60L * 1000L));
        codeMapper.insert(entity);

        boolean devMode = mailService.sendResetCode(target, code);
        return new SendCodeVO(devMode, mail.getCodeTtlMinutes(), mail.getResendSeconds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String email, String code, String newPassword) {
        String target = Validators.email(email);
        String inputCode = Validators.code(code);
        String encodedPassword = passwordEncoder.encode(Validators.password(newPassword));

        SysUser user = sysUserMapper.findByEmail(target);
        PasswordResetCode latest = codeMapper.findLatestUnused(target);
        if (user == null || latest == null) {
            throw BizException.badRequest("验证码无效或已过期，请重新获取");
        }
        if (latest.getExpireTime() != null && latest.getExpireTime().before(new Date())) {
            codeMapper.markUsed(latest.getId());
            throw BizException.badRequest("验证码已过期，请重新获取");
        }
        if (latest.getAttempts() != null && latest.getAttempts() >= properties.getMail().getMaxAttempts()) {
            codeMapper.markUsed(latest.getId());
            throw BizException.badRequest("验证码错误次数过多，请重新获取");
        }
        if (!latest.getCode().equals(inputCode)) {
            codeMapper.incrementAttempts(latest.getId());
            throw BizException.badRequest("验证码不正确");
        }

        codeMapper.markUsed(latest.getId());
        sysUserMapper.updatePassword(user.getUserId(), encodedPassword);
        // 重置成功后清理该邮箱其余未使用验证码
        codeMapper.invalidateAll(target);
        log.info("用户 {} 通过邮箱验证码重置了密码", user.getUsername());
    }
}
