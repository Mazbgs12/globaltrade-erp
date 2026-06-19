package com.globaltrade.scf_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO untuk pengajuan bid factoring oleh Bank Mitra.
 * Validasi yield_persen sesuai DDL: CHECK (Yield_Persen BETWEEN 0.01 AND 99.99).
 */
@Data
public class BiddingRequest {

    /**
     * ID Bank yang mengajukan bid.
     */
    @NotBlank(message = "ID Bank tidak boleh kosong")
    @Size(max = 10, message = "ID Bank maksimal 10 karakter")
    private String idBank;

    /**
     * Yield dalam persen — harus antara 0.01 dan 99.99.
     * Sesuai DDL: CHECK (Yield_Persen BETWEEN 0.01 AND 99.99).
     */
    @NotNull(message = "Yield persen tidak boleh kosong")
    @DecimalMin(value = "0.01", message = "Yield persen minimal 0.01")
    @DecimalMax(value = "99.99", message = "Yield persen maksimal 99.99")
    private BigDecimal yieldPersen;
}
