package com.guoxiaopeng.springboot.module.favorite.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.ProductStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.favorite.entity.UserFavorite;
import com.guoxiaopeng.springboot.module.favorite.mapper.UserFavoriteMapper;
import com.guoxiaopeng.springboot.module.favorite.service.FavoriteService;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import com.guoxiaopeng.springboot.module.product.mapper.ProductInfoMapper;
import com.guoxiaopeng.springboot.module.product.service.ProductService;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 收藏服务实现 */
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserFavoriteMapper favoriteMapper;
    private final ProductInfoMapper productMapper;
    private final ProductService productService;

    @Override
    public void add(Long userId, Long productId) {
        Validators.positiveId(productId, "商品ID");
        ProductInfo product = productMapper.selectById(productId);
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        if (isFavorited(userId, productId)) {
            return;
        }
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreateTime(new Date());
        favoriteMapper.insert(favorite);
    }

    @Override
    public void remove(Long userId, Long productId) {
        favoriteMapper.deleteByUserAndProduct(userId, productId);
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        return favoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getProductId, productId)) > 0;
    }

    @Override
    public PageResult<ProductVO> page(Long userId, Integer pageNum, Integer pageSize) {
        Page<UserFavorite> page = favoriteMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)),
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .orderByDesc(UserFavorite::getCreateTime));
        List<Long> productIds = page.getRecords().stream().map(UserFavorite::getProductId).toList();
        Map<Long, ProductVO> products = productService.findByIds(productIds).stream()
                .collect(Collectors.toMap(ProductVO::getProductId, Function.identity(), (a, b) -> a));

        // 按收藏时间倒序输出，只保留仍在售的商品
        List<ProductVO> list = new ArrayList<>();
        for (Long id : productIds) {
            ProductVO vo = products.get(id);
            if (vo != null && vo.getStatus() != null && vo.getStatus() == ProductStatus.ON_SALE.code()) {
                vo.setImages(vo.getImages() == null ? List.of() : vo.getImages());
                list.add(vo);
            }
        }
        // 未在售商品仍计入 total，但列表里不展示；前端提示「部分商品已下架」
        return PageResult.of(page.getTotal(), list, page.getCurrent(), page.getSize());
    }
}
