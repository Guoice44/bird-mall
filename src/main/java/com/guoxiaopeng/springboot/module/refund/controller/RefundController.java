package com.guoxiaopeng.springboot.module.refund.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.module.refund.service.RefundService;
import com.guoxiaopeng.springboot.module.refund.vo.RefundVO;
import com.guoxiaopeng.springboot.security.RequireRole;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 退款接口 */
@RestController
@RequestMapping("/refund")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;
    private final MerchantService merchantService;

    /** 商家审核退款申请 */
    @RequireRole(Role.MERCHANT)
    @PostMapping("/merchant/audit")
    public ApiResult<Void> merchantAudit(@RequestParam("applyId") Long applyId,
                                         @RequestParam("status") Integer status,
                                         @RequestParam(value = "rejectReason", required = false) String rejectReason) {
        refundService.merchantAudit(merchantService.currentMerchantId(), applyId, status, rejectReason);
        return ApiResult.ok("审核操作成功", null);
    }

    /** 管理员终审 */
    @RequireRole(Role.ADMIN)
    @PostMapping("/admin/audit")
    public ApiResult<Void> adminAudit(@RequestParam("applyId") Long applyId,
                                      @RequestParam("status") Integer status,
                                      @RequestParam(value = "rejectReason", required = false) String rejectReason) {
        refundService.adminAudit(applyId, status, rejectReason);
        return ApiResult.ok("审核操作成功", null);
    }

    /** 退款申请列表：消费者看自己、商家看本店、管理员看全部 */
    @RequireRole({Role.CONSUMER, Role.MERCHANT, Role.ADMIN})
    @GetMapping("/list")
    public ApiResult<PageResult<RefundVO>> list(@RequestParam(value = "orderId", required = false) String orderId,
                                                @RequestParam(value = "status", required = false) Integer status,
                                                @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        var user = UserContext.require();
        Long merchantId = Role.MERCHANT.equals(user.role()) ? merchantService.currentMerchantId() : null;
        return ApiResult.ok(refundService.page(user.role(), user.userId(), merchantId, orderId, status, pageNum, pageSize));
    }
}
