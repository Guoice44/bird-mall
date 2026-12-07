package com.guoxiaopeng.springboot.module.statistics.service.impl;

import com.guoxiaopeng.springboot.module.statistics.mapper.StatisticsMapper;
import com.guoxiaopeng.springboot.module.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** 数据统计服务实现 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public Map<String, Object> platformOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        // 字段名沿用旧接口文档，避免后台页面改动
        data.put("totalUser", statisticsMapper.countUsers());
        data.put("totalMerchant", statisticsMapper.countMerchants());
        data.put("totalProduct", statisticsMapper.countProducts());
        data.put("totalOrder", statisticsMapper.countOrders());
        data.put("totalSales", nullToZero(statisticsMapper.sumSales()));
        // 新增：更细的管理指标
        data.put("todayOrder", statisticsMapper.countTodayOrders());
        data.put("todaySales", nullToZero(statisticsMapper.sumTodaySales()));
        data.put("pendingMerchant", statisticsMapper.countPendingMerchants());
        data.put("pendingRefund", statisticsMapper.countPendingRefunds());
        return data;
    }

    @Override
    public Map<String, Object> merchantStatistics(Long merchantId, String startTime, String endTime) {
        String start = normalizeDate(startTime);
        String end = normalizeDate(endTime);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalOrder", statisticsMapper.countMerchantOrders(merchantId, start, end));
        data.put("totalSales", nullToZero(statisticsMapper.sumMerchantSales(merchantId, start, end)));
        data.put("pendingShip", statisticsMapper.countMerchantPendingShip(merchantId));
        data.put("productSalesList", statisticsMapper.selectMerchantProductSales(merchantId, start, end));
        return data;
    }

    /**
     * 前端日期选择器清空时会传空字符串。
     * 空字符串不能直接参与 DATE 比较，否则 MySQL 会抛 Incorrect DATE value: ''。
     */
    private String normalizeDate(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public Map<String, Object> homeSummary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("onSaleProduct", statisticsMapper.countOnSaleProducts());
        data.put("merchant", statisticsMapper.countMerchants());
        data.put("order", statisticsMapper.countOrders());
        return data;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
