package com.guoxiaopeng.springboot.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 商品数据访问层 */
@Mapper
public interface ProductInfoMapper extends BaseMapper<ProductInfo> {

    /**
     * 扣减库存（乐观锁式写法）：只有当剩余库存足够时才更新成功。
     * 相比旧代码「先查库存再更新」的两步操作，这条 SQL 自身就是原子的，能防超卖。
     */
    @Update("UPDATE product_info SET stock = stock - #{quantity}, update_time = NOW() " +
            "WHERE product_id = #{productId} AND stock >= #{quantity}")
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /** 取消订单 / 退款时回补库存 */
    @Update("UPDATE product_info SET stock = stock + #{quantity}, update_time = NOW() WHERE product_id = #{productId}")
    int restoreStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    @Select("SELECT COUNT(*) FROM product_info WHERE status = 2")
    long countOnSale();

    @Select("SELECT COUNT(*) FROM product_info WHERE merchant_id = #{merchantId}")
    long countByMerchant(@Param("merchantId") Long merchantId);
}
