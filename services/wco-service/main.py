print("=== STARTING MAIN ===")
"""
main.py — FastAPI application entry point untuk wco-service.

Konfigurasi:
    - Port  : 8084 (dari .env APP_PORT)
    - CORS  : allow http://localhost:3000 (frontend GlobalTrade ERP)
    - Router: /api/v1/wco/* (routers/optimization.py)
    - Docs  : /docs (Swagger UI), /redoc (ReDoc)

DFD Level 1 — Proses 4.0 "Optimasi Modal Kerja":
    Input : Data LC & invoice aktif
    Output: Dashboard rekomendasi (CCC trend + distribusi modal)
"""

import os
from dotenv import load_dotenv
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from routers import optimization

load_dotenv()

APP_PORT: int = int(os.getenv("APP_PORT", "8084"))

# =============================================================================
# FastAPI App
# =============================================================================

app = FastAPI(
    title="GlobalTrade ERP — WCO Service",
    description=(
        "**Working Capital Optimization Service** untuk GlobalTrade ERP.\n\n"
        "**Proses 4.0 DFD**: Analisis CCC per kuartal, distribusi modal rantai pasok, "
        "dan simulasi optimasi berdasarkan parameter yield & target CCC.\n\n"
        "Semua endpoint dilindungi JWT. "
        "Dapatkan token dari lc-service `POST /api/v1/auth/login` (admin/password)."
    ),
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000", "http://127.0.0.1:3000"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)
# =============================================================================
# CORS — izinkan frontend di localhost:3000
# =============================================================================

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000"],
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"],
    allow_headers=["*"],
)

@app.get("/ping")
async def ping():
    return {"status": "pong"}
# =============================================================================
# Router
# =============================================================================

app.include_router(optimization.router)

# =============================================================================
# Health Check
# =============================================================================

@app.get("/health", tags=["Health"])
def health_check():
    """Health check — dipakai Docker Compose / load balancer."""
    return {"status": "ok"}

# =============================================================================
# Entry Point
# =============================================================================

if __name__ == "__main__":
    import uvicorn

    uvicorn.run(
        "main:app",
        host="0.0.0.0",
        port=APP_PORT,
        reload=True,
        log_level="info",
    )
