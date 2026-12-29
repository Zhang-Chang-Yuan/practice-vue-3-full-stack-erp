package com.erp.common;

/**
 * 业务异常（用于校验失败等可预期错误）
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
