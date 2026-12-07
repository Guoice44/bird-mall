package com.guoxiaopeng.springboot.module.refund.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.refund.vo.RefundVO;

/** 退款域服务 */
public interface RefundService {

    /** 消费者提交退款申请 */
    void apply(Long userId, String orderId, String reason);

    /** 按角色分页查询：消费者看自己、商家看本店、管理员看全部 */
    PageResult<RefundVO> page(String role, Long userId, Long merchantId,
                              String orderId, Integer status, Integer pageNum, Integer pageSize);

    /** 商家审核（同意后仍需管理员终审） */
    void merchantAudit(Long merchantId, Long applyId, Integer status, String rejectReason);

    /** 管理员终审：通过则关闭订单并回补库存 */
    void adminAudit(Long applyId, Integer status, String rejectReason);
}
