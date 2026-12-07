package com.guoxiaopeng.springboot.module.order.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.module.order.service.OrderService;
import com.guoxiaopeng.springboot.module.order.vo.OrderVO;
import com.guoxiaopeng.springboot.module.refund.service.RefundService;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 订单接口 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final RefundService refundService;
    private final MerchantService merchantService;

    /** 立即购买下单 */
    @RequireRole(Role.CONSUMER)
    @PostMapping("/create")
    public ApiResult<OrderVO> create(@RequestParam("productId") Long productId,
                                     @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
                                     @RequestParam("receiverName") String receiverName,
                                     @RequestParam("receiverPhone") String receiverPhone,
                                     @RequestParam("receiverAddress") String receiverAddress) {
        OrderVO order = orderService.createDirect(UserContext.userId(), productId, quantity,
                receiverName, receiverPhone, receiverAddress);
        return ApiResult.ok("订单创建成功", order);
    }

    /** 购物车结算（按商家拆单，可能返回多个订单） */
    @RequireRole(Role.CONSUMER)
    @PostMapping("/createFromCart")
    public ApiResult<List<OrderVO>> createFromCart(@RequestParam("cartIds") List<Long> cartIds,
                                                   @RequestParam("receiverName") String receiverName,
                                                   @RequestParam("receiverPhone") String receiverPhone,
                                                   @RequestParam("receiverAddress") String receiverAddress) {
        List<OrderVO> orders = orderService.createFromCart(UserContext.userId(), cartIds,
                receiverName, receiverPhone, receiverAddress);
        return ApiResult.ok("订单创建成功，请完成支付", orders);
    }

    /** 我的订单列表（按登录身份过滤，忽略前端传入的 userId） */
    @RequireRole(Role.CONSUMER)
    @GetMapping("/list")
    public ApiResult<PageResult<OrderVO>> list(@RequestParam(value = "status", required = false) Integer status,
                                               @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(orderService.pageForConsumer(UserContext.userId(), status, pageNum, pageSize));
    }

    /** 订单详情（消费者只能看自己的、商家只能看含本店商品的、管理员可看全部） */
    @GetMapping("/detail/{orderId}")
    public ApiResult<OrderVO> detail(@PathVariable("orderId") String orderId) {
        var user = UserContext.require();
        if (Role.CONSUMER.equals(user.role()) && !orderService.requireOrder(orderId).getUserId().equals(user.userId())) {
            throw com.guoxiaopeng.springboot.common.exception.BizException.forbidden("无权查看他人的订单");
        }
        if (Role.MERCHANT.equals(user.role())
                && !orderService.containsMerchant(orderId, merchantService.currentMerchantId())) {
            throw com.guoxiaopeng.springboot.common.exception.BizException.forbidden("该订单不属于当前店铺");
        }
        return ApiResult.ok(orderService.detail(orderId));
    }

    /** 取消订单（未发货前） */
    @RequireRole(Role.CONSUMER)
    @PostMapping("/cancel")
    public ApiResult<Void> cancel(@RequestParam("orderId") String orderId) {
        orderService.cancel(UserContext.userId(), orderId);
        return ApiResult.ok("订单已取消", null);
    }

    /** 确认收货 */
    @RequireRole(Role.CONSUMER)
    @PostMapping("/confirmReceipt")
    public ApiResult<Void> confirmReceipt(@RequestParam("orderId") String orderId) {
        orderService.confirmReceipt(UserContext.userId(), orderId);
        return ApiResult.ok("已确认收货", null);
    }

    /** 商家发货（保留旧接口路径，status 参数仅为兼容旧前端） */
    @RequireRole(Role.MERCHANT)
    @PostMapping("/updateStatus")
    public ApiResult<Void> updateStatus(@RequestParam("orderId") String orderId,
                                        @RequestParam(value = "status", required = false) Integer status,
                                        @RequestParam("logisticsNo") String logisticsNo) {
        orderService.ship(merchantService.currentMerchantId(), orderId, logisticsNo);
        return ApiResult.ok("发货成功", null);
    }

    /** 申请退款（保留在订单接口下，实际由退款域处理） */
    @RequireRole(Role.CONSUMER)
    @PostMapping("/refund")
    public ApiResult<Void> applyRefund(@RequestParam("orderId") String orderId,
                                      @RequestParam("reason") String reason) {
        refundService.apply(UserContext.userId(), orderId, reason);
        return ApiResult.ok("退款申请已提交，请等待审核", null);
    }

    /** 商家订单列表（兼容旧路径） */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/merchant/list")
    public ApiResult<PageResult<OrderVO>> merchantList(@RequestParam(value = "status", required = false) Integer status,
                                                       @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                       @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(orderService.pageForMerchant(merchantService.currentMerchantId(), status, pageNum, pageSize));
    }
}
