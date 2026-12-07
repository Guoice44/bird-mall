package com.guoxiaopeng.springboot.module.cart.controller;

import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.module.cart.service.CartService;
import com.guoxiaopeng.springboot.module.cart.vo.CartItemVO;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 购物车接口（以登录身份为准，不再信任前端传的 userId） */
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ApiResult<Void> add(@RequestParam("productId") Long productId,
                               @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        cartService.add(UserContext.userId(), productId, quantity);
        return ApiResult.ok("已加入购物车", null);
    }

    @GetMapping("/list")
    public ApiResult<List<CartItemVO>> list() {
        return ApiResult.ok(cartService.list(UserContext.userId()));
    }

    /** 购物车角标 */
    @GetMapping("/count")
    public ApiResult<Map<String, Integer>> count() {
        return ApiResult.ok(Map.of("count", cartService.count(UserContext.userId())));
    }

    @PostMapping("/update")
    public ApiResult<Void> update(@RequestParam("cartId") Long cartId,
                                  @RequestParam("quantity") Integer quantity) {
        cartService.updateQuantity(cartId, quantity, UserContext.userId());
        return ApiResult.ok("购物车已更新", null);
    }

    @PostMapping("/delete")
    public ApiResult<Void> delete(@RequestParam("cartId") Long cartId) {
        cartService.remove(cartId, UserContext.userId());
        return ApiResult.ok("已从购物车移除", null);
    }
}
