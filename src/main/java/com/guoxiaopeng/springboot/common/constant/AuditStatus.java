package com.guoxiaopeng.springboot.common.constant;

/** 审核状态：入驻商家、退款等场景共用 0 待审核 / 1 通过 / 2 驳回 */
public enum AuditStatus {

    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已驳回");

    private final int code;
    private final String label;

    AuditStatus(int code, String label) {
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
        for (AuditStatus status : values()) {
            if (status.code == code) {
                return status.label;
            }
        }
        return "未知状态";
    }
}
