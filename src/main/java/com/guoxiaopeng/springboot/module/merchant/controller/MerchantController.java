package com.guoxiaopeng.springboot.module.merchant.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.module.order.service.OrderService;
import com.guoxiaopeng.springboot.module.order.vo.OrderVO;
import com.guoxiaopeng.springboot.module.product.service.ProductService;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 商家接口 */
@RestController
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final ProductService productService;
    private final OrderService orderService;

    /** 商家提交/修改入驻资料 */
    @RequireRole(Role.MERCHANT)
    @PostMapping("/submit")
    public ApiResult<Void> submit(@RequestParam("merchantName") String merchantName,
                                  @RequestParam(value = "businessLicense", required = false) String businessLicense,
                                  @RequestParam("contactPerson") String contactPerson,
                                  @RequestParam("contactPhone") String contactPhone,
                                  @RequestParam(value = "address", required = false) String address) {
        merchantService.submit(UserContext.userId(), merchantName, businessLicense, contactPerson, contactPhone, address);
        return ApiResult.ok("入驻资料已提交，请等待平台审核", null);
    }

    /** 商家查询自身信息（以登录身份为准） */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/info")
    public ApiResult<MerchantInfo> info() {
        return ApiResult.ok(merchantService.requireByUserId(UserContext.userId()));
    }

    /** 管理员分页查询商家 */
    @RequireRole(Role.ADMIN)
    @GetMapping("/list")
    public ApiResult<PageResult<MerchantInfo>> list(@RequestParam(value = "merchantName", required = false) String merchantName,
                                                    @RequestParam(value = "auditStatus", required = false) Integer auditStatus,
                                                    @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(merchantService.page(merchantName, auditStatus, pageNum, pageSize));
    }

    /** 管理员审核商家入驻 */
    @RequireRole(Role.ADMIN)
    @PostMapping("/audit")
    public ApiResult<Void> audit(@RequestParam("merchantId") Long merchantId,
                                 @RequestParam("auditStatus") Integer auditStatus,
                                 @RequestParam(value = "rejectReason", required = false) String rejectReason) {
        merchantService.audit(merchantId, auditStatus, rejectReason);
        return ApiResult.ok("审核完成", null);
    }

    /** 商家自身商品列表（忽略旧前端传入的 merchantId） */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/product/list")
    public ApiResult<PageResult<ProductVO>> productList(@RequestParam(value = "status", required = false) Integer status,
                                                        @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(productService.pageForMerchant(merchantService.currentMerchantId(), status, pageNum, pageSize));
    }

    /** 商家自身订单列表 */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/order/list")
    public ApiResult<PageResult<OrderVO>> orderList(@RequestParam(value = "status", required = false) Integer status,
                                                    @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.ok(orderService.pageForMerchant(merchantService.currentMerchantId(), status, pageNum, pageSize));
    }
}
