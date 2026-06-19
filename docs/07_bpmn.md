# Modul 7: BPMN — Pemodelan Proses Bisnis

## Proses 1.0: Penerbitan Letter of Credit (LC)

**Lane**: Importir, Bank Penerbit (Issuing Bank)

1. Start: kebutuhan penerbitan LC (Importir)
2. Task: Importir isi form & upload dokumen
3. Task (System): validasi awal (limit kredit, format)
4. Gateway "Valid?" → No: notifikasi error → End (Gagal) | Yes: lanjut ke Bank
5. Task: Staf Bank review aplikasi & legalitas
6. Gateway "Disetujui Bank?" → No: surat penolakan → End (Ditolak) | Yes: Terbitkan LC
7. Task (System): update D2, kirim salinan LC
8. End: LC Aktif

## Proses 2.0: Lelang Factoring di SCF Marketplace

**Pool**: Eksportir, Platform GlobalTrade SCF Hub, Bank Mitra

1. Start: Eksportir upload invoice
2. Task (OCR): ekstraksi data otomatis
3. Task: pengecekan risiko otomatis (D3 + proses 4.0)
4. Gateway "Layak Dilelang?" → No: End (Gagal) | Yes: posting ke marketplace + timer 2 jam
5. Timer: 2 jam berlalu
6. Task: pilih bid yield terendah
7. End: Invoice Terjual & Notifikasi Pencairan

## Proses 3.0: Manajemen Asuransi Kredit

**Lane**: Eksportir, GlobalTrade ERP System, Perusahaan Asuransi/ECA

1. Start: invoice melewati jatuh tempo, importir gagal bayar
2. Task: Eksportir isi form klaim + upload B/L
3. Task (System): validasi kelengkapan dokumen
4. Gateway "Dokumen Lengkap?" → No: End (Pending) | Yes: lanjut
5. Task (System): cek status overdue invoice di D3
6. Gateway "Sudah Overdue?" → No: End (Ditolak - Prematur) | Yes: lanjut
7. Task (System): request underwriting via API ke Asuransi
8. Task (Asuransi): review & putuskan klaim
9. Gateway "Klaim Disetujui?" → No: End (Ditolak Asuransi) | Yes: proses pencairan
10. Task (System): update D4, kirim notifikasi pencairan
11. End: Klaim Disetujui & Dana Cair

## Analisis

- Setiap data flow di DFD punya padanan Task/Sequence Flow di BPMN; Data Store D2-D4 direpresentasikan sebagai Service Task baca/tulis database.
- Exclusive Gateway berjenjang (kelengkapan dokumen → status overdue) mengurangi beban verifikasi manual sebelum masuk underwriting.
- Message Flow antar Pool menjembatani komunikasi API ERP ↔ Bank ↔ Asuransi/ECA.
