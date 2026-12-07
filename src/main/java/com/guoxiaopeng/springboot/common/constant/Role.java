package com.guoxiaopeng.springboot.common.constant;

import java.util.Arrays;

/**
 * 角色常量。
 *
 * <p>旧代码在 20 多处直接写字符串 "consumer"/"merchant"/"admin"，
 * 拼写错误只有在运行时才会暴露，因此统一收敛到这里。
 */
public final class Role {

    public static final String CONSUMER = "consumer";
    public static final String MERCHANT = "merchant";
    public static final String ADMIN = "admin";

    private Role() {
    }

    /** 注册时只允许普通用户与商家 */
    public static boolean canRegister(String role) {
        return CONSUMER.equals(role) || MERCHANT.equals(role);
    }

    public static boolean isValid(String role) {
        return CONSUMER.equals(role) || MERCHANT.equals(role) || ADMIN.equals(role);
    }

    /** 给前端展示用的中文名 */
    public static String labelOf(String role) {
        if (role == null) {
            return "未知角色";
        }
        return switch (role) {
            case CONSUMER -> "消费者";
            case MERCHANT -> "商家";
            case ADMIN -> "管理员";
            default -> role;
        };
    }

    public static String[] all() {
        return new String[]{CONSUMER, MERCHANT, ADMIN};
    }

    public static String desc() {
        return "角色值只能是 " + String.join(" / ", Arrays.asList(all()));
    }
}
