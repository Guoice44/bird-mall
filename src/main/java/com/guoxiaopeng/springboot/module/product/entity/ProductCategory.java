package com.guoxiaopeng.springboot.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 商品分类（product_category），支持两级：parent_id = 0 为一级分类 */
@Data
@TableName("product_category")
public class ProductCategory {

    @TableId(value = "category_id", type = IdType.AUTO)
    private Long categoryId;

    private Long parentId;

    private String categoryName;

    private Integer sort;

    /** 1 启用 / 0 禁用 */
    private Integer status;

    private Date createTime;
}
