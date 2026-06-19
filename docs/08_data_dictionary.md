# Modul 8: Kamus Data

## Arus Data: Form_Aplikasi_LC

Sumber: Importir → Tujuan: Proses 1.0 Manajemen LC

| Field           | Tipe    | Panjang | Format         | Constraint                                                        | Pesan Error                                                        |
| --------------- | ------- | ------- | -------------- | ----------------------------------------------------------------- | ------------------------------------------------------------------ |
| ID_Pemohon      | Varchar | 15      | IMP-YYYY-XXXXX | FK, NOT NULL                                                      | "ID Importir tidak ditemukan"                                      |
| Mata_Uang       | Char    | 3       | ISO 4217       | NOT NULL, 3 huruf kapital                                         | "Format mata uang tidak valid"                                     |
| Nilai_LC        | Decimal | 15,2    | -              | NOT NULL, CHECK (> 0)                                             | "Nilai LC tidak boleh kosong/minus"                                |
| Tgl_Pengiriman  | Date    | 10      | YYYY-MM-DD     | NOT NULL, CHECK (> CURDATE())                                     | "Tanggal pengiriman tidak valid"                                   |
| Tgl_Jatuh_Tempo | Date    | 10      | YYYY-MM-DD     | **NOT NULL, CHECK (Tgl_Jatuh_Tempo >= Tgl_Pengiriman + 15 hari)** | "**Jatuh tempo harus minimal 15 hari setelah tanggal pengiriman**" |
| Incoterms       | Varchar | 3       | Huruf Kapital  | NOT NULL, standar ICC                                             | "Incoterms tidak dikenal"                                          |

## File: D3_Data_Invoice

Sumber: Proses 2.0 → Akses: Proses 2.0, Proses 4.0

| Field           | Tipe    | Panjang | Format                    | Constraint            | Pesan Error                      |
| --------------- | ------- | ------- | ------------------------- | --------------------- | -------------------------------- |
| ID_Invoice      | Varchar | 20      | INV-YYYY-XXXXXXXX         | PK, Unique            | "Nomor Invoice sudah terdaftar"  |
| ID_Eksportir    | Varchar | 15      | EXP-YYYY-XXXXX            | FK, NOT NULL          | "Eksportir tidak valid"          |
| Nama_Buyer      | Varchar | 100     | Teks Bebas                | NOT NULL              | "Nama Buyer wajib diisi"         |
| Nilai_Tagihan   | Decimal | 15,2    | -                         | NOT NULL, CHECK (> 0) | "Nilai tagihan tidak valid"      |
| Tgl_Jatuh_Tempo | Date    | 10      | YYYY-MM-DD                | NOT NULL              | -                                |
| Status_Lelang   | Enum    | -       | Draft/Active/Sold/Overdue | NOT NULL              | "Status tidak sesuai sistem"     |
| Dokumen_URL     | Varchar | 255     | URL                       | Valid URL             | "Path dokumen rusak/tidak valid" |

## Output: Notifikasi_Pencairan_Dana

Sumber: Proses 2.0 → Tujuan: Eksportir

| Field           | Tipe     | Panjang | Format              | Constraint                                           | Validasi               |
| --------------- | -------- | ------- | ------------------- | ---------------------------------------------------- | ---------------------- |
| No_Referensi    | Varchar  | 20      | STL-YYYYMMDD-XXXX   | PK, System Generated                                 | Otomatis               |
| Nama_Bank       | Varchar  | 50      | Teks Bebas          | NOT NULL, Derived                                    | Dari profil Bank Mitra |
| Nilai_Cair      | Decimal  | 15,2    | Rp/$/€              | = Nilai_Tagihan − (Nilai_Tagihan × Yield_Persen/100) | -                      |
| Yield_Persen    | Decimal  | 5,2     | 99.99               | CHECK (0.01 ≤ nilai ≤ 99.99)                         | -                      |
| Waktu_Pencairan | DateTime | -       | YYYY-MM-DD HH:MM:SS | NOT NULL, System Timestamp                           | Sinkron UTC/WIB        |
