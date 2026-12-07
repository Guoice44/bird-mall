package com.guoxiaopeng.springboot.module.favorite.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;

/** 收藏服务 */
public interface FavoriteService {

    void add(Long userId, Long productId);

    void remove(Long userId, Long productId);

    boolean isFavorited(Long userId, Long productId);

    PageResult<ProductVO> page(Long userId, Integer pageNum, Integer pageSize);
}
