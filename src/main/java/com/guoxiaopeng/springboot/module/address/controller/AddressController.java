package com.guoxiaopeng.springboot.module.address.controller;

import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.module.address.entity.UserAddress;
import com.guoxiaopeng.springboot.module.address.service.AddressService;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 收货地址接口（所有登录用户可用） */
@RestController
@RequestMapping("/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    public ApiResult<List<UserAddress>> list() {
        return ApiResult.ok(addressService.list(UserContext.userId()));
    }

    @PostMapping("/add")
    public ApiResult<Void> add(@RequestParam("receiverName") String receiverName,
                               @RequestParam("receiverPhone") String receiverPhone,
                               @RequestParam("receiverAddress") String receiverAddress,
                               @RequestParam(value = "isDefault", defaultValue = "0") Integer isDefault) {
        addressService.add(UserContext.userId(), receiverName, receiverPhone, receiverAddress, isDefault);
        return ApiResult.ok("收货地址已保存", null);
    }

    @PostMapping("/update")
    public ApiResult<Void> update(@RequestParam("addressId") Long addressId,
                                  @RequestParam("receiverName") String receiverName,
                                  @RequestParam("receiverPhone") String receiverPhone,
                                  @RequestParam("receiverAddress") String receiverAddress,
                                  @RequestParam(value = "isDefault", defaultValue = "0") Integer isDefault) {
        addressService.update(UserContext.userId(), addressId, receiverName, receiverPhone, receiverAddress, isDefault);
        return ApiResult.ok("收货地址已更新", null);
    }

    @PostMapping("/delete")
    public ApiResult<Void> delete(@RequestParam("addressId") Long addressId) {
        addressService.delete(UserContext.userId(), addressId);
        return ApiResult.ok("收货地址已删除", null);
    }

    @PostMapping("/setDefault")
    public ApiResult<Void> setDefault(@RequestParam("addressId") Long addressId) {
        addressService.setDefault(UserContext.userId(), addressId);
        return ApiResult.ok("默认地址已更新", null);
    }
}
