package com.guoxiaopeng.springboot.module.address.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 收货地址（user_address） */
@Data
@TableName("user_address")
public class UserAddress {

    @TableId(value = "address_id", type = IdType.AUTO)
    private Long addressId;

    private Long userId;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    /** 1 默认地址 / 0 普通地址 */
    private Integer isDefault;

    private Date createTime;

    private Date updateTime;
}
