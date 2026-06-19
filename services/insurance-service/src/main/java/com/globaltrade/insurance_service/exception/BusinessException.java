package com.globaltrade.insurance_service.exception;

/**
 * Exception untuk pelanggaran aturan bisnis — dikembalikan sebagai HTTP 400 Bad Request.
 * Contoh: invoice belum Overdue, status klaim tidak valid, dsb.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
