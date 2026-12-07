package com.guoxiaopeng.springboot.module.user.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import com.guoxiaopeng.springboot.module.user.vo.LoginVO;
import com.guoxiaopeng.springboot.module.user.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户域服务：注册、登录、资料维护、后台用户管理。
 */
public interface UserService {

    LoginVO login(String username, String password);

    UserVO register(String username, String password, String role, String phone, String email);

    UserVO getById(Long userId);

    /** 后台分页查询用户 */
    PageResult<UserVO> page(String username, String role, Integer pageNum, Integer pageSize);

    /** 后台启用/禁用用户 */
    void changeStatus(Long operatorId, Long userId, Integer status);

    void changePassword(Long userId, String oldPassword, String newPassword);

    void updatePhone(Long userId, String phone);

    /** 修改绑定邮箱（用于找回密码） */
    void updateEmail(Long userId, String email);

    String uploadAvatar(Long userId, MultipartFile file);

    void updateAvatar(Long userId, String avatarUrl);

    /** 获取用户实体，不存在直接抛 404 */
    SysUser requireById(Long userId);
}
