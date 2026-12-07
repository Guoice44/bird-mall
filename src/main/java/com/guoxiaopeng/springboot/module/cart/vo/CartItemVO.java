package com.guoxiaopeng.springboot.module.cart.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 购物车条目视图对象 */
@Data
public class CartItemVO {

    private Long cartId;
    private Long productId;
    private String productName;
    private String imgUrl;
    private BigDecimal price;
    private Integer quantity;
    /** 当前库存，前端用来限制步进器上限 */
    private Integer stock;
    private BigDecimal subtotal;
    private Long merchantId;
    private String merchantName;
    /** 商品状态：0 下架 / 1 待审核 / 2 上架 */
    private Integer productStatus;
    /** 是否可结算 */
    private boolean available;
    private String unavailableReason;
}
