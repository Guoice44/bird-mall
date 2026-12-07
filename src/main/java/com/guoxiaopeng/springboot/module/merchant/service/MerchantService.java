package com.guoxiaopeng.springboot.module.merchant.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;

/** 商家域服务 */
public interface MerchantService {

    MerchantInfo findByUserId(Long userId);

    /** 获取当前登录商家档案，不存在抛 404 */
    MerchantInfo requireByUserId(Long userId);

    /** 当前登录商家的 merchantId */
    Long currentMerchantId();

    /** 提交/修改入驻资料 */
    void submit(Long userId, String merchantName, String businessLicense,
                String contactPerson, String contactPhone, String address);

    /** 后台分页查询商家 */
    PageResult<MerchantInfo> page(String merchantName, Integer auditStatus, Integer pageNum, Integer pageSize);

    /** 后台审核入驻申请 */
    void audit(Long merchantId, Integer auditStatus, String rejectReason);
}
