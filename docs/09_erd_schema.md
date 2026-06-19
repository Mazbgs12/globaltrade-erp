# Modul 9: Skema Database (DDL Final)

```sql
CREATE TABLE tb_korporat (
    ID_Korporat     VARCHAR(15) PRIMARY KEY,
    Nama_Perusahaan VARCHAR(100) NOT NULL,
    Tipe_Korporat   ENUM('Eksportir','Importir') NOT NULL,
    Alamat          VARCHAR(255) NOT NULL
);

CREATE TABLE tb_bank (
    ID_Bank     VARCHAR(10) PRIMARY KEY,
    Nama_Bank   VARCHAR(50) NOT NULL,
    Swift_Code  VARCHAR(11) UNIQUE NOT NULL
);

CREATE TABLE tb_letter_of_credit (
    ID_LC                   VARCHAR(20) PRIMARY KEY,
    ID_Importir             VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat),
    ID_Eksportir            VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat), -- Beneficiary
    ID_Bank                 VARCHAR(10) NOT NULL REFERENCES tb_bank(ID_Bank), -- Issuing Bank
    Mata_Uang               CHAR(3) NOT NULL,
    Nilai_LC                DECIMAL(15,2) NOT NULL CHECK (Nilai_LC > 0),
    Tgl_Pengiriman          DATE NOT NULL,
    Tgl_Jatuh_Tempo         DATE NOT NULL CHECK (Tgl_Jatuh_Tempo >= Tgl_Pengiriman + INTERVAL '15 day'),
    Incoterms               VARCHAR(3) NOT NULL,
    Status_LC               ENUM('Draft','Proses','Settled','Ditolak','Gagal') NOT NULL DEFAULT 'Draft',
    No_Referensi_Settlement VARCHAR(20) UNIQUE,
    Waktu_Settlement        DATETIME
);

CREATE TABLE tb_invoice (
    ID_Invoice      VARCHAR(20) PRIMARY KEY,
    ID_Eksportir    VARCHAR(15) NOT NULL REFERENCES tb_korporat(ID_Korporat),
    Nama_Buyer      VARCHAR(100) NOT NULL,
    Nilai_Tagihan   DECIMAL(15,2) NOT NULL CHECK (Nilai_Tagihan > 0),
    Tgl_Jatuh_Tempo DATE NOT NULL,
    Status_Lelang   ENUM('Draft','Active','Sold','Overdue') NOT NULL DEFAULT 'Draft',
    Dokumen_URL     VARCHAR(255)
);

CREATE TABLE tb_bidding_factoring (
    ID_Bidding    VARCHAR(20) PRIMARY KEY,
    ID_Invoice    VARCHAR(20) NOT NULL REFERENCES tb_invoice(ID_Invoice),
    ID_Bank       VARCHAR(10) NOT NULL REFERENCES tb_bank(ID_Bank),
    Yield_Persen  DECIMAL(5,2) NOT NULL CHECK (Yield_Persen BETWEEN 0.01 AND 99.99),
    Waktu_Bid     DATETIME NOT NULL,
    Status_Bid    ENUM('Pending','Won','Lost') NOT NULL DEFAULT 'Pending'
);

CREATE TABLE tb_pencairan_dana (
    No_Referensi    VARCHAR(20) PRIMARY KEY,
    ID_Bidding      VARCHAR(20) NOT NULL REFERENCES tb_bidding_factoring(ID_Bidding),
    Nilai_Cair      DECIMAL(15,2) NOT NULL, -- = Nilai_Tagihan - (Nilai_Tagihan * Yield_Persen/100)
    Waktu_Pencairan DATETIME NOT NULL
);

CREATE TABLE tb_klaim_asuransi (
    ID_Klaim      VARCHAR(20) PRIMARY KEY,
    ID_Invoice    VARCHAR(20) NOT NULL REFERENCES tb_invoice(ID_Invoice),
    Alasan_Klaim  VARCHAR(100) NOT NULL, -- diperbesar dari 50 char agar muat teks dropdown panjang
    Kronologi     TEXT NOT NULL,
    Bukti_URL     VARCHAR(255),
    Status_Klaim  ENUM('Review','Pending','Approved','Rejected') NOT NULL DEFAULT 'Review'
);
```

## Relasi Antar Tabel

- `tb_korporat` 1:N `tb_letter_of_credit` (sebagai Importir, via ID_Importir)
- `tb_korporat` 1:N `tb_letter_of_credit` (sebagai Eksportir/Beneficiary, via ID_Eksportir)
- `tb_korporat` 1:N `tb_invoice` (sebagai Eksportir, via ID_Eksportir)
- `tb_bank` 1:N `tb_letter_of_credit`, `tb_bank` 1:N `tb_bidding_factoring`
- `tb_invoice` 1:N `tb_bidding_factoring`
- `tb_bidding_factoring` 1:1 `tb_pencairan_dana`
- `tb_invoice` 1:0..1 `tb_klaim_asuransi`
