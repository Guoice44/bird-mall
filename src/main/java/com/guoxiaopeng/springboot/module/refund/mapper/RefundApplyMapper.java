package com.guoxiaopeng.springboot.module.refund.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.guoxiaopeng.springboot.module.refund.entity.RefundApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 退款数据访问层 */
@Mapper
public interface RefundApplyMapper extends BaseMapper<RefundApply> {

    /** 商家视角：只有包含本店铺商品的订单才可见 */
    @Select("<script>" +
            "SELECT ra.* FROM refund_apply ra WHERE EXISTS (" +
            "  SELECT 1 FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "  WHERE oi.order_id = ra.order_id AND p.merchant_id = #{merchantId}) " +
            "<if test='status != null'>AND ra.status = #{status}</if> " +
            "ORDER BY ra.create_time DESC" +
            "</script>")
    IPage<RefundApply> selectMerchantPage(IPage<RefundApply> page,
                                          @Param("merchantId") Long merchantId,
                                          @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM refund_apply ra WHERE EXISTS (" +
            "SELECT 1 FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "WHERE oi.order_id = ra.order_id AND p.merchant_id = #{merchantId}) AND ra.order_id = #{orderId}")
    long countMerchantRefundOfOrder(@Param("orderId") String orderId, @Param("merchantId") Long merchantId);
}
