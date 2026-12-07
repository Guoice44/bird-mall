package com.guoxiaopeng.springboot.module.address.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.address.entity.UserAddress;
import com.guoxiaopeng.springboot.module.address.mapper.UserAddressMapper;
import com.guoxiaopeng.springboot.module.address.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/** 收货地址服务实现 */
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final int MAX_ADDRESS = 20;

    private final UserAddressMapper addressMapper;

    @Override
    public List<UserAddress> list(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getUpdateTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long userId, String receiverName, String receiverPhone,
                    String receiverAddress, Integer isDefault) {
        validate(receiverName, receiverPhone, receiverAddress);
        long count = addressMapper.selectCount(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
        if (count >= MAX_ADDRESS) {
            throw BizException.badRequest("最多只能保存 " + MAX_ADDRESS + " 个收货地址");
        }
        boolean makeDefault = isDefault != null && isDefault == 1 || count == 0;
        if (makeDefault) {
            addressMapper.clearDefault(userId);
        }
        UserAddress address = new UserAddress();
        address.setUserId(userId);
        address.setReceiverName(receiverName.trim());
        address.setReceiverPhone(receiverPhone.trim());
        address.setReceiverAddress(receiverAddress.trim());
        address.setIsDefault(makeDefault ? 1 : 0);
        address.setCreateTime(new Date());
        address.setUpdateTime(new Date());
        addressMapper.insert(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, Long addressId, String receiverName, String receiverPhone,
                       String receiverAddress, Integer isDefault) {
        UserAddress address = requireOwned(userId, addressId);
        validate(receiverName, receiverPhone, receiverAddress);
        address.setReceiverName(receiverName.trim());
        address.setReceiverPhone(receiverPhone.trim());
        address.setReceiverAddress(receiverAddress.trim());
        if (isDefault != null && isDefault == 1) {
            addressMapper.clearDefault(userId);
            address.setIsDefault(1);
        } else if (isDefault != null) {
            address.setIsDefault(0);
        }
        address.setUpdateTime(new Date());
        addressMapper.updateById(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long addressId) {
        UserAddress address = requireOwned(userId, addressId);
        addressMapper.deleteById(addressId);
        // 删除的是默认地址时，把剩下的第一条提升为默认，避免下单页没有默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            List<UserAddress> rest = list(userId);
            if (!rest.isEmpty()) {
                UserAddress first = rest.get(0);
                first.setIsDefault(1);
                addressMapper.updateById(first);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long addressId) {
        requireOwned(userId, addressId);
        addressMapper.clearDefault(userId);
        UserAddress address = addressMapper.selectById(addressId);
        address.setIsDefault(1);
        address.setUpdateTime(new Date());
        addressMapper.updateById(address);
    }

    @Override
    public UserAddress defaultOf(Long userId) {
        UserAddress address = addressMapper.findDefault(userId);
        if (address != null) {
            return address;
        }
        List<UserAddress> list = list(userId);
        return list.isEmpty() ? null : list.get(0);
    }

    private UserAddress requireOwned(Long userId, Long addressId) {
        UserAddress address = addressId == null ? null : addressMapper.selectById(addressId);
        if (address == null) {
            throw BizException.notFound("收货地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作他人的收货地址");
        }
        return address;
    }

    private void validate(String receiverName, String receiverPhone, String receiverAddress) {
        if (receiverName == null || receiverName.isBlank()) {
            throw BizException.badRequest("收货人姓名不能为空");
        }
        Validators.phone(receiverPhone);
        if (receiverAddress == null || receiverAddress.isBlank()) {
            throw BizException.badRequest("详细地址不能为空");
        }
        if (receiverAddress.length() > 200) {
            throw BizException.badRequest("详细地址不能超过 200 字");
        }
    }
}
