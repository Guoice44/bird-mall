package com.guoxiaopeng.springboot.module.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 支付流水（payment_record） */
@Data
@TableName("payment_record")
public class PaymentRecord {

    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    private String orderId;

    private String payNo;

    private BigDecimal payAmount;

    private String payType;

    private Date payTime;

    private Date createTime;
}
