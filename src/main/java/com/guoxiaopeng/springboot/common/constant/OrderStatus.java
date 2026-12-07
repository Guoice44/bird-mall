package com.guoxiaopeng.springboot.common.constant;

/**
 * 订单状态机。
 *
 * <pre>
 * 0 待支付 --支付--> 1 待发货 --发货--> 2 待收货 --确认收货--> 3 已完成
 *    |                  |
 *    +--取消--> 4 已取消 &lt;--取消(未发货)--+
 * </pre>
 */
public enum OrderStatus {

    PENDING_PAYMENT(0, "待支付"),
    PENDING_SHIPMENT(1, "待发货"),
    PENDING_RECEIPT(2, "待收货"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String label;

    OrderStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int code() {
        return code;
    }

    public String label() {
        return label;
    }

    public static boolean isValid(Integer code) {
        return code != null && code >= 0 && code <= 4;
    }

    public static String textOf(Integer code) {
        if (code == null) {
            return "未知状态";
        }
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status.label;
            }
        }
        return "未知状态";
    }
}
