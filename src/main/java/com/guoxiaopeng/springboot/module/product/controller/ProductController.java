package com.guoxiaopeng.springboot.module.product.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.module.product.service.ProductService;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;
import com.guoxiaopeng.springboot.security.PublicApi;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/** 商品接口 */
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final MerchantService merchantService;

    /** 商城前台商品列表（公开，只返回已上架商品） */
    @PublicApi
    @GetMapping("/list")
    public ApiResult<PageResult<ProductVO>> list(@RequestParam(value = "keyword", required = false) String keyword,
                                                 @RequestParam(value = "categoryId", required = false) Long categoryId,
                                                 @RequestParam(value = "sort", required = false) String sort,
                                                 @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(productService.pageForShop(keyword, categoryId, sort, pageNum, pageSize));
    }

    /** 首页推荐位（公开） */
    @PublicApi
    @GetMapping("/recommend")
    public ApiResult<List<ProductVO>> recommend(@RequestParam(value = "limit", defaultValue = "8") Integer limit) {
        return ApiResult.ok(productService.recommend(limit));
    }

    /** 后台商品列表（管理员，可按状态筛选） */
    @RequireRole(Role.ADMIN)
    @GetMapping("/admin/list")
    public ApiResult<PageResult<ProductVO>> adminList(@RequestParam(value = "keyword", required = false) String keyword,
                                                      @RequestParam(value = "categoryId", required = false) Long categoryId,
                                                      @RequestParam(value = "status", required = false) Integer status,
                                                      @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                      @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(productService.pageForAdmin(keyword, categoryId, status, pageNum, pageSize));
    }

    /** 商品详情（公开） */
    @PublicApi
    @GetMapping("/{productId}")
    public ApiResult<ProductVO> detail(@PathVariable("productId") Long productId) {
        return ApiResult.ok(productService.detail(productId));
    }

    /** 商家发布商品 */
    @RequireRole(Role.MERCHANT)
    @PostMapping("/add")
    public ApiResult<Long> add(@RequestParam("name") String name,
                               @RequestParam("price") BigDecimal price,
                               @RequestParam("stock") Integer stock,
                               @RequestParam("categoryId") Long categoryId,
                               @RequestParam("imgUrl") String imgUrl,
                               @RequestParam(value = "description", required = false) String description,
                               @RequestParam(value = "imageList", required = false) List<String> imageList) {
        Long productId = productService.create(merchantService.currentMerchantId(),
                name, price, stock, categoryId, imgUrl, description, imageList);
        return ApiResult.ok("商品已提交审核", productId);
    }

    /** 商家修改商品 */
    @RequireRole(Role.MERCHANT)
    @PostMapping("/update")
    public ApiResult<Void> update(@RequestParam("productId") Long productId,
                                  @RequestParam(value = "name", required = false) String name,
                                  @RequestParam(value = "price", required = false) BigDecimal price,
                                  @RequestParam(value = "stock", required = false) Integer stock,
                                  @RequestParam(value = "categoryId", required = false) Long categoryId,
                                  @RequestParam(value = "imgUrl", required = false) String imgUrl,
                                  @RequestParam(value = "description", required = false) String description,
                                  @RequestParam(value = "imageList", required = false) List<String> imageList) {
        productService.update(merchantService.currentMerchantId(), productId, name, price, stock,
                categoryId, imgUrl, description, imageList);
        return ApiResult.ok("商品已更新，等待平台审核", null);
    }

    /** 平台审核商品上下架 */
    @RequireRole(Role.ADMIN)
    @PostMapping("/updateStatus")
    public ApiResult<Void> updateStatus(@RequestParam("productId") Long productId,
                                        @RequestParam("status") Integer status) {
        productService.audit(productId, status);
        return ApiResult.ok("商品状态已更新", null);
    }

    /** 商家只能看自己的商品列表（以登录身份为准） */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/merchant/list")
    public ApiResult<PageResult<ProductVO>> merchantList(
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(productService.pageForMerchant(merchantService.currentMerchantId(),
                status, pageNum, pageSize));
    }

    /** 返回当前登录用户 id，便于前端自查 */
    @RequireRole({Role.CONSUMER, Role.MERCHANT, Role.ADMIN})
    @GetMapping("/current-user")
    public ApiResult<Long> currentUser() {
        return ApiResult.ok(UserContext.userId());
    }
}
