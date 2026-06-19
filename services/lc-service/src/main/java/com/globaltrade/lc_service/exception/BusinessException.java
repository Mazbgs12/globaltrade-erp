package com.globaltrade.lc_service.exception;

/**
 * Exception untuk pelanggaran aturan bisnis (dikembalikan sebagai HTTP 400).
 * Contoh: LC bukan status "Proses" saat settlement, referensi importir tidak ditemukan, dsb.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
