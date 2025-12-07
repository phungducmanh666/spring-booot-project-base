package com.datn.servicesv2.exception;

import com.datn.servicesv2.dto.ErrorCode;
import lombok.Getter;

/**
 * Base exception class for all custom application exceptions.
 * Provides support for error codes and detailed messages.
 */
@Getter
public class BaseException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String details;

    public BaseException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.details = null;
    }

    public BaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.details = null;
    }

    public BaseException(ErrorCode errorCode, String message, String details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }

    public BaseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.details = null;
    }

    public BaseException(ErrorCode errorCode, String message, String details, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.details = details;
    }
}
