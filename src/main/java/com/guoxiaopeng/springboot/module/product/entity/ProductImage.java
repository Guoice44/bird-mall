package com.guoxiaopeng.springboot.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 商品轮播图（product_image） */
@Data
@TableName("product_image")
public class ProductImage {

    @TableId(value = "image_id", type = IdType.AUTO)
    private Long imageId;

    private Long productId;

    private String imageUrl;

    private Integer sort;

    private Date createTime;
}
