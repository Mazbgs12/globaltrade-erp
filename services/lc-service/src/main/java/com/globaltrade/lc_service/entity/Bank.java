package com.globaltrade.lc_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_bank")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bank {

    @Id
    @Column(name = "ID_Bank", length = 10, nullable = false)
    private String idBank;

    @Column(name = "Nama_Bank", length = 50, nullable = false)
    private String namaBank;

    @Column(name = "Swift_Code", length = 11, nullable = false, unique = true)
    private String swiftCode;
}
