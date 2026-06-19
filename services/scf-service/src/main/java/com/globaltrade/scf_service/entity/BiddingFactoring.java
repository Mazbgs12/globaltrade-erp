package com.globaltrade.scf_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity untuk tb_bidding_factoring — Penawaran bid oleh Bank Mitra di SCF Marketplace.
 * @Check memirror constraint DDL: Yield_Persen BETWEEN 0.01 AND 99.99.
 */
@Entity
@Table(name = "tb_bidding_factoring")
@Check(constraints = "Yield_Persen BETWEEN 0.01 AND 99.99")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingFactoring {

    @Id
    @Column(name = "ID_Bidding", length = 20, nullable = false)
    private String idBidding;

    @Column(name = "ID_Invoice", length = 20, nullable = false)
    private String idInvoice;

    @Column(name = "ID_Bank", length = 10, nullable = false)
    private String idBank;

    /**
     * Yield_Persen: DECIMAL(5,2), CHECK BETWEEN 0.01 AND 99.99.
     */
    @Column(name = "Yield_Persen", nullable = false, precision = 5, scale = 2)
    private BigDecimal yieldPersen;

    @Column(name = "Waktu_Bid", nullable = false)
    private LocalDateTime waktuBid;

    /**
     * Status_Bid: Pending | Won | Lost.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "Status_Bid", nullable = false, length = 10)
    @Builder.Default
    private StatusBid statusBid = StatusBid.Pending;

    public enum StatusBid {
        Pending, Won, Lost
    }
}
