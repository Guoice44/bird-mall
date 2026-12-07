package com.guoxiaopeng.springboot.module.user.vo;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import lombok.Data;

import java.util.Date;

/** 用户视图对象：只暴露前端需要的字段，永不返回密码 */
@Data
public class UserVO {

    private Long userId;
    private String username;
    private String role;
    private String roleLabel;
    private String phone;
    private String email;
    private String avatar;
    private Integer status;
    private Date createTime;

    public static UserVO from(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setUserId(user.getUserId());
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        vo.setRoleLabel(Role.labelOf(user.getRole()));
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
