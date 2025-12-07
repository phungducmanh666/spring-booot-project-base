package com.datn.servicesv2.exception;

import com.datn.servicesv2.dto.ErrorCode;

/**
 * Exception thrown for business logic violations.
 * Used for domain-specific errors that don't fit other categories.
 * 
 * Example usage:
 * 
 * <pre>
 * if (account.getBalance() < amount) {
 *     throw new BusinessException(
 *             ErrorCode.RES_003,
 *             "Insufficient balance",
 *             "Current balance: " + account.getBalance() + ", Required: " + amount);
 * }
 * </pre>
 */
public class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(ErrorCode errorCode, String message, String details) {
        super(errorCode, message, details);
    }

    public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
