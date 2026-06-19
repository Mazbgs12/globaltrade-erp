# Modul 3: Arsitektur Software

## A. Konteks Bisnis

- **Target pengguna**: Bank/Institusi Finansial, Korporat (Eksportir/Importir), ECA & Bank Pembangunan, Perusahaan Asuransi Perdagangan
- **Tujuan bisnis**: percepat siklus LC/settlement, likuiditas lebih cepat via SCF Marketplace, kurangi risiko gagal bayar lintas negara, beri wawasan analitik modal kerja
- **Batasan**: kepatuhan KYC/AML/regulasi perbankan internasional, integrasi dengan sistem legacy/core banking, keamanan data finansial tingkat tinggi

## B. Pilihan Arsitektur: Microservices

1. Kemudahan pengembangan — tiap modul finansial terisolasi sebagai service mandiri
2. Optimasi performa — service Working Capital Optimization bisa di-scale terpisah dari Marketplace
3. Keamanan terstruktur — autentikasi & database terpisah per service, enkripsi end-to-end
4. Integrasi pihak ketiga kompleks — gateway khusus per pihak eksternal (Bank, SWIFT, Asuransi)

## C. Teknologi

| Layer                 | Pilihan                                                    |
| --------------------- | ---------------------------------------------------------- |
| Frontend              | React.js (Next.js) / TypeScript, Tailwind CSS, Material-UI |
| Backend transaksional | Java (Spring Boot)                                         |
| Backend algoritma     | Python (FastAPI)                                           |
| Database relasional   | PostgreSQL (transaksi, ledger, status LC, user)            |
| Database dokumen      | MongoDB (B/L, kontrak elektronik, invoice)                 |
| Cache                 | Redis (kurs mata uang, sesi login)                         |
| API Gateway           | Kong / Apigee                                              |
| Keamanan              | OAuth 2.0, JWT, mTLS (B2B), AES-256 (data at rest)         |
| Message Broker        | Apache Kafka (event-driven, mis. notifikasi LC real-time)  |
| Hosting               | AWS / Private Cloud                                        |
| Container             | Docker & Kubernetes                                        |
| CI/CD                 | GitLab CI / Jenkins                                        |

## D. Komponen Utama

- **Presentation**: Corporate Web Dashboard, Financial Institution Portal
- **Business Logic (microservices)**: User & KYC Mgmt, LC & Collection, SCF Marketplace, ECA & Agency Link, Insurance Integration, Working Capital Optimization
- **Data Layer**: PostgreSQL, MongoDB, Redis

## E. Diagram Blok

```mermaid
graph TD
    FE1[Frontend Corporate Dashboard] --> GW[API Gateway / mTLS / JWT]
    FE2[Frontend Financial Institutions] --> GW
    GW --> S1[LC & Collection Automation]
    GW --> S2[SCF Marketplace Service]
    GW --> S3[ECA & Bank Link Service]
    GW --> S4[Insurance Integration Service]
    GW --> S5[Working Capital Optimization]
    S1 --> KAFKA[Apache Kafka]
    S2 --> KAFKA
    S3 --> KAFKA
    S4 --> KAFKA
    S5 --> KAFKA
    KAFKA --> PG[(PostgreSQL: Transaksi)]
    KAFKA --> MONGO[(MongoDB: Dokumen/Kontrak)]
    KAFKA --> REDIS[(Redis: Kurs & Cache)]
```

## F. Definisi Antarmuka

- Frontend → Backend: REST API & WebSocket, HTTPS (TLS 1.3)
  - `POST /api/v1/lc/application`
  - `GET /api/v1/scf/marketplace/bids`
- Antar Microservices: gRPC (low latency) + Event-driven via Kafka
- Eksternal: Open Banking/API standar ISO 20022; ECA & Asuransi via VPN/mTLS, format XML/JSON

## G. Urutan Konstruksi

1. Infrastruktur, keamanan, core DB (PostgreSQL) + User Mgmt/KYC — **Prioritas Sangat Tinggi**
2. Modul LC (dokumen, verifikasi, otorisasi) — **Tinggi**
3. SCF Marketplace (bidding engine, onboarding bank) — **Sedang-Tinggi**
4. Integrasi ECA & Asuransi (konektor API, otomasi underwriting) — **Sedang**
5. AI/Optimization Engine (Working Capital) — **Menengah-Lanjut**
6. UI Dashboard, Testing, Compliance Audit — **Tinggi**
