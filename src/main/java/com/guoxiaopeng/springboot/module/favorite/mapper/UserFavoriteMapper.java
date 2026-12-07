package com.guoxiaopeng.springboot.module.favorite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.favorite.entity.UserFavorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 收藏数据访问层 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

    @Delete("DELETE FROM user_favorite WHERE user_id = #{userId} AND product_id = #{productId}")
    int deleteByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
}
