# Modul 2: Software Requirements

## A. Daftar Kebutuhan

| ID   | Deskripsi                          | Tipe                        | Kategori |
| ---- | ---------------------------------- | --------------------------- | -------- |
| K-01 | Otomatisasi LC end-to-end          | Fungsional                  | Produk   |
| K-02 | Supply Chain Finance Marketplace   | Fungsional                  | Produk   |
| K-03 | Integrasi API dengan ECA           | Fungsional                  | Produk   |
| K-04 | Integrasi otomatis Asuransi Kredit | Fungsional                  | Produk   |
| K-05 | Algoritma optimasi modal kerja     | Fungsional                  | Produk   |
| K-06 | Keamanan data transaksi & dokumen  | Non-Fungsional (Security)   | Produk   |
| K-07 | Dashboard analitik likuiditas      | Non-Fungsional (Usability)  | Produk   |
| K-08 | Tenggat waktu pengembangan 6 bulan | Non-Fungsional (Constraint) | Proyek   |
| K-09 | Dokumentasi API & buku panduan     | Non-Fungsional (Support)    | Proyek   |

## B. Prioritas & Ketergantungan

| ID   | Prioritas | Ketergantungan                                 |
| ---- | --------- | ---------------------------------------------- |
| K-01 | Tinggi    | Dasar sistem; mendukung K-04 & K-05            |
| K-02 | Tinggi    | Mendukung optimalisasi K-05                    |
| K-06 | Tinggi    | Syarat wajib semua modul (K-01 s/d K-05)       |
| K-04 | Tinggi    | Tergantung K-01 (dokumen ekspor/impor terbit)  |
| K-05 | Tinggi    | Tergantung data transaksi dari K-01 & K-02     |
| K-07 | Sedang    | Tergantung kalkulasi algoritma K-05            |
| K-03 | Sedang    | Tergantung API gateway & standar keamanan K-06 |
| K-08 | Sedang    | Batasan eksekusi K-01 s/d K-07                 |
| K-09 | Rendah    | Paralel, mendukung adopsi sistem               |

> **Catatan implementasi (lihat 06_dfd.md):** K-03 (integrasi ECA) digabung secara
> fungsional ke proses 3.0 Manajemen Asuransi Kredit pada level desain teknis —
> ECA & Perusahaan Asuransi diperlakukan sebagai satu entitas eksternal yang sama.
