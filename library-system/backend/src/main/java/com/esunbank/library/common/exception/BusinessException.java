package com.esunbank.library.common.exception;

/**
 * 業務例外：業務層遇到可預期的業務錯誤時拋出。
 * 由 GlobalExceptionHandler 統一轉換為 API 回應。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
