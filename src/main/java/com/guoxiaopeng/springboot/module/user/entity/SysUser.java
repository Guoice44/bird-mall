package com.guoxiaopeng.springboot.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

/**
 * 用户表实体（sys_user）。
 *
 * <p>密码字段加了 {@link JsonIgnore}：旧代码登录时把整个 SysUser 返回给前端，
 * 导致 BCrypt 哈希被直接序列化到响应体里，属于信息泄露。
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    private String username;

    @JsonIgnore
    private String password;

    /** consumer / merchant / admin */
    private String role;

    private String phone;

    /** 联系邮箱，用于找回密码（唯一） */
    private String email;

    private String avatar;

    /** 1 正常，0 禁用 */
    private Integer status;

    private Date createTime;

    private Date updateTime;
}
