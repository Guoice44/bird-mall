package com.guoxiaopeng.springboot.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 找回密码验证码（password_reset_code）。
 *
 * <p>每个邮箱同一时间只保留一条未使用记录；重新获取会作废旧验证码。
 */
@Data
@TableName("password_reset_code")
public class PasswordResetCode {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String email;

    /** 6 位数字验证码 */
    private String code;

    private Date expireTime;

    /** 0 未使用 / 1 已使用 */
    private Integer used;

    /** 已输错次数，超过上限作废 */
    private Integer attempts;

    private Date createTime;
}
