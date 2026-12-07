package com.guoxiaopeng.springboot.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.product.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

/** 分类数据访问层 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}
