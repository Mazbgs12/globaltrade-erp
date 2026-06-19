package com.globaltrade.scf_service.exception;

/**
 * Exception untuk pelanggaran aturan bisnis — dikembalikan sebagai HTTP 400 Bad Request.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
