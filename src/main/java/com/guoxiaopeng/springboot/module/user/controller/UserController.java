package com.guoxiaopeng.springboot.module.user.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.user.service.PasswordResetService;
import com.guoxiaopeng.springboot.module.user.service.UserService;
import com.guoxiaopeng.springboot.module.user.vo.LoginVO;
import com.guoxiaopeng.springboot.module.user.vo.SendCodeVO;
import com.guoxiaopeng.springboot.module.user.vo.UserVO;
import com.guoxiaopeng.springboot.security.PublicApi;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 用户接口。
 *
 * <p>Controller 只负责「收参 → 调 Service → 返回统一结构」，
 * 参数校验和权限判断分别下沉到 {@link Validators} 与 {@link UserContext}。
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PasswordResetService passwordResetService;

    /** 登录（公开接口） */
    @PublicApi
    @PostMapping("/login")
    public ApiResult<LoginVO> login(@RequestParam("username") String username,
                                    @RequestParam("password") String password) {
        return ApiResult.ok("登录成功", userService.login(username, password));
    }

    /** 注册（公开接口，仅支持消费者/商家；邮箱用于找回密码） */
    @PublicApi
    @PostMapping("/register")
    public ApiResult<UserVO> register(@RequestParam("username") String username,
                                      @RequestParam("password") String password,
                                      @RequestParam("role") String role,
                                      @RequestParam(value = "phone", required = false) String phone,
                                      @RequestParam(value = "email", required = false) String email) {
        UserVO user = userService.register(username, password, role, phone, email);
        String msg = Role.MERCHANT.equals(role) ? "商家注册成功，请等待平台审核" : "注册成功，快去挑选商品吧";
        return ApiResult.ok(msg, user);
    }

    /** 找回密码：发送 6 位邮箱验证码（公开接口） */
    @PublicApi
    @PostMapping("/password/sendCode")
    public ApiResult<SendCodeVO> sendResetCode(@RequestParam("email") String email) {
        SendCodeVO result = passwordResetService.sendCode(email);
        String msg = result.isDevMode()
                ? "开发模式：验证码已输出到后端控制台（配置 MAIL_AUTH_CODE 后可真实发信）"
                : "如果该邮箱已注册，验证码已发送，请查收";
        return ApiResult.ok(msg, result);
    }

    /** 找回密码：校验验证码并重置密码（公开接口） */
    @PublicApi
    @PostMapping("/password/reset")
    public ApiResult<Void> resetPassword(@RequestParam("email") String email,
                                         @RequestParam("code") String code,
                                         @RequestParam("newPassword") String newPassword) {
        passwordResetService.resetPassword(email, code, newPassword);
        return ApiResult.ok("密码已重置，请使用新密码登录", null);
    }

    /**
     * 退出登录。
     * 由于采用无状态 JWT，服务端不保存会话，只需前端清除本地 token；
     * 这里保留接口是为了兼容旧调用方，也方便将来接入黑名单。
     */
    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        return ApiResult.ok("已退出登录", null);
    }

    /** 当前登录用户信息 */
    @GetMapping("/info")
    public ApiResult<UserVO> info() {
        return ApiResult.ok(userService.getById(UserContext.userId()));
    }

    /** 后台：用户列表 */
    @RequireRole(Role.ADMIN)
    @GetMapping("/list")
    public ApiResult<PageResult<UserVO>> list(@RequestParam(value = "username", required = false) String username,
                                              @RequestParam(value = "role", required = false) String role,
                                              @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                              @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(userService.page(username, role, pageNum, pageSize));
    }

    /** 后台：启用/禁用用户 */
    @RequireRole(Role.ADMIN)
    @PostMapping("/updateStatus")
    public ApiResult<Void> updateStatus(@RequestParam("userId") Long userId,
                                        @RequestParam("status") Integer status) {
        userService.changeStatus(UserContext.userId(), userId, status);
        return ApiResult.ok("用户状态已更新", null);
    }

    /** 修改密码 */
    @PostMapping("/changePassword")
    public ApiResult<Void> changePassword(@RequestParam("oldPassword") String oldPassword,
                                          @RequestParam("newPassword") String newPassword) {
        userService.changePassword(UserContext.userId(), oldPassword, newPassword);
        return ApiResult.ok("密码修改成功", null);
    }

    /** 修改手机号 */
    @PostMapping("/updateInfo")
    public ApiResult<Void> updateInfo(@RequestParam("phone") String phone) {
        userService.updatePhone(UserContext.userId(), phone);
        return ApiResult.ok("个人信息已更新", null);
    }

    /** 修改绑定邮箱（用于找回密码） */
    @PostMapping("/updateEmail")
    public ApiResult<Void> updateEmail(@RequestParam("email") String email) {
        userService.updateEmail(UserContext.userId(), email);
        return ApiResult.ok("邮箱已更新", null);
    }

    /** 上传头像（文件） */
    @PostMapping("/uploadAvatar")
    public ApiResult<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = userService.uploadAvatar(UserContext.userId(), file);
        return ApiResult.ok("头像上传成功", Map.of("avatarUrl", url));
    }

    /** 通过外链更新头像 */
    @PostMapping("/updateAvatarByUrl")
    public ApiResult<Map<String, String>> updateAvatarByUrl(@RequestParam("avatarUrl") String avatarUrl) {
        userService.updateAvatar(UserContext.userId(), avatarUrl);
        return ApiResult.ok("头像更新成功", Map.of("avatarUrl", avatarUrl));
    }
}
