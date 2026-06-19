# Modul 12: Konstruksi — Class Diagram, Pseudocode, SQL

## A. Class Diagram (ringkasan)

```
class Korporat { idKorporat, namaPerusahaan, tipeKorporat, +getDetailKorporat() }

class LetterOfCredit {
  idLC, idImportir, idEksportir, idBank, mataUang, nilaiLC,
  tglPengiriman, tglJatuhTempo, incoterms, statusLC,
  noReferensiSettlement, waktuSettlement
  +setDraft() +setProses() +setSettled()
}

class Invoice { idInvoice, idEksportir, namaBuyer, nilaiTagihan, tglJatuhTempo, statusLelang, dokumenUrl, +updateStatus() }

class LCService {
  +ajukanLC(LetterOfCredit dataLC)
  +verifikasiDokumen(idLC, idBank)
  +generateDokumenSettlement(idLC)
}

class FactoringService {
  +ekstrakDataOCR(File dokumenInvoice)
  +postingMarketplace(Invoice dataInvoice)
  +pilihBiddingOtomatis(idInvoice)
}
```

## B. Pseudocode

### LCService.ajukanLC()

```
METHOD ajukanLC(dataLC)
  IF dataLC.nilaiLC <= 0 THEN
    RETURN Response.error("Nilai LC tidak valid. Harus lebih dari 0.")
  END IF

  IF dataLC.tglJatuhTempo < (dataLC.tglPengiriman + 15) THEN
    RETURN Response.error("Tanggal jatuh tempo harus minimal 15 hari setelah tanggal pengiriman.")
  END IF

  dataLC.statusLC = "Proses"
  TRY
    Database.execute("INSERT INTO tb_letter_of_credit (...) VALUES (...)")
    EventBroker.publish("LC_CREATED_TOPIC", dataLC.idLC)
    RETURN Response.success("Aplikasi LC berhasil diajukan.")
  CATCH DBException as e
    RETURN Response.error("Terjadi kegagalan server. " + e.message)
  END TRY
END METHOD
```

### LCService.generateDokumenSettlement()

```
METHOD generateDokumenSettlement(idLC)
  dataLC = Database.query("SELECT * FROM tb_letter_of_credit WHERE ID_LC = ?", idLC)

  IF dataLC.statusLC != "Proses" THEN
    RETURN Response.error("LC belum dalam status siap settlement.")
  END IF

  noReferensi = "STL-LC-" + GenerateUniqueCode()
  waktuSettlement = System.currentTimestamp()

  TRY
    Database.execute(
      "UPDATE tb_letter_of_credit SET Status_LC = 'Settled', No_Referensi_Settlement = ?, Waktu_Settlement = ? WHERE ID_LC = ?",
      noReferensi, waktuSettlement, idLC
    )
    EventBroker.publish("LC_SETTLED_TOPIC", idLC)
    RETURN Response.success("LC berhasil diselesaikan. No. Referensi: " + noReferensi)
  CATCH DBException as e
    RETURN Response.error("Gagal generate dokumen settlement. " + e.message)
  END TRY
END METHOD
```

### FactoringService.pilihBiddingOtomatis()

```
METHOD pilihBiddingOtomatis(idInvoice)
  bids = Database.query("SELECT * FROM tb_bidding_factoring WHERE ID_Invoice = ?", idInvoice)

  IF bids.isEmpty() THEN
    Database.execute("UPDATE tb_invoice SET Status_Lelang = 'Draft' WHERE ID_Invoice = ?", idInvoice)
    RETURN "Lelang Selesai: Tidak ada penawaran."
  END IF

  bestBid = bids[0]
  FOR EACH bid IN bids:
    IF bid.yieldPersen < bestBid.yieldPersen THEN
      bestBid = bid
    END IF
  END FOR

  Database.beginTransaction()
  TRY
    Database.execute("UPDATE tb_bidding_factoring SET Status_Bid = 'Won' WHERE ID_Bidding = ?", bestBid.id)
    Database.execute("UPDATE tb_invoice SET Status_Lelang = 'Sold' WHERE ID_Invoice = ?", idInvoice)
    nilaiCair = invoice.nilaiTagihan - (invoice.nilaiTagihan * bestBid.yieldPersen / 100)
    Database.execute("INSERT INTO tb_pencairan_dana (...) VALUES (?, ?, ...)", bestBid.id, nilaiCair)
    Database.commitTransaction()
    RETURN "Pemenang Bid Ditentukan. Dana Segera Cair."
  CATCH Exception as e
    Database.rollbackTransaction()
    RETURN "Gagal memproses pemenang bid."
  END TRY
END METHOD
```

## C. SQL Queries

### 1. Dashboard Status LC

```sql
SELECT
    lc.ID_LC,
    k.Nama_Perusahaan AS Applicant,
    eks.Nama_Perusahaan AS Beneficiary,
    b.Nama_Bank AS Issuing_Bank,
    lc.Nilai_LC,
    lc.Status_LC
FROM tb_letter_of_credit lc
JOIN tb_korporat k ON lc.ID_Importir = k.ID_Korporat
JOIN tb_korporat eks ON lc.ID_Eksportir = eks.ID_Korporat
JOIN tb_bank b ON lc.ID_Bank = b.ID_Bank
WHERE lc.ID_Importir = 'IMP-2026-0001'
ORDER BY lc.Tgl_Jatuh_Tempo ASC;
```

### 2. Katalog Penawaran Factoring

```sql
SELECT
    inv.ID_Invoice, inv.Nama_Buyer, inv.Nilai_Tagihan,
    DATEDIFF(inv.Tgl_Jatuh_Tempo, CURDATE()) AS Sisa_Hari_Jatuh_Tempo
FROM tb_invoice inv
WHERE inv.Status_Lelang = 'Active' AND inv.Tgl_Jatuh_Tempo > CURDATE()
ORDER BY inv.Nilai_Tagihan DESC;
```

### 3. Dokumen Cetak Settlement LC

```sql
SELECT
    lc.ID_LC, lc.No_Referensi_Settlement,
    k.Nama_Perusahaan AS Applicant,
    eks.Nama_Perusahaan AS Beneficiary,
    b.Nama_Bank AS Issuing_Bank,
    lc.Nilai_LC, lc.Mata_Uang, lc.Tgl_Jatuh_Tempo,
    lc.Waktu_Settlement, lc.Status_LC
FROM tb_letter_of_credit lc
JOIN tb_korporat k ON lc.ID_Importir = k.ID_Korporat
JOIN tb_korporat eks ON lc.ID_Eksportir = eks.ID_Korporat
JOIN tb_bank b ON lc.ID_Bank = b.ID_Bank
WHERE lc.No_Referensi_Settlement = 'STL-LC-889021';
```

### 4. Dokumen Cetak Pencairan Factoring

```sql
SELECT
    pd.No_Referensi, inv.ID_Invoice,
    k.Nama_Perusahaan AS Eksportir, bk.Nama_Bank AS Bank_Pendana,
    inv.Nilai_Tagihan AS Nilai_Awal, bf.Yield_Persen AS Potongan_Persen,
    pd.Nilai_Cair AS Dana_Diterima, pd.Waktu_Pencairan
FROM tb_pencairan_dana pd
JOIN tb_bidding_factoring bf ON pd.ID_Bidding = bf.ID_Bidding
JOIN tb_invoice inv ON bf.ID_Invoice = inv.ID_Invoice
JOIN tb_korporat k ON inv.ID_Eksportir = k.ID_Korporat
JOIN tb_bank bk ON bf.ID_Bank = bk.ID_Bank
WHERE pd.No_Referensi = 'STL-20261112-9021';
```

### 5. Tren Cash Conversion Cycle (CCC) per Kuartal

```sql
SELECT
    QUARTER(pd.Waktu_Pencairan) AS Kuartal,
    AVG(DATEDIFF(pd.Waktu_Pencairan, inv.Tgl_Jatuh_Tempo)) AS Rata_rata_DSO_Hari,
    SUM(inv.Nilai_Tagihan) AS Total_Nilai_Invoice
FROM tb_invoice inv
JOIN tb_bidding_factoring bf ON inv.ID_Invoice = bf.ID_Invoice
JOIN tb_pencairan_dana pd ON bf.ID_Bidding = pd.ID_Bidding
WHERE inv.Status_Lelang = 'Sold'
GROUP BY QUARTER(pd.Waktu_Pencairan)
ORDER BY Kuartal ASC;
```

### 6. Distribusi Modal Rantai Pasok

```sql
WITH ModalKerja AS (
    SELECT 'Piutang' AS Komponen, SUM(Nilai_Tagihan) AS Nilai
    FROM tb_invoice WHERE Status_Lelang = 'Active'
    UNION ALL
    SELECT 'Kas' AS Komponen, SUM(Nilai_Cair) AS Nilai
    FROM tb_pencairan_dana
    WHERE MONTH(Waktu_Pencairan) = MONTH(CURDATE()) AND YEAR(Waktu_Pencairan) = YEAR(CURDATE())
)
SELECT Komponen, Nilai, ROUND((Nilai / SUM(Nilai) OVER()) * 100, 2) AS Persentase
FROM ModalKerja;
```
