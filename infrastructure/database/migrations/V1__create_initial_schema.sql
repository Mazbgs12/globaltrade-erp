-- ============================================================
-- GlobalTrade ERP - Initial Schema (PostgreSQL Compatible)
-- Source: docs/09_erd_schema.md (DDL Final)
-- ============================================================

CREATE TABLE IF NOT EXISTS tb_korporat (
    ID_Korporat     VARCHAR(15) PRIMARY KEY,
    Nama_Perusahaan VARCHAR(100) NOT NULL,
    Tipe_Korporat   VARCHAR(10) NOT NULL CHECK (Tipe_Korporat IN ('Eksportir','Importir')),
    Alamat          VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_bank (
    ID_Bank    VARCHAR(10) PRIMARY KEY,
    Nama_Bank  VARCHAR(50) NOT NULL,
    Swift_Code VARCHAR(11) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_letter_of_credit (
    ID_LC                   VARCHAR(20) PRIMARY KEY,
    ID_Importir             VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat),
    ID_Eksportir            VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat),
    ID_Bank                 VARCHAR(10) NOT NULL REFERENCES tb_bank(ID_Bank),
    Mata_Uang               VARCHAR(3)     NOT NULL,
    Nilai_LC                DECIMAL(15,2) NOT NULL CHECK (Nilai_LC > 0),
    Tgl_Pengiriman          DATE        NOT NULL,
    Tgl_Jatuh_Tempo         DATE        NOT NULL,
    Incoterms               VARCHAR(3)  NOT NULL,
    Status_LC               VARCHAR(10) NOT NULL DEFAULT 'Draft'
                                CHECK (Status_LC IN ('Draft','Proses','Settled','Ditolak','Gagal')),
    No_Referensi_Settlement VARCHAR(20) UNIQUE,
    Waktu_Settlement        TIMESTAMP,
    CONSTRAINT chk_jatuh_tempo
        CHECK (Tgl_Jatuh_Tempo >= Tgl_Pengiriman + INTERVAL '15 days')
);

CREATE TABLE IF NOT EXISTS tb_invoice (
    ID_Invoice      VARCHAR(20) PRIMARY KEY,
    ID_Eksportir    VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat),
    Nama_Buyer      VARCHAR(100) NOT NULL,
    Nilai_Tagihan   DECIMAL(15,2) NOT NULL CHECK (Nilai_Tagihan > 0),
    Tgl_Jatuh_Tempo DATE NOT NULL,
    Status_Lelang   VARCHAR(10) NOT NULL DEFAULT 'Draft'
                        CHECK (Status_Lelang IN ('Draft','Active','Sold','Overdue')),
    Dokumen_URL     VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS tb_bidding_factoring (
    ID_Bidding   VARCHAR(20) PRIMARY KEY,
    ID_Invoice   VARCHAR(20) NOT NULL REFERENCES tb_invoice(ID_Invoice),
    ID_Bank      VARCHAR(10) NOT NULL REFERENCES tb_bank(ID_Bank),
    Yield_Persen DECIMAL(5,2) NOT NULL CHECK (Yield_Persen BETWEEN 0.01 AND 99.99),
    Waktu_Bid    TIMESTAMP NOT NULL,
    Status_Bid   VARCHAR(10) NOT NULL DEFAULT 'Pending'
                     CHECK (Status_Bid IN ('Pending','Won','Lost'))
);

CREATE TABLE IF NOT EXISTS tb_pencairan_dana (
    No_Referensi    VARCHAR(20) PRIMARY KEY,
    ID_Bidding      VARCHAR(20) NOT NULL REFERENCES tb_bidding_factoring(ID_Bidding),
    Nilai_Cair      DECIMAL(15,2) NOT NULL,
    Waktu_Pencairan TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_klaim_asuransi (
    ID_Klaim     VARCHAR(20) PRIMARY KEY,
    ID_Invoice   VARCHAR(20) NOT NULL REFERENCES tb_invoice(ID_Invoice),
    Alasan_Klaim VARCHAR(100) NOT NULL,
    Kronologi    TEXT NOT NULL,
    Bukti_URL    VARCHAR(255),
    Status_Klaim VARCHAR(10) NOT NULL DEFAULT 'Review'
                     CHECK (Status_Klaim IN ('Review','Pending','Approved','Rejected'))
);