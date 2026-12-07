package com.guoxiaopeng.springboot.module.product.vo;

import com.guoxiaopeng.springboot.common.constant.ProductStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商品视图对象。
 *
 * <p>`name` 与 `productName` 同时返回：前者沿用旧接口文档，后者对应数据库字段，
 * 兼容老页面与新页面的读取习惯。
 */
@Data
public class ProductVO {

    private Long productId;
    private String name;
    private String productName;
    private BigDecimal price;
    private Integer stock;
    private Long categoryId;
    private String categoryName;
    private Long merchantId;
    private String merchantName;
    private String imgUrl;
    private String description;
    /** 0 下架 / 1 待审核 / 2 上架 */
    private Integer status;
    private String statusText;
    private List<String> images;
    private Date createTime;

    public void applyStatus(Integer status) {
        this.status = status;
        this.statusText = ProductStatus.textOf(status);
    }
}
