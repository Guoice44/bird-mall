package com.guoxiaopeng.springboot.module.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.payment.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

/** 支付流水数据访问层 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
}
