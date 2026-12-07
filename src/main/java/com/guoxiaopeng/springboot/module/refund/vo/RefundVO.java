package com.guoxiaopeng.springboot.module.refund.vo;

import com.guoxiaopeng.springboot.common.constant.AuditStatus;
import com.guoxiaopeng.springboot.module.refund.entity.RefundApply;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 退款申请视图对象（附带订单/商品信息，便于后台表格直接展示） */
@Data
public class RefundVO {

    private Long applyId;
    private String orderId;
    private Long userId;
    private BigDecimal refundAmount;
    private String reason;
    private Integer status;
    private String statusText;
    private Integer merchantAuditStatus;
    private Integer adminAuditStatus;
    private String rejectReason;
    private Date createTime;
    private Date updateTime;

    // 关联展示字段
    private String productName;
    private String productImg;
    private Integer quantity;
    private BigDecimal price;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    public static RefundVO from(RefundApply apply) {
        RefundVO vo = new RefundVO();
        vo.setApplyId(apply.getApplyId());
        vo.setOrderId(apply.getOrderId());
        vo.setUserId(apply.getUserId());
        vo.setRefundAmount(apply.getRefundAmount());
        vo.setReason(apply.getReason());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(AuditStatus.textOf(apply.getStatus()));
        vo.setMerchantAuditStatus(apply.getMerchantAuditStatus());
        vo.setAdminAuditStatus(apply.getAdminAuditStatus());
        vo.setRejectReason(apply.getRejectReason());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
