package com.guoxiaopeng.springboot.module.address.service;

import com.guoxiaopeng.springboot.module.address.entity.UserAddress;

import java.util.List;

/** 收货地址服务 */
public interface AddressService {

    List<UserAddress> list(Long userId);

    void add(Long userId, String receiverName, String receiverPhone, String receiverAddress, Integer isDefault);

    void update(Long userId, Long addressId, String receiverName, String receiverPhone,
                String receiverAddress, Integer isDefault);

    void delete(Long userId, Long addressId);

    void setDefault(Long userId, Long addressId);

    /** 获取默认地址，没有默认地址时返回第一条 */
    UserAddress defaultOf(Long userId);
}
