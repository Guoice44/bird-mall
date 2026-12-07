package com.guoxiaopeng.springboot.module.product.service;

import com.guoxiaopeng.springboot.module.product.entity.ProductCategory;
import com.guoxiaopeng.springboot.module.product.vo.CategoryVO;

import java.util.List;

/** 分类域服务 */
public interface CategoryService {

    /** 查询某个父级下的直接子分类（parentId = 0 表示一级分类） */
    List<ProductCategory> list(Long parentId);

    /** 完整分类树 */
    List<CategoryVO> tree();

    void create(String categoryName, Long parentId, Integer sort);

    void update(Long categoryId, String categoryName, Long parentId, Integer sort, Integer status);

    void delete(Long categoryId);

    /** 分类自身 + 所有后代分类 ID（用于按一级分类筛选商品） */
    List<Long> selfAndDescendantIds(Long categoryId);

    ProductCategory requireExists(Long categoryId);
}
