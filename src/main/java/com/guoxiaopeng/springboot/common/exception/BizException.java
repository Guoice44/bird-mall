package com.guoxiaopeng.springboot.common.exception;

import lombok.Getter;

/**
 * 业务异常。
 *
 * <p>Service 层遇到「业务规则不满足」时直接抛出本异常，
 * 由 {@link GlobalExceptionHandler} 统一转成 {@code {code, msg}} 响应，
 * 从而避免旧代码里每个方法都返回 {@code Map} 并手工塞 code/msg 的写法。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static BizException badRequest(String message) {
        return new BizException(400, message);
    }

    public static BizException unauthorized(String message) {
        return new BizException(401, message);
    }

    public static BizException forbidden(String message) {
        return new BizException(403, message);
    }

    public static BizException notFound(String message) {
        return new BizException(404, message);
    }

    public static BizException conflict(String message) {
        return new BizException(409, message);
    }
}
