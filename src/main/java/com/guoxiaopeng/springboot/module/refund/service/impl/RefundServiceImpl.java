package com.guoxiaopeng.springboot.module.refund.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.AuditStatus;
import com.guoxiaopeng.springboot.common.constant.OrderStatus;
import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.order.entity.OrderInfo;
import com.guoxiaopeng.springboot.module.order.entity.OrderItem;
import com.guoxiaopeng.springboot.module.order.mapper.OrderInfoMapper;
import com.guoxiaopeng.springboot.module.order.mapper.OrderItemMapper;
import com.guoxiaopeng.springboot.module.order.service.OrderService;
import com.guoxiaopeng.springboot.module.refund.entity.RefundApply;
import com.guoxiaopeng.springboot.module.refund.mapper.RefundApplyMapper;
import com.guoxiaopeng.springboot.module.refund.service.RefundService;
import com.guoxiaopeng.springboot.module.refund.vo.RefundVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 退款域服务实现 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundApplyMapper refundMapper;
    private final OrderService orderService;
    private final OrderInfoMapper orderMapper;
    private final OrderItemMapper itemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(Long userId, String orderId, String reason) {
        validReason(reason);
        OrderInfo order = orderService.requireOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作他人的订单");
        }
        if (order.getStatus() == OrderStatus.PENDING_PAYMENT.code()
                || order.getStatus() == OrderStatus.CANCELLED.code()
                || order.getStatus() == OrderStatus.COMPLETED.code()) {
            throw BizException.badRequest("当前订单状态不可申请退款");
        }
        long exists = refundMapper.selectCount(new LambdaQueryWrapper<RefundApply>()
                .eq(RefundApply::getOrderId, orderId)
                .ne(RefundApply::getStatus, AuditStatus.REJECTED.code()));
        if (exists > 0) {
            throw BizException.conflict("该订单已提交退款申请，请勿重复提交");
        }

        RefundApply apply = new RefundApply();
        apply.setOrderId(orderId);
        apply.setUserId(userId);
        apply.setRefundAmount(order.getPayAmount());
        apply.setReason(reason.trim());
        apply.setStatus(AuditStatus.PENDING.code());
        apply.setMerchantAuditStatus(AuditStatus.PENDING.code());
        apply.setAdminAuditStatus(AuditStatus.PENDING.code());
        apply.setCreateTime(new Date());
        apply.setUpdateTime(new Date());
        refundMapper.insert(apply);
        log.info("用户 {} 对订单 {} 提交退款申请", userId, orderId);
    }

    @Override
    public PageResult<RefundVO> page(String role, Long userId, Long merchantId,
                                     String orderId, Integer status, Integer pageNum, Integer pageSize) {
        if (status != null && (status < 0 || status > 2)) {
            throw BizException.badRequest("退款状态只能是 0（待审核）/1（已通过）/2（已驳回）");
        }
        List<RefundApply> records;
        long total;
        long current;
        long size;

        if (Role.MERCHANT.equals(role)) {
            IPage<RefundApply> page = refundMapper.selectMerchantPage(
                    new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), merchantId, status);
            records = page.getRecords();
            total = page.getTotal();
            current = page.getCurrent();
            size = page.getSize();
        } else {
            LambdaQueryWrapper<RefundApply> query = new LambdaQueryWrapper<>();
            // 消费者只能看到自己的申请；管理员看全部
            if (Role.CONSUMER.equals(role)) {
                query.eq(RefundApply::getUserId, userId);
            }
            if (StringUtils.hasText(orderId)) {
                query.eq(RefundApply::getOrderId, orderId.trim());
            }
            if (status != null) {
                query.eq(RefundApply::getStatus, status);
            }
            query.orderByDesc(RefundApply::getCreateTime);
            Page<RefundApply> page = refundMapper.selectPage(
                    new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
            records = page.getRecords();
            total = page.getTotal();
            current = page.getCurrent();
            size = page.getSize();
        }

        List<RefundVO> list = enrich(records);
        return PageResult.of(total, list, current, size);
    }

    @Override
    public void merchantAudit(Long merchantId, Long applyId, Integer status, String rejectReason) {
        if (status == null || (status != AuditStatus.APPROVED.code() && status != AuditStatus.REJECTED.code())) {
            throw BizException.badRequest("审核结果只能是 1（同意）或 2（拒绝）");
        }
        RefundApply apply = requireApply(applyId);
        if (apply.getStatus() != AuditStatus.PENDING.code()) {
            throw BizException.badRequest("该退款申请已审核完成");
        }
        if (apply.getMerchantAuditStatus() != null
                && apply.getMerchantAuditStatus() != AuditStatus.PENDING.code()) {
            throw BizException.badRequest("商家已审核过该申请");
        }
        long belongs = refundMapper.countMerchantRefundOfOrder(apply.getOrderId(), merchantId);
        if (belongs == 0) {
            throw BizException.forbidden("该退款申请不属于当前店铺");
        }
        apply.setMerchantAuditStatus(status);
        if (status == AuditStatus.REJECTED.code()) {
            validReason(rejectReason);
            apply.setStatus(AuditStatus.REJECTED.code());
            apply.setRejectReason("商家拒绝：" + rejectReason.trim());
        }
        apply.setUpdateTime(new Date());
        refundMapper.updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAudit(Long applyId, Integer status, String rejectReason) {
        if (status == null || (status != AuditStatus.APPROVED.code() && status != AuditStatus.REJECTED.code())) {
            throw BizException.badRequest("审核结果只能是 1（通过）或 2（驳回）");
        }
        RefundApply apply = requireApply(applyId);
        if (apply.getStatus() != AuditStatus.PENDING.code()) {
            throw BizException.badRequest("该退款申请已审核完成");
        }
        if (apply.getMerchantAuditStatus() != null
                && apply.getMerchantAuditStatus() == AuditStatus.REJECTED.code()) {
            throw BizException.badRequest("商家已拒绝该申请，无需管理员再审");
        }
        apply.setAdminAuditStatus(status);
        apply.setStatus(status);
        if (status == AuditStatus.APPROVED.code()) {
            apply.setRejectReason(null);
            // 退款成功：关闭订单并回补库存（真实项目此处还会调用支付渠道退款）
            orderService.closeAfterRefund(apply.getOrderId());
            log.info("退款申请 {} 通过，订单 {} 已关闭并回补库存", applyId, apply.getOrderId());
        } else {
            validReason(rejectReason);
            apply.setRejectReason(rejectReason.trim());
        }
        apply.setUpdateTime(new Date());
        refundMapper.updateById(apply);
    }

    // ------------------------------------------------------------------

    private RefundApply requireApply(Long applyId) {
        RefundApply apply = applyId == null ? null : refundMapper.selectById(applyId);
        if (apply == null) {
            throw BizException.notFound("退款申请不存在");
        }
        return apply;
    }

    private void validReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw BizException.badRequest("请填写原因");
        }
        if (reason.length() > 200) {
            throw BizException.badRequest("原因不能超过 200 字");
        }
    }

    /** 批量补齐订单/商品/收货人信息，避免逐条查询 */
    private List<RefundVO> enrich(List<RefundApply> applies) {
        if (applies.isEmpty()) {
            return List.of();
        }
        List<String> orderIds = applies.stream().map(RefundApply::getOrderId).toList();
        Map<String, OrderInfo> orders = orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(OrderInfo::getOrderId, Function.identity(), (a, b) -> a));
        Map<String, List<OrderItem>> items = itemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds))
                .stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

        return applies.stream().map(apply -> {
            RefundVO vo = RefundVO.from(apply);
            OrderInfo order = orders.get(apply.getOrderId());
            if (order != null) {
                vo.setReceiverName(order.getReceiverName());
                vo.setReceiverPhone(order.getReceiverPhone());
                vo.setReceiverAddress(order.getReceiverAddress());
            }
            List<OrderItem> orderItems = items.getOrDefault(apply.getOrderId(), List.of());
            if (!orderItems.isEmpty()) {
                OrderItem first = orderItems.get(0);
                vo.setProductName(first.getProductName());
                vo.setProductImg(first.getProductImg());
                vo.setQuantity(first.getQuantity());
                vo.setPrice(first.getPrice());
            }
            return vo;
        }).toList();
    }
}
