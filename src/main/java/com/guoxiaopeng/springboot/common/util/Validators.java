package com.guoxiaopeng.springboot.common.util;

import com.guoxiaopeng.springboot.common.exception.BizException;

import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * 常用参数校验。
 *
 * <p>旧代码在每个 Controller 里重复写 if-else 拼错误 Map，
 * 这里集中成「不通过就抛 BizException」，Controller 只专注参数接收。
 */
public final class Validators {

    /** 手机号：11 位中国大陆号码 */
    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    /** 用户名：3~15 位，字母/数字/下划线 */
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{3,15}$");
    /** 邮箱：常规格式校验，长度不超过 100 */
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validators() {
    }

    public static String username(String value) {
        if (value == null || value.isBlank()) {
            throw BizException.badRequest("用户名不能为空");
        }
        String trimmed = value.trim();
        if (!USERNAME.matcher(trimmed).matches()) {
            throw BizException.badRequest("用户名需为 3~15 位字母、数字或下划线");
        }
        return trimmed;
    }

    public static String password(String value) {
        if (value == null || value.isBlank()) {
            throw BizException.badRequest("密码不能为空");
        }
        if (value.length() < 6 || value.length() > 20) {
            throw BizException.badRequest("密码长度需为 6~20 位");
        }
        return value;
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            throw BizException.badRequest("手机号不能为空");
        }
        if (!PHONE.matcher(value.trim()).matches()) {
            throw BizException.badRequest("手机号格式不正确（需为 11 位有效手机号）");
        }
        return value.trim();
    }

    /** 邮箱校验：非空 + 格式 + 长度 */
    public static String email(String value) {
        if (value == null || value.isBlank()) {
            throw BizException.badRequest("邮箱不能为空");
        }
        String trimmed = value.trim().toLowerCase();
        if (trimmed.length() > 100) {
            throw BizException.badRequest("邮箱长度不能超过 100 个字符");
        }
        if (!EMAIL.matcher(trimmed).matches()) {
            throw BizException.badRequest("邮箱格式不正确");
        }
        return trimmed;
    }

    /** 6 位数字验证码 */
    public static String code(String value) {
        if (value == null || !value.trim().matches("^\\d{6}$")) {
            throw BizException.badRequest("验证码应为 6 位数字");
        }
        return value.trim();
    }

    public static String reason(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw BizException.badRequest(fieldName + "不能为空");
        }
        if (value.length() > maxLength) {
            throw BizException.badRequest(fieldName + "长度不能超过 " + maxLength + " 字");
        }
        return value.trim();
    }

    public static Long positiveId(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw BizException.badRequest(fieldName + "格式错误");
        }
        return value;
    }

    public static int pageNum(Integer value) {
        return (value == null || value < 1) ? 1 : value;
    }

    public static int pageSize(Integer value) {
        if (value == null || value < 1) {
            return 10;
        }
        if (value > 100) {
            throw BizException.badRequest("每页条数不能超过 100");
        }
        return value;
    }

    /** 生成 6 位随机数字，用于订单号/支付流水号 */
    public static String randomDigits(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }
}
