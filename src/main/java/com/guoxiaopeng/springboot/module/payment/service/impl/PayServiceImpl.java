package com.guoxiaopeng.springboot.module.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guoxiaopeng.springboot.common.constant.OrderStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.util.OrderNoUtils;
import com.guoxiaopeng.springboot.module.order.entity.OrderInfo;
import com.guoxiaopeng.springboot.module.order.service.OrderService;
import com.guoxiaopeng.springboot.module.payment.entity.PaymentRecord;
import com.guoxiaopeng.springboot.module.payment.mapper.PaymentRecordMapper;
import com.guoxiaopeng.springboot.module.payment.service.PayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** 模拟支付实现 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private static final List<String> SUPPORTED_TYPES = List.of("alipay", "wechat");

    private final PaymentRecordMapper recordMapper;
    private final OrderService orderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentRecord pay(Long userId, String orderId, String payType) {
        OrderInfo order = orderService.requireOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权支付他人的订单");
        }
        if (order.getStatus() == OrderStatus.PENDING_SHIPMENT.code()
                || order.getStatus() == OrderStatus.PENDING_RECEIPT.code()) {
            throw BizException.badRequest("订单已支付，无需重复支付");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.code()) {
            throw BizException.badRequest("订单当前状态不可支付");
        }
        return doPay(order, payType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<PaymentRecord> payBatch(Long userId, List<String> orderIds, String payType) {
        if (orderIds == null || orderIds.isEmpty()) {
            throw BizException.badRequest("请选择要支付的订单");
        }
        List<PaymentRecord> records = new ArrayList<>();
        for (String orderId : orderIds) {
            OrderInfo order = orderService.requireOrder(orderId);
            if (!order.getUserId().equals(userId)) {
                throw BizException.forbidden("无权支付他人的订单");
            }
            if (order.getStatus() != OrderStatus.PENDING_PAYMENT.code()) {
                throw BizException.badRequest("订单 " + orderId + " 当前状态不可支付");
            }
            records.add(doPay(order, payType));
        }
        return records;
    }

    @Override
    public List<PaymentRecord> recordsOfOrder(String orderId) {
        return recordMapper.selectList(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderId, orderId)
                .orderByDesc(PaymentRecord::getPayTime));
    }

    private PaymentRecord doPay(OrderInfo order, String payType) {
        if (payType == null || !SUPPORTED_TYPES.contains(payType)) {
            throw BizException.badRequest("仅支持支付宝（alipay）或微信（wechat）支付");
        }
        Date now = new Date();
        String payNo = OrderNoUtils.nextPayNo();

        PaymentRecord record = new PaymentRecord();
        record.setOrderId(order.getOrderId());
        record.setPayNo(payNo);
        record.setPayAmount(order.getPayAmount());
        record.setPayType(payType);
        record.setPayTime(now);
        record.setCreateTime(now);
        recordMapper.insert(record);

        // 更新订单状态（内部使用 WHERE status = 0 的条件更新，重复支付会返回 0）
        orderService.markPaid(order.getOrderId(), payType, payNo, now);
        log.info("订单 {} 支付成功，流水号 {}", order.getOrderId(), payNo);
        return record;
    }
}
