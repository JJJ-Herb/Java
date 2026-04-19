package com.exam.common;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBiz(BizException e) {
        log.warn("[异常] 业务异常 | code={} | message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        FieldError fe = e.getBindingResult().getFieldError();
        String msg = fe != null ? fe.getDefaultMessage() : "参数错误";
        log.warn("[异常] 参数校验失败 | field={} | message={}",
                fe != null ? fe.getField() : "", msg);
        return Result.fail(400, msg);
    }

    @ExceptionHandler(DisabledException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleDisabled(DisabledException e) {
        log.warn("[异常] 登录失败-账号已禁用 | message={}", e.getMessage());
        return Result.fail(401, "账号已禁用");
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleAuthentication(AuthenticationException e) {
        log.warn("[异常] 认证失败 | type={} | message={}",
                e.getClass().getSimpleName(), e.getMessage());
        return Result.fail(401, "用户名或密码错误");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleAccessDenied(AccessDeniedException e) {
        log.warn("[异常] 无权限访问 | message={}", e.getMessage());
        return Result.fail(403, "无权限");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleMaxUpload(MaxUploadSizeExceededException e) {
        log.warn("[异常] 上传文件过大 | message={}", e.getMessage());
        return Result.fail(400, "上传文件超过大小限制（见服务端 spring.servlet.multipart 配置）");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleOther(Exception e) {
        log.error("[异常] 未处理异常 | type={} | message={}",
                e.getClass().getName(), e.getMessage(), e);
        return Result.fail(500, e.getMessage() != null ? e.getMessage() : "服务器错误");
    }
}
