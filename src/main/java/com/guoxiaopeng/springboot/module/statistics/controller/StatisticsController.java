package com.guoxiaopeng.springboot.module.statistics.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.module.merchant.service.MerchantService;
import com.guoxiaopeng.springboot.module.statistics.service.StatisticsService;
import com.guoxiaopeng.springboot.security.PublicApi;
import com.guoxiaopeng.springboot.security.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 统计接口 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final MerchantService merchantService;

    /** 首页轻量数据（公开） */
    @PublicApi
    @GetMapping("/home")
    public ApiResult<Map<String, Object>> home() {
        return ApiResult.ok(statisticsService.homeSummary());
    }

    /** 平台概览（管理员） */
    @RequireRole(Role.ADMIN)
    @GetMapping("/overview")
    public ApiResult<Map<String, Object>> overview() {
        return ApiResult.ok(statisticsService.platformOverview());
    }

    /** 商家经营数据（商家，merchantId 参数兼容旧前端，实际以登录身份为准） */
    @RequireRole(Role.MERCHANT)
    @GetMapping("/merchant")
    public ApiResult<Map<String, Object>> merchant(@RequestParam(value = "startTime", required = false) String startTime,
                                                   @RequestParam(value = "endTime", required = false) String endTime) {
        return ApiResult.ok(statisticsService.merchantStatistics(merchantService.currentMerchantId(), startTime, endTime));
    }
}
