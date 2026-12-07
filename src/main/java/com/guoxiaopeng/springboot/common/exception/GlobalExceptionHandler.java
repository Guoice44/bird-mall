package com.guoxiaopeng.springboot.common.exception;

import com.guoxiaopeng.springboot.common.result.ApiResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器。
 *
 * <p>旧代码把 {@code @RestControllerAdvice} 误标在 UserController / ProductController 上，
 * 导致异常处理逻辑只对单个 Controller 生效、且返回结构不统一。
 * 这里集中处理所有异常，保证任何异常都返回统一的 {@link ApiResult}。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：直接使用异常自带的 code/msg */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResult<Void>> handleBiz(BizException e, HttpServletRequest request) {
        log.warn("业务异常 [{} {}] -> {}: {}", request.getMethod(), request.getRequestURI(), e.getCode(), e.getMessage());
        HttpStatus status = HttpStatus.resolve(e.getCode());
        return ResponseEntity.status(status == null ? HttpStatus.BAD_REQUEST : status)
                .body(ApiResult.fail(e.getCode(), e.getMessage()));
    }

    /** 缺少必填请求参数 */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResult<Void>> handleMissingParam(MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(ApiResult.fail(400, "缺少必要参数：" + e.getParameterName()));
    }

    /** 参数类型转换失败（例如 userId=abc） */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResult<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(ApiResult.fail(400, "参数格式错误：" + e.getName()));
    }

    /** 请求体不是合法 JSON */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResult<Void>> handleNotReadable(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(ApiResult.fail(400, "请求体格式错误"));
    }

    /** @Valid 校验失败（表单绑定 / 请求体两种场景） */
    @ExceptionHandler({BindException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ApiResult<Void>> handleValidation(Exception e) {
        String message = "参数校验失败";
        if (e instanceof BindException bind) {
            FieldError error = bind.getBindingResult().getFieldError();
            if (error != null) {
                message = error.getDefaultMessage();
            }
        } else if (e instanceof MethodArgumentNotValidException invalid) {
            FieldError error = invalid.getBindingResult().getFieldError();
            if (error != null) {
                message = error.getDefaultMessage();
            }
        }
        return ResponseEntity.badRequest().body(ApiResult.fail(400, message));
    }

    /** 上传文件超过限制 */
    /** 访问不存在的路径 / 静态资源，统一返回 404，避免被通用异常处理成 500 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResult<Void>> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResult.fail(404, "接口不存在：" + e.getResourcePath()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResult<Void>> handleUploadSize(MaxUploadSizeExceededException e) {
        return ResponseEntity.badRequest().body(ApiResult.fail(400, "上传文件过大，请压缩后重试"));
    }

    /** 兜底异常：记录日志并返回 500，避免把堆栈直接暴露给前端 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> handleOther(Exception e, HttpServletRequest request) {
        log.error("系统异常 [{} {}]", request.getMethod(), request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResult.fail(500, "服务器开小差了，请稍后再试"));
    }
}
