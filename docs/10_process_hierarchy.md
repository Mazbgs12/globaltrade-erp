# Modul 10: Hierarki Proses (HIPO)

## Dekomposisi Proses

1. **Manajemen Letter of Credit (LC)**
   - 1.1 Pengajuan Aplikasi LC
   - 1.2 Verifikasi Bank
   - 1.3 Dokumen Settlement
2. **SCF Marketplace**
   - 2.1 Upload Invoice & OCR
   - 2.2 Katalog Lelang Bidding
   - 2.3 Riwayat Pencairan Dana
3. **Manajemen Asuransi Kredit**
   - 3.1 Form Klaim Gagal Bayar
   - 3.2 Sinkronisasi Underwriting
   - 3.3 Status & Notifikasi Klaim
4. **Optimasi Modal Kerja**
   - 4.1 Konfigurasi Parameter
   - 4.2 Dashboard Analitik
   - 4.3 Laporan Rekomendasi Kas

## Diagram Hierarki

```mermaid
graph TD
    A[GlobalTrade ERP - Trade Finance and SCF Hub] --> B[1. Manajemen LC]
    A --> C[2. SCF Marketplace]
    A --> D[3. Asuransi Kredit]
    A --> E[4. Optimasi Modal Kerja]
    B --> B1[1.1 Pengajuan Aplikasi LC]
    B --> B2[1.2 Verifikasi Bank]
    B --> B3[1.3 Dokumen Settlement]
    C --> C1[2.1 Upload Invoice and OCR]
    C --> C2[2.2 Katalog Lelang Bidding]
    C --> C3[2.3 Riwayat Pencairan Dana]
    D --> D1[3.1 Form Klaim Gagal Bayar]
    D --> D2[3.2 Sinkronisasi Underwriting]
    D --> D3[3.3 Status and Notifikasi Klaim]
    E --> E1[4.1 Konfigurasi Parameter]
    E --> E2[4.2 Dashboard Analitik]
    E --> E3[4.3 Laporan Rekomendasi Kas]
```

> Struktur ini langsung memetakan ke Sidebar Navigation di Modul 11 (UI/UX).
