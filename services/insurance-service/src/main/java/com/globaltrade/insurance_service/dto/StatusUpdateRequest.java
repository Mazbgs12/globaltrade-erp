package com.globaltrade.insurance_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO untuk request update status klaim (dari asuransi/ECA atau internal).
 * Digunakan oleh PUT /api/v1/insurance/claim/{id}/status
 * dan POST /api/v1/insurance/claim/{id}/decision (simulasi webhook ECA).
 */
@Data
public class StatusUpdateRequest {

    /**
     * Status baru yang diinginkan — harus salah satu dari:
     * Review, Pending, Approved, Rejected.
     */
    @NotBlank(message = "Status tidak boleh kosong")
    private String status;

    /**
     * Catatan tambahan dari asuransi/ECA (opsional).
     * Digunakan khususnya pada endpoint /decision (simulasi webhook).
     */
    private String catatan;
}
