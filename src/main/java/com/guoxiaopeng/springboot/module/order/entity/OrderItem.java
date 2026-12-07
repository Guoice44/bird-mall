package com.guoxiaopeng.springboot.module.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 订单明细（order_item），保存下单时的商品快照，避免商品改价影响历史订单 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;

    private String orderId;

    private Long productId;

    private String productName;

    private String productImg;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal totalPrice;

    private Date createTime;
}
