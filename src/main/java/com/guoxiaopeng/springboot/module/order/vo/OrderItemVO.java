package com.guoxiaopeng.springboot.module.order.vo;

import com.guoxiaopeng.springboot.module.order.entity.OrderItem;
import lombok.Data;

import java.math.BigDecimal;

/** 订单明细视图对象 */
@Data
public class OrderItemVO {

    private Long itemId;
    private Long productId;
    private String productName;
    private String productImg;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;

    public static OrderItemVO from(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setItemId(item.getItemId());
        vo.setProductId(item.getProductId());
        vo.setProductName(item.getProductName());
        vo.setProductImg(item.getProductImg());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        vo.setTotalPrice(item.getTotalPrice());
        return vo;
    }
}
