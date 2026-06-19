# Modul 5: Desain Input

## Input 1: Form Aplikasi Letter of Credit (LC)

- **Pengguna**: Applicant (Importir)
- **Tata Letak**: Wizard/Stepper 3 langkah (Detail Pihak → Transaksi → Dokumen)
- **Elemen**: Text Box, Searchable Dropdown (Bank/Mata Uang ISO), Date Picker
- **Validasi**:
  - Nilai LC > 0
  - Tanggal Pengiriman > Hari Ini
  - **Tgl_Jatuh_Tempo ≥ Tgl_Pengiriman + 15 hari** (minimum lead time)
  - Field wajib tidak boleh kosong
  - Validasi inline (teks merah real-time di bawah kolom, bukan pop-up)

## Input 2: Form Pengajuan Factoring (Upload Invoice)

- **Pengguna**: Beneficiary (Eksportir)
- **Tata Letak**: Split screen — Drag & Drop Dropzone (kiri) + Auto-filled Text Box hasil OCR (kanan)
- **Validasi**: Maks file 5MB, format PDF/XML, checkbox persetujuan hukum wajib (cegah double financing)

## Input 3: Form Pengajuan Klaim Asuransi Kredit

- **Pengguna**: Korporat (pengaju klaim)
- **Tata Letak**: Search Bar asinkron → Accordion meluas saat invoice ditemukan
- **Validasi**: Status invoice harus 'Overdue' di database; dokumen bukti wajib dilampirkan sebelum submit aktif

## Input 4: Konfigurasi Parameter Optimasi Modal Kerja

- **Pengguna**: Manajer Keuangan / CFO
- **Tata Letak**: Executive Dashboard Card — panel kiri (slider), preview simulasi kanan
- **Elemen**: Range Slider, Toggle Switch (auto-accept)
- **Validasi**:
  - Yield_Persen: rentang **0.01–99.99%**
  - Target CCC: rentang **1–365 hari**
