package com.guoxiaopeng.springboot.module.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 商家入驻信息（merchant_info） */
@Data
@TableName("merchant_info")
public class MerchantInfo {

    @TableId(value = "merchant_id", type = IdType.AUTO)
    private Long merchantId;

    @TableField("user_id")
    private Long userId;

    private String merchantName;

    private String businessLicense;

    private String contactPerson;

    private String contactPhone;

    private String address;

    /** 0 待审核 / 1 已通过 / 2 已驳回 */
    private Integer auditStatus;

    private String rejectReason;

    private Date createTime;

    private Date updateTime;
}
