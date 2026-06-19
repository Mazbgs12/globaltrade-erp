# Modul 1: Analisis Kebutuhan

## A. Deskripsi Sistem

GlobalTrade ERP - Trade Finance & Supply Chain Finance Hub adalah platform yang
mengotomatisasi Letter of Credit (LC) dari aplikasi hingga settlement, menyediakan
marketplace Supply Chain Finance (factoring/forfaiting), integrasi asuransi kredit
perdagangan, dan koneksi ke Export Credit Agencies (ECA).

## B. Hasil Wawancara per Stakeholder

- **Trade Finance Manager**: Pengurusan LC manual & dokumen fisik, settlement bisa
  berminggu-minggu; modal kerja sulit diprediksi karena siklus pembayaran tidak menentu.
- **Staf Ekspor-Impor**: Input data berulang di banyak portal (bank/asuransi/bea cukai)
  meningkatkan human error; proses klaim asuransi lambat karena verifikasi dokumen terpisah.
- **Mitra Bank**: Core banking belum terhubung real-time ke ERP korporat untuk
  factoring/forfaiting; perlu akses data rantai pasok yang valid.
- **Trade Compliance Director**: Sulit melacak kepatuhan sanksi/regulasi ECA secara real-time.
- **Perusahaan Asuransi Kredit**: Underwriting & klaim terhambat lambatnya bukti
  pengiriman dan dokumen perdagangan dari klien.

## C. Keandalan Sistem Lama (Observasi)

| Tanggal/Jam                         | Tanpa Kesalahan | Terjadi Kesalahan | Total   | % Kesalahan |
| ----------------------------------- | --------------- | ----------------- | ------- | ----------- |
| 16 Mar 08:00 (Pengajuan LC)         | 22              | 5                 | 27      | 18.51%      |
| 16 Mar 10:00 (Pencairan Pembiayaan) | 28              | 3                 | 31      | 9.67%       |
| 17 Mar 09:00 (Pengajuan Asuransi)   | 25              | 6                 | 31      | 19.35%      |
| 17 Mar 11:00 (Dashboard Likuiditas) | 31              | 2                 | 33      | 6.06%       |
| **TOTAL**                           | **106**         | **16**            | **122** | **13.11%**  |

> Angka **18.51%** ini jadi acuan target perbaikan error rate di seluruh modul desain berikutnya.

## D. Identifikasi Masalah

1. Inefisiensi proses LC (semi-manual, error rate tinggi)
2. Belum ada marketplace terpusat untuk factoring/forfaiting
3. Integrasi asuransi kredit lambat (dokumen fisik, tanpa API)
4. Visibilitas modal kerja tidak real-time (data tersebar di silo)
5. Tidak ada koneksi digital ke ECA / bank pembangunan multilateral

## E. Solusi yang Diusulkan

- Otomatisasi LC end-to-end (generate aplikasi otomatis dari kontrak/PO, approval & settlement real-time via API/Blockchain)
- Supply Chain Finance Marketplace (lelang invoice dalam satu tampilan)
- Integrasi langsung ke Asuransi Kredit & ECA (underwriting otomatis setelah B/L terbit)
- Algoritma optimasi Working Capital (rekomendasi percepatan/penundaan pembayaran berbasis proyeksi kas)
