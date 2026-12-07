package com.guoxiaopeng.springboot.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 商品表（product_info） */
@Data
@TableName("product_info")
public class ProductInfo {

    @TableId(value = "product_id", type = IdType.AUTO)
    private Long productId;

    private String productName;

    private Long categoryId;

    private Long merchantId;

    private BigDecimal price;

    private Integer stock;

    private String coverImg;

    private String detail;

    /** 0 下架 / 1 待审核 / 2 上架 */
    private Integer status;

    private Date createTime;

    private Date updateTime;
}
