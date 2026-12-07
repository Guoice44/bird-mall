package com.guoxiaopeng.springboot.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.AuditStatus;
import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.constant.UserStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.ImageStorage;
import com.guoxiaopeng.springboot.common.util.JwtUtils;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.mapper.MerchantInfoMapper;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import com.guoxiaopeng.springboot.module.user.mapper.SysUserMapper;
import com.guoxiaopeng.springboot.module.user.service.UserService;
import com.guoxiaopeng.springboot.module.user.vo.LoginVO;
import com.guoxiaopeng.springboot.module.user.vo.UserVO;
import com.guoxiaopeng.springboot.security.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

/**
 * 用户域服务实现。
 *
 * <p>与原实现相比：
 * <ul>
 *   <li>注册/登录返回 VO，不再泄露密码；</li>
 *   <li>登录只查一次数据库（原来 success 之后再查两次）；</li>
 *   <li>所有失败分支统一抛 {@link BizException}，不再打印 System.out 后返回 false。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final MerchantInfoMapper merchantInfoMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final ImageStorage imageStorage;

    @Override
    public LoginVO login(String username, String password) {
        Validators.username(username);
        Validators.password(password);
        SysUser user = sysUserMapper.findByUsername(username.trim());
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            // 账号不存在与密码错误返回同一提示，避免被用来枚举用户名
            throw BizException.unauthorized("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != UserStatus.NORMAL) {
            throw BizException.forbidden("账号已被冻结，请联系管理员");
        }
        String token = jwtUtils.generate(new LoginUser(user.getUserId(), user.getUsername(), user.getRole()));
        UserVO vo = UserVO.from(user);
        return new LoginVO(token, vo, vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(String username, String password, String role, String phone, String email) {
        String name = Validators.username(username);
        Validators.password(password);
        String mobile = Validators.phone(phone);
        String mailbox = Validators.email(email);
        if (!Role.canRegister(role)) {
            throw BizException.badRequest("角色错误，仅支持 consumer（消费者）/ merchant（商家）");
        }
        if (sysUserMapper.findByUsername(name) != null) {
            throw BizException.conflict("该用户名已被注册");
        }
        if (sysUserMapper.findByEmail(mailbox) != null) {
            throw BizException.conflict("该邮箱已绑定其他账号");
        }

        SysUser user = new SysUser();
        user.setUsername(name);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setPhone(mobile);
        user.setEmail(mailbox);
        user.setStatus(UserStatus.NORMAL);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        if (sysUserMapper.insert(user) == 0) {
            throw new BizException(500, "注册失败，请稍后重试");
        }

        // 商家注册后自动生成一条待审核的店铺档案，商家登录后可直接完善资料
        if (Role.MERCHANT.equals(role)) {
            MerchantInfo merchant = new MerchantInfo();
            merchant.setUserId(user.getUserId());
            merchant.setMerchantName(name);
            merchant.setContactPerson(name);
            merchant.setContactPhone(mobile);
            merchant.setAuditStatus(AuditStatus.PENDING.code());
            merchant.setCreateTime(new Date());
            merchant.setUpdateTime(new Date());
            merchantInfoMapper.insert(merchant);
        }
        log.info("新用户注册成功: {} ({})", name, role);
        return UserVO.from(user);
    }

    @Override
    public UserVO getById(Long userId) {
        return UserVO.from(requireById(userId));
    }

    @Override
    public PageResult<UserVO> page(String username, String role, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            query.like(SysUser::getUsername, username.trim());
        }
        if (role != null && !role.isBlank()) {
            if (!Role.isValid(role)) {
                throw BizException.badRequest(Role.desc());
            }
            query.eq(SysUser::getRole, role);
        }
        query.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = sysUserMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        List<UserVO> list = page.getRecords().stream().map(UserVO::from).toList();
        return PageResult.of(page.getTotal(), list, page.getCurrent(), page.getSize());
    }

    @Override
    public void changeStatus(Long operatorId, Long userId, Integer status) {
        if (status == null || (status != UserStatus.NORMAL && status != UserStatus.DISABLED)) {
            throw BizException.badRequest("状态值只能是 0（禁用）或 1（正常）");
        }
        if (operatorId != null && operatorId.equals(userId)) {
            throw BizException.forbidden("不能修改自己的账号状态");
        }
        requireById(userId);
        if (sysUserMapper.updateStatus(userId, status) == 0) {
            throw new BizException(500, "用户状态更新失败");
        }
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = requireById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw BizException.badRequest("旧密码错误");
        }
        if (oldPassword.equals(newPassword)) {
            throw BizException.badRequest("新密码不能与旧密码相同");
        }
        String encoded = passwordEncoder.encode(Validators.password(newPassword));
        if (sysUserMapper.updatePassword(userId, encoded) == 0) {
            throw new BizException(500, "密码修改失败");
        }
    }

    @Override
    public void updatePhone(Long userId, String phone) {
        String mobile = Validators.phone(phone);
        requireById(userId);
        if (sysUserMapper.updatePhone(userId, mobile) == 0) {
            throw new BizException(500, "手机号更新失败");
        }
    }

    @Override
    public void updateEmail(Long userId, String email) {
        String mailbox = Validators.email(email);
        requireById(userId);
        SysUser owner = sysUserMapper.findByEmail(mailbox);
        if (owner != null && !owner.getUserId().equals(userId)) {
            throw BizException.conflict("该邮箱已绑定其他账号");
        }
        if (sysUserMapper.updateEmail(userId, mailbox) == 0) {
            throw new BizException(500, "邮箱更新失败");
        }
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        String url = imageStorage.saveAvatar(file);
        if (sysUserMapper.updateAvatar(userId, url) == 0) {
            throw new BizException(500, "头像保存失败");
        }
        return url;
    }

    @Override
    public void updateAvatar(Long userId, String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank()) {
            throw BizException.badRequest("头像地址不能为空");
        }
        if (avatarUrl.length() > 200) {
            throw BizException.badRequest("头像地址过长");
        }
        if (!avatarUrl.startsWith("http://") && !avatarUrl.startsWith("https://")
                && !avatarUrl.startsWith("/uploads/") && !avatarUrl.startsWith("/avatars/")) {
            throw BizException.badRequest("头像地址格式不正确");
        }
        if (sysUserMapper.updateAvatar(userId, avatarUrl.trim()) == 0) {
            throw new BizException(500, "头像更新失败");
        }
    }

    @Override
    public SysUser requireById(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        return user;
    }
}
