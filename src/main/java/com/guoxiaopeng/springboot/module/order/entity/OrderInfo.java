package com.guoxiaopeng.springboot.module.order.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 订单主表（order_info），一个订单对应一个商家（下单时按商家拆单） */
@Data
@TableName("order_info")
public class OrderInfo {

    @TableId("order_id")
    private String orderId;

    private Long userId;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    /** alipay / wechat */
    private String payType;

    /** 0 待支付 / 1 待发货 / 2 待收货 / 3 已完成 / 4 已取消 */
    private Integer status;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private Date createTime;

    private Date updateTime;

    private String payNo;

    private Date payTime;

    private String logisticsNo;
}
