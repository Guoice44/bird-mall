package com.guoxiaopeng.springboot.module.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.AuditStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.mapper.MerchantInfoMapper;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/** 商家域服务实现 */
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantInfoMapper merchantInfoMapper;

    @Override
    public MerchantInfo findByUserId(Long userId) {
        return userId == null ? null : merchantInfoMapper.findByUserId(userId);
    }

    @Override
    public MerchantInfo requireByUserId(Long userId) {
        MerchantInfo info = findByUserId(userId);
        if (info == null) {
            throw BizException.notFound("商家信息不存在，请先提交入驻资料");
        }
        return info;
    }

    @Override
    public Long currentMerchantId() {
        return requireByUserId(UserContext.userId()).getMerchantId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long userId, String merchantName, String businessLicense,
                       String contactPerson, String contactPhone, String address) {
        if (merchantName == null || merchantName.isBlank()) {
            throw BizException.badRequest("店铺名称不能为空");
        }
        if (contactPerson == null || contactPerson.isBlank()) {
            throw BizException.badRequest("联系人不能为空");
        }
        Validators.phone(contactPhone);

        MerchantInfo existing = findByUserId(userId);
        if (existing == null) {
            MerchantInfo info = new MerchantInfo();
            info.setUserId(userId);
            info.setMerchantName(merchantName.trim());
            info.setBusinessLicense(businessLicense);
            info.setContactPerson(contactPerson.trim());
            info.setContactPhone(contactPhone.trim());
            info.setAddress(address);
            info.setAuditStatus(AuditStatus.PENDING.code());
            info.setCreateTime(new Date());
            info.setUpdateTime(new Date());
            merchantInfoMapper.insert(info);
            return;
        }
        // 修改资料后重新进入待审核队列
        existing.setMerchantName(merchantName.trim());
        existing.setBusinessLicense(businessLicense);
        existing.setContactPerson(contactPerson.trim());
        existing.setContactPhone(contactPhone.trim());
        existing.setAddress(address);
        existing.setAuditStatus(AuditStatus.PENDING.code());
        existing.setRejectReason(null);
        existing.setUpdateTime(new Date());
        merchantInfoMapper.updateById(existing);
    }

    @Override
    public PageResult<MerchantInfo> page(String merchantName, Integer auditStatus, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<MerchantInfo> query = new LambdaQueryWrapper<>();
        if (merchantName != null && !merchantName.isBlank()) {
            query.like(MerchantInfo::getMerchantName, merchantName.trim());
        }
        if (auditStatus != null) {
            query.eq(MerchantInfo::getAuditStatus, auditStatus);
        }
        query.orderByDesc(MerchantInfo::getCreateTime);
        Page<MerchantInfo> page = merchantInfoMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        return PageResult.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long merchantId, Integer auditStatus, String rejectReason) {
        if (auditStatus == null
                || (auditStatus != AuditStatus.APPROVED.code() && auditStatus != AuditStatus.REJECTED.code())) {
            throw BizException.badRequest("审核结果只能是 1（通过）或 2（驳回）");
        }
        MerchantInfo info = merchantInfoMapper.selectById(merchantId);
        if (info == null) {
            throw BizException.notFound("商家不存在");
        }
        if (auditStatus == AuditStatus.REJECTED.code() && (rejectReason == null || rejectReason.isBlank())) {
            throw BizException.badRequest("驳回时必须填写驳回原因");
        }
        info.setAuditStatus(auditStatus);
        info.setRejectReason(auditStatus == AuditStatus.REJECTED.code() ? rejectReason.trim() : null);
        info.setUpdateTime(new Date());
        merchantInfoMapper.updateById(info);
    }
}
