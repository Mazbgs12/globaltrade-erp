# GlobalTrade ERP - AI Agent Rules

## Single Source of Truth

Jika terjadi konflik:

Priority 1:
09_erd_schema.md

Priority 2:
08_data_dictionary.md

Priority 3:
06_dfd.md

Priority 4:
07_bpmn.md

Priority 5:
12_construction.md

Priority 6:
source code existing

Agent tidak boleh membuat asumsi jika informasi tidak ada.

Jika informasi tidak ditemukan:

Tulis:

NEEDS_HUMAN_DECISION

dan berhenti.

---

## Coding Rules

- Jangan membuat field database baru.
- Jangan mengubah nama tabel.
- Jangan mengubah nama kolom.
- Jangan membuat endpoint di luar spesifikasi.
- Jangan membuat business flow baru.
- Jangan membuat enum baru.
- Jangan membuat dependency baru tanpa izin.

---

## Architecture Rules

Frontend:
Next.js 14
TypeScript

Backend:
Spring Boot 3
Java 21

Optimization:
FastAPI Python

Database:
PostgreSQL

Document Storage:
MongoDB

Cache:
Redis

Message Broker:
Kafka

---

## Output Rules

Setelah selesai setiap task:

Agent WAJIB membuat:

PROGRESS.md

berisi:

- task selesai
- file dibuat
- file diubah
- pending issue
- next task

Jangan lanjut ke task berikutnya sebelum user approve.
