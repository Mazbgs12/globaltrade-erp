# Modul 6: Data Flow Diagram (DFD)

## A. Entitas Eksternal

- **Importir (Applicant)**: ajukan LC, terima notifikasi tagihan/settlement
- **Eksportir (Beneficiary)**: upload invoice, terima dana factoring, ajukan klaim
- **Bank Mitra**: approve LC, bidding factoring
- **Perusahaan Asuransi / ECA**: terima pengajuan klaim, kirim status underwriting

> **Catatan Penggabungan ECA**: ECA digabung fungsional ke entitas "Perusahaan
> Asuransi/ECA" karena keduanya berperan setara dalam underwriting risiko via
> jalur integrasi API yang sama. Perbedaan teknis (skema premi vs subsidi
> pemerintah) didelegasikan sebagai parameter konfigurasi API, bukan proses bisnis terpisah.

## B. Data Store

| Kode | Nama                       | Isi                                            |
| ---- | -------------------------- | ---------------------------------------------- |
| D1   | Data Pengguna & KYC        | Profil korporat, kredensial, dokumen legalitas |
| D2   | Data Transaksi LC          | Detail aplikasi LC, status, riwayat revisi     |
| D3   | Data Invoice & Marketplace | Invoice, nilai tagihan, riwayat bid            |
| D4   | Data Asuransi & Klaim      | Polis, bukti gagal bayar, status klaim         |

## C. Diagram Konteks (DFD Level 0)

```mermaid
graph TD
    Importir -->|Form Aplikasi LC, Dokumen Syarat| Sistem[0. Sistem Trade Finance and SCF Hub]
    Sistem -->|Status LC, Tagihan Settlement| Importir
    Eksportir[Eksportir Beneficiary] -->|Upload Invoice, Aplikasi Klaim| Sistem
    Sistem -->|Status Factoring, Dana Cair| Eksportir
    BankMitra[Bank Mitra] -->|Penawaran Bid, Persetujuan LC| Sistem
    Sistem -->|Request Persetujuan LC, Profil KYC| BankMitra
    Asuransi[Perusahaan Asuransi/ECA] -->|Keputusan Klaim, Persetujuan| Sistem
    Sistem -->|Request Underwriting, Dokumen Klaim| Asuransi
```

## D. Tabel Proses (DFD Level 1)

| Proses                        | Deskripsi                                                        | Input                          | Output                          |
| ----------------------------- | ---------------------------------------------------------------- | ------------------------------ | ------------------------------- |
| 1.0 Manajemen LC              | Validasi, teruskan ke Bank, kelola status (Draft→Proses→Settled) | Data pemohon, nominal, dokumen | Status LC, update D2            |
| 2.0 SCF Marketplace           | OCR ekstraksi, lelang invoice, cocokkan bid terbaik              | Invoice, bid bank              | Konfirmasi factoring, update D3 |
| 3.0 Manajemen Asuransi Kredit | Cek overdue, request underwriting via API                        | Form klaim, B/L                | Status klaim, update D4         |
| 4.0 Optimasi Modal Kerja      | Analisis CCC, rekomendasi factoring/tunda                        | Data LC & invoice aktif        | Dashboard rekomendasi           |
