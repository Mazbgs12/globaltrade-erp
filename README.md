# GlobalTrade ERP — Trade Finance & Supply Chain Finance Hub

<div align="center">

![CI](https://github.com/USERNAME/globaltrade-erp/actions/workflows/ci.yml/badge.svg)
![Repo Size](https://img.shields.io/github/repo-size/USERNAME/globaltrade-erp)
![Last Commit](https://img.shields.io/github/last-commit/USERNAME/globaltrade-erp)
![License](https://img.shields.io/badge/License-Academic%20Use%20Only-red)

</div>

<div align="center">

![Java](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.x-green?logo=springboot)
![Python](https://img.shields.io/badge/Python-3.11-blue?logo=python)
![FastAPI](https://img.shields.io/badge/FastAPI-0.111.0-teal?logo=fastapi)
![Next.js](https://img.shields.io/badge/Next.js-14-black?logo=next.js)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-blue?logo=typescript)

![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green?logo=mongodb)
![Redis](https://img.shields.io/badge/Redis-7.2-red?logo=redis)
![Apache Kafka](https://img.shields.io/badge/Kafka-7.6.0-black?logo=apachekafka)
![Docker](https://img.shields.io/badge/Docker-24.x-blue?logo=docker)

</div>

Platform otomasi perdagangan internasional yang mengintegrasikan **Letter of Credit (LC)**, **Supply Chain Finance Marketplace**, **Asuransi Kredit**, dan **Optimasi Modal Kerja** dalam satu sistem terintegrasi.

---

## 🚀 Fitur Utama

| Modul | Deskripsi |
| :--- | :--- |
| **Manajemen LC** | Otomatisasi aplikasi Letter of Credit hingga settlement, dengan validasi tanggal 15 hari dan status tracking. |
| **SCF Marketplace** | Platform lelang invoice untuk factoring, dengan OCR simulasi, bidding, dan pencairan dana otomatis. |
| **Manajemen Asuransi** | Pengajuan klaim gagal bayar, integrasi dengan ECA/Asuransi via webhook simulasi, dan notifikasi keputusan. |
| **Optimasi Modal Kerja** | Dashboard analitik dengan visualisasi CCC (Cash Conversion Cycle) dan distribusi modal, serta simulasi likuiditas. |

---

## 🛠️ Teknologi

### Backend
- **Java 21** + **Spring Boot 3.x** (microservices)
- **Python 3.11** + **FastAPI** (service optimasi)
- **PostgreSQL** (data transaksional)
- **MongoDB** (dokumen digital)
- **Redis** (cache)
- **Apache Kafka** (event-driven architecture)

### Frontend
- **Next.js 14** (App Router)
- **TypeScript**
- **Tailwind CSS**
- **TanStack React Query** (data fetching)
- **Recharts** (visualisasi)

### Infrastruktur
- **Docker** & **Docker Compose**
- **GitHub Actions** (CI/CD)

---

## 📁 Struktur Proyek

globaltrade-erp/
├── docs/ # Dokumentasi desain (Modul 1–12)
├── services/
│ ├── lc-service/ # Spring Boot (port 8081)
│ ├── scf-service/ # Spring Boot (port 8082)
│ ├── insurance-service/ # Spring Boot (port 8083)
│ └── wco-service/ # FastAPI Python (port 8084)
├── frontend/web/ # Next.js 14 (port 3000)
├── infrastructure/
│ ├── docker/ # docker-compose.yml
│ └── database/ # Migrasi SQL (Flyway)
└── .github/workflows/ # CI/CD


---

## ⚙️ Cara Menjalankan

### Prasyarat
- **Docker** & **Docker Compose**
- **Java 21** (Temurin)
- **Node.js 20 LTS** + **pnpm**
- **Python 3.11+**

### 1️⃣ Jalankan Infrastruktur (Database, Kafka, Redis)
```bash
cd infrastructure/docker
docker-compose up -d

### 2️⃣ Jalankan Backend Services (4 terminal terpisah)
# Terminal 1: LC Service
cd services/lc-service
./mvnw spring-boot:run

# Terminal 2: SCF Service
cd services/scf-service
./mvnw spring-boot:run

# Terminal 3: Insurance Service
cd services/insurance-service
./mvnw spring-boot:run

# Terminal 4: WCO Service (FastAPI)
cd services/wco-service
python -m venv venv
source venv/bin/activate   # Windows: venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --port 8084

### 3️⃣ Jalankan Frontend
cd frontend/web
pnpm install
pnpm dev

### 4️⃣ Akses Aplikasi

- Frontend: http://localhost:3000

- Login: admin / password

- Swagger (Backend): http://localhost:8081/swagger-ui.html

- FastAPI Docs: http://localhost:8084/docs

### 🧪 Testing End-to-End
Setelah semua service berjalan, buka browser di http://localhost:3000, login, dan ikuti alur:

1. Ajukan LC → muncul di Dashboard LC

2. Upload invoice → muncul di Katalog Lelang

3. Ajukan bidding (via API) → pilih pemenang → pencairan tercatat

4. Ajukan klaim asuransi (invoice harus Overdue) → keputusan via webhook

5. Buka WCO Dashboard → lihat chart dan simulasi

### 📚 Dokumentasi Desain
Seluruh spesifikasi desain (analisis kebutuhan, arsitektur, DFD, BPMN, ERD, UI/UX, dll.) tersedia di folder docs/.

### 👥 Tim Pengembang
Muhammad Bagus Kurniawan – 240605110100

### 📄 Lisensi
Proyek ini dibuat untuk keperluan akademik (Praktikum Rekayasa Perangkat Lunak) dan tidak untuk komersial.

### © 2026 GlobalTrade ERP – All Rights Reserved.
