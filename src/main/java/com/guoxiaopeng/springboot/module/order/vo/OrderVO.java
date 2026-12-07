package com.guoxiaopeng.springboot.module.order.vo;

import com.guoxiaopeng.springboot.common.constant.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单视图对象。
 *
 * <p>同时提供 `items`（完整明细）与首件商品的扁平字段（productName / imgUrl / price / quantity），
 * 后者用于兼容旧版商家后台表格的读取方式。
 */
@Data
public class OrderVO {

    private String orderId;
    private Long userId;
    private Integer status;
    private String statusText;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private String payType;
    private String payNo;
    private Date payTime;
    private String logisticsNo;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private Date createTime;
    private Long merchantId;
    private String merchantName;
    private List<OrderItemVO> items;
    private int itemCount;

    /** 兼容字段：首件商品信息 */
    private String productName;
    private String imgUrl;
    private BigDecimal price;
    private Integer quantity;

    public void applyStatus(Integer status) {
        this.status = status;
        this.statusText = OrderStatus.textOf(status);
    }
}
