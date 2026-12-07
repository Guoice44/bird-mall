package com.guoxiaopeng.springboot.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.user.entity.PasswordResetCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 找回密码验证码数据访问层 */
@Mapper
public interface PasswordResetCodeMapper extends BaseMapper<PasswordResetCode> {

    @Select("SELECT * FROM password_reset_code WHERE email = #{email} AND used = 0 ORDER BY id DESC LIMIT 1")
    PasswordResetCode findLatestUnused(@Param("email") String email);

    @Update("UPDATE password_reset_code SET used = 1 WHERE id = #{id}")
    int markUsed(@Param("id") Long id);

    @Update("UPDATE password_reset_code SET used = 1 WHERE email = #{email} AND used = 0")
    int invalidateAll(@Param("email") String email);

    @Update("UPDATE password_reset_code SET attempts = attempts + 1 WHERE id = #{id}")
    int incrementAttempts(@Param("id") Long id);
}
