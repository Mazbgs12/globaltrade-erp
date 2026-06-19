# Modul 11: Spesifikasi UI/UX

## A. Design System

- **Layout**: 12-column grid, margin 24px, gutter 16px; sidebar statis 260px; breakpoint 1440px/768px/360px
- **Warna**: Primary #0F172A & #2563EB, Success #16A34A, Warning #EA580C, Danger #DC2626
- **Tipografi**: Inter/Roboto — H1 Bold 24px, H2 Semi-Bold 18px, Body 14px, Caption 12px

## Menu 1: Manajemen LC

- 1.1 Pengajuan: Stepper 3 langkah, Searchable Combo Box (mata uang ISO), Date Picker, validasi inline
- 1.2/1.3 Verifikasi & Settlement: Zebra-striping table, status warna, tombol "Unduh PDF" + QR Code

## Menu 2: SCF Marketplace

- 2.1 Upload Invoice & OCR: Split screen (Dropzone kiri, auto-fill kanan), checkbox legalitas wajib
- 2.2 Katalog Lelang: Grid/Card, ID Invoice/Buyer/Sisa Hari/Nilai/Yield (bold)

## Menu 3: Manajemen Asuransi Kredit

- 3.1 Form Klaim: Accordion + Async Search Bar
- 3.2 Sinkronisasi Underwriting: Vertical Stepper non-interaktif (Submitted → Dikirim ke Asuransi → Ditinjau → Keputusan), Status Badge warna, Toaster otomatis, form read-only saat menunggu, auto-retry saat polling gagal
- 3.3 Hasil Keputusan Klaim: List/Card notification feed, filter status, dot indicator belum dibaca, empty state ilustrasi

## Menu 4: Optimasi Modal Kerja

- 4.2/4.3 Dashboard: Range Slider (CCC, yield), Bar Chart (tren CCC), Donut Chart (distribusi modal)

## B. UX Control

- **Cross-field validation**: blokir "Selanjutnya" jika Tgl_Jatuh_Tempo < Tgl_Pengiriman + 15 hari
- **Loading state**: Skeleton Screen saat OCR/AI memproses
- **Notifikasi**: Toaster pop-up kanan atas (centang hijau sukses, silang merah kritis)
