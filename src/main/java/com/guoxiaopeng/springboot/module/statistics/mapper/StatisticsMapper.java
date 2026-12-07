package com.guoxiaopeng.springboot.module.statistics.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 统计查询（只读聚合 SQL，不继承 BaseMapper） */
@Mapper
public interface StatisticsMapper {

    @Select("SELECT COUNT(*) FROM sys_user")
    long countUsers();

    @Select("SELECT COUNT(*) FROM merchant_info")
    long countMerchants();

    @Select("SELECT COUNT(*) FROM merchant_info WHERE audit_status = 0")
    long countPendingMerchants();

    @Select("SELECT COUNT(*) FROM product_info")
    long countProducts();

    @Select("SELECT COUNT(*) FROM order_info")
    long countOrders();

    /** 成交额：已支付且未取消的订单 */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM order_info WHERE status IN (1, 2, 3)")
    BigDecimal sumSales();

    @Select("SELECT COUNT(*) FROM order_info WHERE DATE(create_time) = CURDATE()")
    long countTodayOrders();

    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM order_info " +
            "WHERE status IN (1, 2, 3) AND DATE(create_time) = CURDATE()")
    BigDecimal sumTodaySales();

    @Select("SELECT COUNT(*) FROM refund_apply WHERE status = 0")
    long countPendingRefunds();

    // ------------------------------------------------------------------
    // 商家维度
    // ------------------------------------------------------------------

    @Select("<script>" +
            "SELECT COUNT(DISTINCT o.order_id) FROM order_info o WHERE o.status IN (1, 2, 3) AND EXISTS (" +
            "  SELECT 1 FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "  WHERE oi.order_id = o.order_id AND p.merchant_id = #{merchantId}) " +
            "<if test='start != null'>AND DATE(o.create_time) &gt;= #{start}</if> " +
            "<if test='end != null'>AND DATE(o.create_time) &lt;= #{end}</if>" +
            "</script>")
    long countMerchantOrders(@Param("merchantId") Long merchantId,
                             @Param("start") String start,
                             @Param("end") String end);

    @Select("<script>" +
            "SELECT COALESCE(SUM(oi.total_price), 0) FROM order_info o " +
            "JOIN order_item oi ON oi.order_id = o.order_id " +
            "JOIN product_info p ON oi.product_id = p.product_id " +
            "WHERE o.status IN (1, 2, 3) AND p.merchant_id = #{merchantId} " +
            "<if test='start != null'>AND DATE(o.create_time) &gt;= #{start}</if> " +
            "<if test='end != null'>AND DATE(o.create_time) &lt;= #{end}</if>" +
            "</script>")
    BigDecimal sumMerchantSales(@Param("merchantId") Long merchantId,
                                @Param("start") String start,
                                @Param("end") String end);

    /** 商品销售排行 */
    @Select("<script>" +
            "SELECT oi.product_name AS productName, SUM(oi.quantity) AS quantity, " +
            "SUM(oi.total_price) AS salesAmount FROM order_info o " +
            "JOIN order_item oi ON oi.order_id = o.order_id " +
            "JOIN product_info p ON oi.product_id = p.product_id " +
            "WHERE o.status IN (1, 2, 3) AND p.merchant_id = #{merchantId} " +
            "<if test='start != null'>AND DATE(o.create_time) &gt;= #{start}</if> " +
            "<if test='end != null'>AND DATE(o.create_time) &lt;= #{end}</if> " +
            "GROUP BY oi.product_name ORDER BY salesAmount DESC LIMIT 10" +
            "</script>")
    List<Map<String, Object>> selectMerchantProductSales(@Param("merchantId") Long merchantId,
                                                         @Param("start") String start,
                                                         @Param("end") String end);

    @Select("SELECT COUNT(*) FROM order_info WHERE status = 1 AND EXISTS (" +
            "SELECT 1 FROM order_item oi JOIN product_info p ON oi.product_id = p.product_id " +
            "WHERE oi.order_id = order_info.order_id AND p.merchant_id = #{merchantId})")
    long countMerchantPendingShip(@Param("merchantId") Long merchantId);

    /** 首页数据条：在售商品数、商家数 */
    @Select("SELECT COUNT(*) FROM product_info WHERE status = 2")
    long countOnSaleProducts();
}
