package com.guoxiaopeng.springboot.module.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.cart.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;

/** 购物车数据访问层 */
@Mapper
public interface ShoppingCartMapper extends BaseMapper<ShoppingCart> {

    @Select("SELECT * FROM shopping_cart WHERE user_id = #{userId} AND product_id = #{productId} LIMIT 1")
    ShoppingCart findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    @Delete("<script>DELETE FROM shopping_cart WHERE user_id = #{userId} AND cart_id IN " +
            "<foreach collection='cartIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    int deleteByUserAndCartIds(@Param("userId") Long userId, @Param("cartIds") Collection<Long> cartIds);
}
