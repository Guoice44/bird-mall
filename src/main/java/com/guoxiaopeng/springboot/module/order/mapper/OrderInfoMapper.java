package com.guoxiaopeng.springboot.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.guoxiaopeng.springboot.module.order.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

/** 订单数据访问层 */
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

    /** 支付成功：仅「待支付」订单可改，天然防重复支付 */
    @Update("UPDATE order_info SET status = 1, pay_type = #{payType}, pay_no = #{payNo}, " +
            "pay_time = #{payTime}, update_time = NOW() WHERE order_id = #{orderId} AND status = 0")
    int markPaid(@Param("orderId") String orderId, @Param("payType") String payType,
                 @Param("payNo") String payNo, @Param("payTime") Date payTime);

    /** 商家发货：仅「待发货」订单可改 */
    @Update("UPDATE order_info SET status = 2, logistics_no = #{logisticsNo}, update_time = NOW() " +
            "WHERE order_id = #{orderId} AND status = 1")
    int markShipped(@Param("orderId") String orderId, @Param("logisticsNo") String logisticsNo);

    /** 确认收货：仅「待收货」订单可改 */
    @Update("UPDATE order_info SET status = 3, update_time = NOW() WHERE order_id = #{orderId} AND status = 2")
    int markCompleted(@Param("orderId") String orderId);

    /** 取消订单：待支付/待发货可取消 */
    @Update("UPDATE order_info SET status = 4, update_time = NOW() WHERE order_id = #{orderId} AND status IN (0, 1)")
    int markCancelled(@Param("orderId") String orderId);

    /** 退款审核通过后关闭订单：待发货/待收货均可关闭 */
    @Update("UPDATE order_info SET status = 4, update_time = NOW() WHERE order_id = #{orderId} AND status IN (1, 2)")
    int markClosedAfterRefund(@Param("orderId") String orderId);

    /**
     * 商家维度订单分页：一个订单只要包含本店铺的商品就算本店铺订单。
     * EXISTS 子查询比 JOIN + DISTINCT 更省事，也不会出现重复行。
     */
    @Select("<script>" +
            "SELECT o.* FROM order_info o WHERE EXISTS (" +
            "  SELECT 1 FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "  WHERE oi.order_id = o.order_id AND p.merchant_id = #{merchantId}) " +
            "<if test='status != null'>AND o.status = #{status}</if> " +
            "ORDER BY o.create_time DESC" +
            "</script>")
    IPage<OrderInfo> selectMerchantOrderPage(IPage<OrderInfo> page,
                                             @Param("merchantId") Long merchantId,
                                             @Param("status") Integer status);

    /** 校验订单是否包含该商家的商品（商家只能操作自己的订单） */
    @Select("SELECT COUNT(*) FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "WHERE oi.order_id = #{orderId} AND p.merchant_id = #{merchantId}")
    long countMerchantItems(@Param("orderId") String orderId, @Param("merchantId") Long merchantId);

    @Select("SELECT COUNT(*) FROM order_item oi WHERE oi.order_id = #{orderId}")
    long countItems(@Param("orderId") String orderId);
}
