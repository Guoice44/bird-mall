package com.guoxiaopeng.springboot.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.product.entity.ProductImage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 商品图片数据访问层 */
@Mapper
public interface ProductImageMapper extends BaseMapper<ProductImage> {

    @Delete("DELETE FROM product_image WHERE product_id = #{productId}")
    int deleteByProductId(@Param("productId") Long productId);
}
