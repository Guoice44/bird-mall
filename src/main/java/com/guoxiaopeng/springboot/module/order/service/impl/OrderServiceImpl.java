package com.guoxiaopeng.springboot.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.OrderStatus;
import com.guoxiaopeng.springboot.common.constant.ProductStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.OrderNoUtils;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.cart.entity.ShoppingCart;
import com.guoxiaopeng.springboot.module.cart.mapper.ShoppingCartMapper;
import com.guoxiaopeng.springboot.module.cart.service.CartService;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.mapper.MerchantInfoMapper;
import com.guoxiaopeng.springboot.module.order.entity.OrderInfo;
import com.guoxiaopeng.springboot.module.order.entity.OrderItem;
import com.guoxiaopeng.springboot.module.order.mapper.OrderInfoMapper;
import com.guoxiaopeng.springboot.module.order.mapper.OrderItemMapper;
import com.guoxiaopeng.springboot.module.order.service.OrderService;
import com.guoxiaopeng.springboot.module.order.vo.OrderItemVO;
import com.guoxiaopeng.springboot.module.order.vo.OrderVO;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import com.guoxiaopeng.springboot.module.product.mapper.ProductInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 订单域服务实现 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderInfoMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final ProductInfoMapper productMapper;
    private final ShoppingCartMapper cartMapper;
    private final CartService cartService;
    private final MerchantInfoMapper merchantMapper;

    // ==================================================================
    // 下单
    // ==================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createDirect(Long userId, Long productId, Integer quantity,
                                String receiverName, String receiverPhone, String receiverAddress) {
        Validators.positiveId(productId, "商品ID");
        if (quantity == null || quantity <= 0) {
            throw BizException.badRequest("购买数量必须大于 0");
        }
        checkReceiver(receiverName, receiverPhone, receiverAddress);

        ProductInfo product = productMapper.selectById(productId);
        requirePurchasable(product, quantity);
        // 原子扣库存：返回 0 说明被别人抢先买走了
        if (productMapper.deductStock(productId, quantity) == 0) {
            throw BizException.badRequest("库存不足，请刷新后重试");
        }

        OrderInfo order = buildOrder(userId, receiverName, receiverPhone, receiverAddress);
        BigDecimal amount = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        order.setTotalAmount(amount);
        order.setPayAmount(amount);
        orderMapper.insert(order);

        OrderItem item = buildItem(order.getOrderId(), product, quantity);
        itemMapper.insert(item);

        return toVOList(List.of(order)).get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<OrderVO> createFromCart(Long userId, List<Long> cartIds,
                                        String receiverName, String receiverPhone, String receiverAddress) {
        if (cartIds == null || cartIds.isEmpty()) {
            throw BizException.badRequest("请选择要结算的商品");
        }
        checkReceiver(receiverName, receiverPhone, receiverAddress);

        List<ShoppingCart> carts = cartMapper.selectList(new LambdaQueryWrapper<ShoppingCart>()
                .eq(ShoppingCart::getUserId, userId)
                .in(ShoppingCart::getCartId, cartIds));
        if (carts.size() != cartIds.size()) {
            throw BizException.badRequest("购物车数据已变化，请刷新页面后重试");
        }

        List<ProductInfo> products = productMapper.selectBatchIds(
                carts.stream().map(ShoppingCart::getProductId).toList());
        Map<Long, ProductInfo> productMap = products.stream()
                .collect(Collectors.toMap(ProductInfo::getProductId, p -> p));

        // 按商家分组，一个商家生成一个订单（类似淘宝/京东的拆单）
        Map<Long, List<ShoppingCart>> byMerchant = new LinkedHashMap<>();
        for (ShoppingCart cart : carts) {
            ProductInfo product = productMap.get(cart.getProductId());
            requirePurchasable(product, cart.getQuantity());
            byMerchant.computeIfAbsent(product.getMerchantId(), k -> new ArrayList<>()).add(cart);
        }

        List<OrderInfo> created = new ArrayList<>();
        for (Map.Entry<Long, List<ShoppingCart>> entry : byMerchant.entrySet()) {
            BigDecimal total = BigDecimal.ZERO;
            List<OrderItem> items = new ArrayList<>();
            for (ShoppingCart cart : entry.getValue()) {
                ProductInfo product = productMap.get(cart.getProductId());
                if (productMapper.deductStock(product.getProductId(), cart.getQuantity()) == 0) {
                    throw BizException.badRequest("「" + product.getProductName() + "」库存不足，请调整数量");
                }
                BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
                total = total.add(subtotal);
                items.add(buildItem(null, product, cart.getQuantity()));
            }
            OrderInfo order = buildOrder(userId, receiverName, receiverPhone, receiverAddress);
            order.setTotalAmount(total);
            order.setPayAmount(total);
            orderMapper.insert(order);
            for (OrderItem item : items) {
                item.setOrderId(order.getOrderId());
                itemMapper.insert(item);
            }
            created.add(order);
        }

        // 全部下单成功后再清空购物车（事务保证要么全成功要么全回滚）
        cartService.removeAfterOrder(userId, cartIds);
        return toVOList(created);
    }

    // ==================================================================
    // 查询
    // ==================================================================

    @Override
    public PageResult<OrderVO> pageForConsumer(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        // status 为空表示「全部订单」，只有显式传入非法值才拒绝
        if (status != null && !OrderStatus.isValid(status)) {
            throw BizException.badRequest("订单状态只能是 0~4");
        }
        LambdaQueryWrapper<OrderInfo> query = new LambdaQueryWrapper<>();
        query.eq(OrderInfo::getUserId, userId);
        if (status != null) {
            query.eq(OrderInfo::getStatus, status);
        }
        query.orderByDesc(OrderInfo::getCreateTime);
        Page<OrderInfo> page = orderMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        return PageResult.ofList(page, this::toVOList);
    }

    @Override
    public PageResult<OrderVO> pageForMerchant(Long merchantId, Integer status, Integer pageNum, Integer pageSize) {
        IPage<OrderInfo> page = orderMapper.selectMerchantOrderPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), merchantId, status);
        List<OrderVO> list = toVOList(page.getRecords());
        return PageResult.of(page.getTotal(), list, page.getCurrent(), page.getSize());
    }

    @Override
    public OrderVO detail(String orderId) {
        OrderInfo order = requireOrder(orderId);
        return toVOList(List.of(order)).get(0);
    }

    // ==================================================================
    // 状态流转
    // ==================================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, String orderId) {
        OrderInfo order = requireOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作他人的订单");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.code()
                && order.getStatus() != OrderStatus.PENDING_SHIPMENT.code()) {
            throw BizException.badRequest("当前状态不可取消，如需退款请提交退款申请");
        }
        if (orderMapper.markCancelled(orderId) == 0) {
            throw BizException.badRequest("订单状态已变化，请刷新后重试");
        }
        restoreStock(orderId);
    }

    @Override
    public void confirmReceipt(Long userId, String orderId) {
        OrderInfo order = requireOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作他人的订单");
        }
        if (order.getStatus() != OrderStatus.PENDING_RECEIPT.code()) {
            throw BizException.badRequest("订单当前状态不可确认收货");
        }
        if (orderMapper.markCompleted(orderId) == 0) {
            throw BizException.badRequest("订单状态已变化，请刷新后重试");
        }
    }

    @Override
    public void ship(Long merchantId, String orderId, String logisticsNo) {
        if (logisticsNo == null || logisticsNo.isBlank()) {
            throw BizException.badRequest("物流单号不能为空");
        }
        OrderInfo order = requireOrder(orderId);
        long merchantItems = orderMapper.countMerchantItems(orderId, merchantId);
        long allItems = orderMapper.countItems(orderId);
        if (merchantItems == 0 || merchantItems != allItems) {
            throw BizException.forbidden("该订单不属于当前店铺，无法发货");
        }
        if (order.getStatus() != OrderStatus.PENDING_SHIPMENT.code()) {
            throw BizException.badRequest("订单当前状态不可发货");
        }
        if (orderMapper.markShipped(orderId, logisticsNo.trim()) == 0) {
            throw BizException.badRequest("订单状态已变化，请刷新后重试");
        }
    }

    @Override
    public void markPaid(String orderId, String payType, String payNo, Date payTime) {
        if (orderMapper.markPaid(orderId, payType, payNo, payTime) == 0) {
            throw BizException.badRequest("订单不可支付（可能已支付或已取消）");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeAfterRefund(String orderId) {
        OrderInfo order = requireOrder(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED.code()) {
            return;
        }
        if (orderMapper.markClosedAfterRefund(orderId) == 0) {
            throw BizException.badRequest("订单当前状态不支持退款关闭");
        }
        restoreStock(orderId);
    }

    @Override
    public OrderInfo requireOrder(String orderId) {
        OrderInfo order = orderId == null ? null : orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        return order;
    }

    @Override
    public boolean containsMerchant(String orderId, Long merchantId) {
        return orderMapper.countMerchantItems(orderId, merchantId) > 0;
    }

    // ==================================================================
    // 内部工具
    // ==================================================================

    private void restoreStock(String orderId) {
        List<OrderItem> items = itemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            productMapper.restoreStock(item.getProductId(), item.getQuantity());
        }
        log.info("订单 {} 已取消，回补库存 {} 项", orderId, items.size());
    }

    private OrderInfo buildOrder(Long userId, String receiverName, String receiverPhone, String receiverAddress) {
        OrderInfo order = new OrderInfo();
        order.setOrderId(OrderNoUtils.nextOrderNo());
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING_PAYMENT.code());
        order.setReceiverName(receiverName.trim());
        order.setReceiverPhone(receiverPhone.trim());
        order.setReceiverAddress(receiverAddress.trim());
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        return order;
    }

    private OrderItem buildItem(String orderId, ProductInfo product, Integer quantity) {
        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setProductId(product.getProductId());
        // 快照商品信息：后续商品改名/改价不影响历史订单
        item.setProductName(product.getProductName());
        item.setProductImg(product.getCoverImg());
        item.setPrice(product.getPrice());
        item.setQuantity(quantity);
        item.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        item.setCreateTime(new Date());
        return item;
    }

    private void requirePurchasable(ProductInfo product, Integer quantity) {
        if (product == null) {
            throw BizException.notFound("商品不存在或已删除");
        }
        if (product.getStatus() == null || product.getStatus() != ProductStatus.ON_SALE.code()) {
            throw BizException.badRequest("商品「" + product.getProductName() + "」已下架");
        }
        if (product.getStock() == null || product.getStock() < quantity) {
            throw BizException.badRequest("商品「" + product.getProductName() + "」库存不足");
        }
    }

    private void checkReceiver(String receiverName, String receiverPhone, String receiverAddress) {
        if (receiverName == null || receiverName.isBlank()) {
            throw BizException.badRequest("收货人姓名不能为空");
        }
        Validators.phone(receiverPhone);
        if (receiverAddress == null || receiverAddress.isBlank()) {
            throw BizException.badRequest("收货地址不能为空");
        }
    }

    private List<OrderVO> toVOList(Collection<OrderInfo> orders) {
        if (orders == null || orders.isEmpty()) {
            return List.of();
        }
        List<String> orderIds = orders.stream().map(OrderInfo::getOrderId).toList();
        Map<String, List<OrderItem>> itemsByOrder = itemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds))
                .stream().collect(Collectors.groupingBy(OrderItem::getOrderId));

        Collection<Long> productIds = itemsByOrder.values().stream().flatMap(List::stream)
                .map(OrderItem::getProductId).distinct().toList();
        Map<Long, ProductInfo> products = productIds.isEmpty() ? Map.of()
                : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductInfo::getProductId, p -> p, (a, b) -> a));
        Collection<Long> merchantIds = products.values().stream().map(ProductInfo::getMerchantId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, String> merchantNames = merchantIds.isEmpty() ? Map.of()
                : merchantMapper.selectBatchIds(merchantIds).stream()
                .collect(Collectors.toMap(MerchantInfo::getMerchantId, MerchantInfo::getMerchantName, (a, b) -> a));

        List<OrderVO> result = new ArrayList<>();
        for (OrderInfo order : orders) {
            List<OrderItem> items = itemsByOrder.getOrDefault(order.getOrderId(), List.of());
            OrderVO vo = new OrderVO();
            vo.setOrderId(order.getOrderId());
            vo.setUserId(order.getUserId());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setPayAmount(order.getPayAmount());
            vo.setPayType(order.getPayType());
            vo.setPayNo(order.getPayNo());
            vo.setPayTime(order.getPayTime());
            vo.setLogisticsNo(order.getLogisticsNo());
            vo.setReceiverName(order.getReceiverName());
            vo.setReceiverPhone(order.getReceiverPhone());
            vo.setReceiverAddress(order.getReceiverAddress());
            vo.setCreateTime(order.getCreateTime());
            vo.applyStatus(order.getStatus());
            vo.setItems(items.stream().map(OrderItemVO::from).toList());
            vo.setItemCount(items.stream().mapToInt(OrderItem::getQuantity).sum());
            if (!items.isEmpty()) {
                OrderItem first = items.get(0);
                ProductInfo product = products.get(first.getProductId());
                vo.setProductName(first.getProductName());
                vo.setImgUrl(first.getProductImg());
                vo.setPrice(first.getPrice());
                vo.setQuantity(first.getQuantity());
                if (product != null) {
                    vo.setMerchantId(product.getMerchantId());
                    vo.setMerchantName(merchantNames.getOrDefault(product.getMerchantId(), "未知商家"));
                }
            }
            result.add(vo);
        }
        return result;
    }
}
