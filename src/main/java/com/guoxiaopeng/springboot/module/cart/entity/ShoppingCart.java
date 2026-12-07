package com.guoxiaopeng.springboot.module.cart.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 购物车（shopping_cart） */
@Data
@TableName("shopping_cart")
public class ShoppingCart {

    @TableId(value = "cart_id", type = IdType.AUTO)
    private Long cartId;

    private Long userId;

    private Long productId;

    private Integer quantity;

    private Date createTime;

    private Date updateTime;
}
