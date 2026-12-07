package com.guoxiaopeng.springboot.module.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 商家数据访问层 */
@Mapper
public interface MerchantInfoMapper extends BaseMapper<MerchantInfo> {

    @Select("SELECT * FROM merchant_info WHERE user_id = #{userId} LIMIT 1")
    MerchantInfo findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM merchant_info WHERE audit_status = #{auditStatus}")
    long countByAuditStatus(@Param("auditStatus") Integer auditStatus);
}
