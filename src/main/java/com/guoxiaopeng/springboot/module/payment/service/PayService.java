package com.guoxiaopeng.springboot.module.payment.service;

import com.guoxiaopeng.springboot.module.payment.entity.PaymentRecord;

import java.util.List;

/** 支付服务（毕业设计中的模拟支付，不接入真实第三方） */
public interface PayService {

    PaymentRecord pay(Long userId, String orderId, String payType);

    /** 批量支付多个订单（购物车拆单后一次性支付） */
    List<PaymentRecord> payBatch(Long userId, List<String> orderIds, String payType);

    List<PaymentRecord> recordsOfOrder(String orderId);
}
