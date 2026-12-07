package com.guoxiaopeng.springboot.module.cart.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guoxiaopeng.springboot.common.constant.ProductStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.cart.entity.ShoppingCart;
import com.guoxiaopeng.springboot.module.cart.mapper.ShoppingCartMapper;
import com.guoxiaopeng.springboot.module.cart.service.CartService;
import com.guoxiaopeng.springboot.module.cart.vo.CartItemVO;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.mapper.MerchantInfoMapper;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import com.guoxiaopeng.springboot.module.product.mapper.ProductInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 购物车服务实现 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final int MAX_QUANTITY = 99;

    private final ShoppingCartMapper cartMapper;
    private final ProductInfoMapper productMapper;
    private final MerchantInfoMapper merchantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, Long productId, Integer quantity) {
        Validators.positiveId(productId, "商品ID");
        if (quantity == null || quantity <= 0) {
            throw BizException.badRequest("购买数量必须大于 0");
        }
        ProductInfo product = productMapper.selectById(productId);
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != ProductStatus.ON_SALE.code()) {
            throw BizException.badRequest("商品已下架，无法加入购物车");
        }
        ShoppingCart exist = cartMapper.findByUserAndProduct(userId, productId);
        int wanted = quantity + (exist == null ? 0 : exist.getQuantity());
        if (wanted > product.getStock()) {
            throw BizException.badRequest("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        if (wanted > MAX_QUANTITY) {
            throw BizException.badRequest("单个商品最多购买 " + MAX_QUANTITY + " 件");
        }
        if (exist == null) {
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(wanted);
            cart.setCreateTime(new Date());
            cart.setUpdateTime(new Date());
            cartMapper.insert(cart);
        } else {
            exist.setQuantity(wanted);
            exist.setUpdateTime(new Date());
            cartMapper.updateById(exist);
        }
    }

    @Override
    public List<CartItemVO> list(Long userId) {
        List<ShoppingCart> carts = cartMapper.selectList(new LambdaQueryWrapper<ShoppingCart>()
                .eq(ShoppingCart::getUserId, userId)
                .orderByDesc(ShoppingCart::getUpdateTime));
        if (carts.isEmpty()) {
            return List.of();
        }
        Collection<Long> productIds = carts.stream().map(ShoppingCart::getProductId).collect(Collectors.toSet());
        Map<Long, ProductInfo> products = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductInfo::getProductId, p -> p, (a, b) -> a));
        Map<Long, String> merchantNames = products.values().stream()
                .map(ProductInfo::getMerchantId).filter(Objects::nonNull).distinct()
                .map(merchantMapper::selectById).filter(Objects::nonNull)
                .collect(Collectors.toMap(MerchantInfo::getMerchantId, MerchantInfo::getMerchantName, (a, b) -> a));

        return carts.stream().map(cart -> {
            ProductInfo product = products.get(cart.getProductId());
            CartItemVO vo = new CartItemVO();
            vo.setCartId(cart.getCartId());
            vo.setProductId(cart.getProductId());
            vo.setQuantity(cart.getQuantity());
            if (product == null) {
                vo.setProductName("商品已失效");
                vo.setPrice(BigDecimal.ZERO);
                vo.setStock(0);
                vo.setAvailable(false);
                vo.setUnavailableReason("商品已删除");
                return vo;
            }
            vo.setProductName(product.getProductName());
            vo.setImgUrl(product.getCoverImg());
            vo.setPrice(product.getPrice());
            vo.setStock(product.getStock());
            vo.setMerchantId(product.getMerchantId());
            vo.setMerchantName(merchantNames.getOrDefault(product.getMerchantId(), "未知商家"));
            vo.setProductStatus(product.getStatus());
            vo.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
            boolean onSale = product.getStatus() != null && product.getStatus() == ProductStatus.ON_SALE.code();
            boolean enough = product.getStock() != null && product.getStock() >= cart.getQuantity();
            vo.setAvailable(onSale && enough);
            if (!onSale) {
                vo.setUnavailableReason("商品已下架");
            } else if (!enough) {
                vo.setUnavailableReason("库存不足");
            }
            return vo;
        }).toList();
    }

    @Override
    public void updateQuantity(Long cartId, Integer quantity, Long userId) {
        if (quantity == null || quantity <= 0) {
            throw BizException.badRequest("购买数量必须大于 0");
        }
        if (quantity > MAX_QUANTITY) {
            throw BizException.badRequest("单个商品最多购买 " + MAX_QUANTITY + " 件");
        }
        ShoppingCart cart = requireOwned(cartId, userId);
        ProductInfo product = productMapper.selectById(cart.getProductId());
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw BizException.badRequest("库存不足，当前仅剩 " + product.getStock() + " 件");
        }
        cart.setQuantity(quantity);
        cart.setUpdateTime(new Date());
        cartMapper.updateById(cart);
    }

    @Override
    public void remove(Long cartId, Long userId) {
        requireOwned(cartId, userId);
        cartMapper.deleteById(cartId);
    }

    @Override
    public int count(Long userId) {
        return cartMapper.selectList(new LambdaQueryWrapper<ShoppingCart>()
                        .eq(ShoppingCart::getUserId, userId))
                .stream().mapToInt(ShoppingCart::getQuantity).sum();
    }

    @Override
    public void removeAfterOrder(Long userId, Collection<Long> cartIds) {
        if (cartIds == null || cartIds.isEmpty()) {
            return;
        }
        cartMapper.deleteByUserAndCartIds(userId, cartIds);
    }

    private ShoppingCart requireOwned(Long cartId, Long userId) {
        ShoppingCart cart = cartId == null ? null : cartMapper.selectById(cartId);
        if (cart == null) {
            throw BizException.notFound("购物车记录不存在");
        }
        if (!cart.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作他人的购物车");
        }
        return cart;
    }
}
