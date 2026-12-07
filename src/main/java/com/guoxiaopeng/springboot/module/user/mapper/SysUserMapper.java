package com.guoxiaopeng.springboot.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户数据访问层。
 *
 * <p>只保留真正需要的自定义 SQL，其余单表操作交给 MyBatis-Plus 的 BaseMapper。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT * FROM sys_user WHERE username = #{username} LIMIT 1")
    SysUser findByUsername(@Param("username") String username);

    @Select("SELECT * FROM sys_user WHERE email = #{email} LIMIT 1")
    SysUser findByEmail(@Param("email") String email);

    @Update("UPDATE sys_user SET email = #{email}, update_time = NOW() WHERE user_id = #{userId}")
    int updateEmail(@Param("userId") Long userId, @Param("email") String email);

    @Select("SELECT COUNT(*) FROM sys_user WHERE role = #{role}")
    long countByRole(@Param("role") String role);

    @Update("UPDATE sys_user SET status = #{status}, update_time = NOW() WHERE user_id = #{userId}")
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    @Update("UPDATE sys_user SET phone = #{phone}, update_time = NOW() WHERE user_id = #{userId}")
    int updatePhone(@Param("userId") Long userId, @Param("phone") String phone);

    @Update("UPDATE sys_user SET avatar = #{avatar}, update_time = NOW() WHERE user_id = #{userId}")
    int updateAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);

    @Update("UPDATE sys_user SET password = #{password}, update_time = NOW() WHERE user_id = #{userId}")
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);
}
