package com.guoxiaopeng.springboot.module.favorite.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.favorite.service.FavoriteService;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 收藏接口 */
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @RequireRole(Role.CONSUMER)
    @PostMapping("/add")
    public ApiResult<Void> add(@RequestParam("productId") Long productId) {
        favoriteService.add(UserContext.userId(), productId);
        return ApiResult.ok("收藏成功", null);
    }

    @RequireRole(Role.CONSUMER)
    @PostMapping("/remove")
    public ApiResult<Void> remove(@RequestParam("productId") Long productId) {
        favoriteService.remove(UserContext.userId(), productId);
        return ApiResult.ok("已取消收藏", null);
    }

    @RequireRole(Role.CONSUMER)
    @GetMapping("/check")
    public ApiResult<Map<String, Boolean>> check(@RequestParam("productId") Long productId) {
        return ApiResult.ok(Map.of("isFavorited", favoriteService.isFavorited(UserContext.userId(), productId)));
    }

    @RequireRole(Role.CONSUMER)
    @GetMapping("/list")
    public ApiResult<PageResult<ProductVO>> list(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                 @RequestParam(value = "pageSize", defaultValue = "12") Integer pageSize) {
        return ApiResult.ok(favoriteService.page(UserContext.userId(), pageNum, pageSize));
    }
}
