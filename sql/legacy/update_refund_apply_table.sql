-- 添加商家审核状态字段
ALTER TABLE refund_apply ADD COLUMN merchant_audit_status tinyint NOT NULL DEFAULT 0 COMMENT '商家审核状态：0待审核 1同意 2拒绝' AFTER status;

-- 添加管理员审核状态字段
ALTER TABLE refund_apply ADD COLUMN admin_audit_status tinyint NOT NULL DEFAULT 0 COMMENT '管理员审核状态：0待审核 1同意 2拒绝' AFTER merchant_audit_status;