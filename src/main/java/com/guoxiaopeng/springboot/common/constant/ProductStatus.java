package com.guoxiaopeng.springboot.common.constant;

/** 商品状态：0 已下架 / 1 待审核 / 2 已上架 */
public enum ProductStatus {

    OFF(0, "已下架"),
    AUDITING(1, "待审核"),
    ON_SALE(2, "已上架");

    private final int code;
    private final String label;

    ProductStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int code() {
        return code;
    }

    public String label() {
        return label;
    }

    public static String textOf(Integer code) {
        if (code == null) {
            return "未知状态";
        }
        for (ProductStatus status : values()) {
            if (status.code == code) {
                return status.label;
            }
        }
        return "未知状态";
    }
}
