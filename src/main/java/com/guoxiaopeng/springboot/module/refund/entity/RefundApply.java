package com.guoxiaopeng.springboot.module.refund.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 退款申请（refund_apply）。
 *
 * <p>注意：merchant_audit_status / admin_audit_status 两列由
 * {@code sql/migrations.sql} 中的 ALTER 语句补充，首次部署需先执行。
 */
@Data
@TableName("refund_apply")
public class RefundApply {

    @TableId(value = "apply_id", type = IdType.AUTO)
    private Long applyId;

    private String orderId;

    private Long userId;

    private BigDecimal refundAmount;

    private String reason;

    /** 最终审核结果：0 待审核 / 1 已通过 / 2 已驳回 */
    private Integer status;

    private String rejectReason;

    /** 商家审核：0 待审核 / 1 同意 / 2 拒绝 */
    private Integer merchantAuditStatus;

    /** 管理员审核：0 待审核 / 1 同意 / 2 拒绝 */
    private Integer adminAuditStatus;

    private Date createTime;

    private Date updateTime;
}
