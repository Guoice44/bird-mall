package com.guoxiaopeng.springboot.module.cart.service;

import com.guoxiaopeng.springboot.module.cart.vo.CartItemVO;

import java.util.Collection;
import java.util.List;

/** 购物车服务 */
public interface CartService {

    /** 加入购物车（已存在则累加数量） */
    void add(Long userId, Long productId, Integer quantity);

    List<CartItemVO> list(Long userId);

    void updateQuantity(Long cartId, Integer quantity, Long userId);

    void remove(Long cartId, Long userId);

    /** 购物车商品总件数（用于导航栏角标） */
    int count(Long userId);

    /** 下单成功后移除已结算的条目 */
    void removeAfterOrder(Long userId, Collection<Long> cartIds);
}
