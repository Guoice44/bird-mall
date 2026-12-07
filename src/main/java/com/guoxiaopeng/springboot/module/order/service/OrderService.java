package com.guoxiaopeng.springboot.module.order.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.order.entity.OrderInfo;
import com.guoxiaopeng.springboot.module.order.vo.OrderVO;

import java.util.List;

/** 订单域服务 */
public interface OrderService {

    /** 立即购买：单商品下单 */
    OrderVO createDirect(Long userId, Long productId, Integer quantity,
                         String receiverName, String receiverPhone, String receiverAddress);

    /** 购物车结算：按商家拆单，返回每个商家对应的订单 */
    List<OrderVO> createFromCart(Long userId, List<Long> cartIds,
                                 String receiverName, String receiverPhone, String receiverAddress);

    PageResult<OrderVO> pageForConsumer(Long userId, Integer status, Integer pageNum, Integer pageSize);

    PageResult<OrderVO> pageForMerchant(Long merchantId, Integer status, Integer pageNum, Integer pageSize);

    OrderVO detail(String orderId);

    /** 消费者取消订单（未发货前），同时回补库存 */
    void cancel(Long userId, String orderId);

    void confirmReceipt(Long userId, String orderId);

    /** 商家发货 */
    void ship(Long merchantId, String orderId, String logisticsNo);

    /** 支付成功回调（由支付服务调用） */
    void markPaid(String orderId, String payType, String payNo, java.util.Date payTime);

    /** 退款通过后关闭订单并回补库存 */
    void closeAfterRefund(String orderId);

    OrderInfo requireOrder(String orderId);

    /** 订单是否包含该商家的商品 */
    boolean containsMerchant(String orderId, Long merchantId);
}
