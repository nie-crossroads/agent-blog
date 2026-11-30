package com.blog.common;

import com.blog.cadenza.CadenzaTokens;
import com.blog.service.LogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Resource
    private LogService logService;

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ErrorBody> handleBiz(BizException e) {
        ErrorCode errorCode = e.getErrorCode();
        if (errorCode.getStatus().is5xxServerError()) {
            log.error("业务异常 {}", errorCode.getCode(), e);
        }
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorBody.of(errorCode));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(err -> err.getDefaultMessage())
                .orElse(ErrorCode.PARAM_INVALID.getMessage());
        logCadenzaFail(message);
        return of(ErrorCode.fromMessage(message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorBody> handleConstraint(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .findFirst()
                .map(v -> v.getMessage())
                .orElse(ErrorCode.PARAM_INVALID.getMessage());
        return of(ErrorCode.fromMessage(message));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorBody> handleMediaType(HttpMediaTypeNotSupportedException e) {
        logCadenzaFail(ErrorCode.UNSUPPORTED_MEDIA_TYPE.getMessage());
        return of(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorBody> handleUnreadable(HttpMessageNotReadableException e) {
        logCadenzaFail(ErrorCode.INVALID_JSON.getMessage());
        return of(ErrorCode.INVALID_JSON);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorBody> handleNotFound(NoResourceFoundException e) {
        log.warn("公网自动化漏洞扫描器扫描的资源不存在", e);
        return of(ErrorCode.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleOther(Exception e) {
        log.error("未处理异常", e);
        logService.recordFail("系统异常", e);
        return of(ErrorCode.INTERNAL_ERROR);
    }

    private void logCadenzaFail(String message) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String uri = request.getRequestURI();
        if (uri == null || !uri.contains("/api/cadenza")) {
            return;
        }
        LogService.runBound(CadenzaTokens.MUSIC_PLATFORM_ID, () -> logService.recordFail("添加音乐", message));
    }

    private static ResponseEntity<ErrorBody> of(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorBody.of(errorCode));
    }
}
