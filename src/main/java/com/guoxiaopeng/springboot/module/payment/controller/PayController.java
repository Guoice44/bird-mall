package com.guoxiaopeng.springboot.module.payment.controller;

import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.module.payment.entity.PaymentRecord;
import com.guoxiaopeng.springboot.module.payment.service.PayService;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 支付接口 */
@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @PostMapping("/payOrder")
    public ApiResult<PaymentRecord> payOrder(@RequestParam("orderId") String orderId,
                                             @RequestParam("payType") String payType) {
        return ApiResult.ok("支付成功", payService.pay(UserContext.userId(), orderId, payType));
    }

    /** 购物车拆单后的批量支付 */
    @PostMapping("/payOrders")
    public ApiResult<List<PaymentRecord>> payOrders(@RequestParam("orderIds") List<String> orderIds,
                                                    @RequestParam("payType") String payType) {
        return ApiResult.ok("支付成功", payService.payBatch(UserContext.userId(), orderIds, payType));
    }

    @GetMapping("/record")
    public ApiResult<List<PaymentRecord>> record(@RequestParam("orderId") String orderId) {
        return ApiResult.ok(payService.recordsOfOrder(orderId));
    }
}
