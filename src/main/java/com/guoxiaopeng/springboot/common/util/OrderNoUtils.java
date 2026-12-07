package com.guoxiaopeng.springboot.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 单号生成器。
 *
 * <p>旧实现 {@code 时间戳 + Random} 在并发下可能重复，且长度固定 20 位。
 * 这里使用「时间戳 + 线程安全随机数 + 自增序列」三重保险，并保持 <= 32 位以适配表结构。
 */
public final class OrderNoUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static int sequence = 0;

    private OrderNoUtils() {
    }

    /** 订单号：17 位时间 + 6 位随机 + 3 位自增，共 26 位 */
    public static synchronized String nextOrderNo() {
        sequence = (sequence + 1) % 1000;
        return LocalDateTime.now().format(FORMATTER)
                + Validators.randomDigits(6)
                + String.format("%03d", sequence);
    }

    /** 支付流水号：P + 25 位 = 26 位，符合 varchar(64) */
    public static synchronized String nextPayNo() {
        sequence = (sequence + 1) % 1000;
        return "P" + LocalDateTime.now().format(FORMATTER)
                + Validators.randomDigits(4)
                + String.format("%03d", sequence);
    }
}
