package com.guoxiaopeng.springboot.module.statistics.service;

import java.util.Map;

/** 数据统计服务 */
public interface StatisticsService {

    /** 平台概览（管理员） */
    Map<String, Object> platformOverview();

    /** 商家经营数据 */
    Map<String, Object> merchantStatistics(Long merchantId, String startTime, String endTime);

    /** 首页展示用的轻量统计 */
    Map<String, Object> homeSummary();
}
