package com.guoxiaopeng.springboot.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结构。
 *
 * <p>全站接口统一返回 {@code {code, msg, data}}：
 * <ul>
 *   <li>code = 200 表示成功；</li>
 *   <li>code = 400/401/403/404/500 表示各类业务或系统错误；</li>
 *   <li>msg 为提示文案，供前端直接展示；</li>
 *   <li>data 为业务数据，可能为 null。</li>
 * </ul>
 *
 * <p>相比原来各个 Controller 里手工拼 {@code HashMap}，这样能保证字段稳定、
 * 类型安全，也便于全局异常处理统一返回。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {

    /** 业务状态码：200 成功，其他见 GlobalExceptionHandler */
    private int code;
    /** 提示信息 */
    private String msg;
    /** 业务数据 */
    private T data;

    public static <T> ApiResult<T> ok() {
        return new ApiResult<>(200, "操作成功", null);
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(200, "操作成功", data);
    }

    public static <T> ApiResult<T> ok(String msg, T data) {
        return new ApiResult<>(200, msg, data);
    }

    public static <T> ApiResult<T> fail(int code, String msg) {
        return new ApiResult<>(code, msg, null);
    }
}
