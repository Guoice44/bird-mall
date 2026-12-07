package com.guoxiaopeng.springboot.module.product.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 分类视图对象（树形结构） */
@Data
public class CategoryVO {

    private Long categoryId;
    private Long parentId;
    private String categoryName;
    private Integer sort;
    private Integer status;
    private List<CategoryVO> children = new ArrayList<>();
}
