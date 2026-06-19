from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import text
from sqlalchemy.orm import Session
from typing import List

from database import get_db
from schemas import (
    WcoDashboardResponse,
    CccTrendItem,
    ModalDistribusiItem,
    WcoParameterRequest,
    WcoSimulationResponse
)
from middleware.auth import get_current_user

router = APIRouter(prefix="/api/v1/wco", tags=["Working Capital"])

# ==================== QUERY 5 (CCC per Kuartal) ====================
SQL_CCC_TREND = text("""
    SELECT
        EXTRACT(QUARTER FROM pd.waktu_pencairan) AS Kuartal,
        COALESCE(AVG(EXTRACT(DAY FROM (pd.waktu_pencairan - inv.tgl_jatuh_tempo))), 0) AS Rata_rata_DSO_Hari,
        COALESCE(SUM(inv.nilai_tagihan), 0) AS Total_Nilai_Invoice
    FROM tb_invoice inv
    JOIN tb_bidding_factoring bf ON inv.id_invoice = bf.id_invoice
    JOIN tb_pencairan_dana pd ON bf.id_bidding = pd.id_bidding
    WHERE inv.status_lelang = 'Sold'
    GROUP BY Kuartal
    ORDER BY Kuartal ASC
""")

# ==================== QUERY 6 (Distribusi Modal) ====================
SQL_DISTRIBUSI_MODAL = text("""
    WITH ModalKerja AS (
        SELECT 'Piutang' AS Komponen, COALESCE(SUM(nilai_tagihan), 0) AS Nilai
        FROM tb_invoice WHERE status_lelang = 'Active'
        UNION ALL
        SELECT 'Kas' AS Komponen, COALESCE(SUM(nilai_cair), 0) AS Nilai
        FROM tb_pencairan_dana
        WHERE EXTRACT(MONTH FROM waktu_pencairan) = EXTRACT(MONTH FROM CURRENT_DATE)
          AND EXTRACT(YEAR FROM waktu_pencairan) = EXTRACT(YEAR FROM CURRENT_DATE)
    )
    SELECT Komponen, Nilai,
           ROUND((Nilai / NULLIF(SUM(Nilai) OVER(), 0)) * 100, 2) AS Persentase
    FROM ModalKerja
""")

# ==================== ENDPOINT DASHBOARD ====================
@router.get("/dashboard", response_model=WcoDashboardResponse)
def get_dashboard(
    db: Session = Depends(get_db),
    current_user: dict = Depends(get_current_user)
):
    try:
        # Eksekusi Query 5
        ccc_rows = db.execute(SQL_CCC_TREND).fetchall()
        ccc_trend = [
            CccTrendItem(
                kuartal=int(row[0]),
                rata_rata_dso_hari=float(row[1]),
                total_nilai_invoice=float(row[2])
            )
            for row in ccc_rows
        ]

        # Eksekusi Query 6
        modal_rows = db.execute(SQL_DISTRIBUSI_MODAL).fetchall()
        distribusi_modal = [
            ModalDistribusiItem(
                komponen=row[0],
                nilai=float(row[1]),
                persentase=float(row[2])
            )
            for row in modal_rows
        ]

        return WcoDashboardResponse(
            ccc_trend=ccc_trend,
            distribusi_modal=distribusi_modal
        )

    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


# ==================== ENDPOINT SIMULASI ====================
import logging
logging.basicConfig(level=logging.DEBUG)

@router.post("/simulate", response_model=WcoSimulationResponse)
def simulate(
    request: WcoParameterRequest,
    db: Session = Depends(get_db),
    current_user: dict = Depends(get_current_user)
):
    try:
        # 1. Hitung total Nilai_Cair bulan ini
        total_cair = db.execute(
            text("""
                SELECT COALESCE(SUM(nilai_cair), 0)
                FROM tb_pencairan_dana
                WHERE EXTRACT(MONTH FROM waktu_pencairan) = EXTRACT(MONTH FROM CURRENT_DATE)
                  AND EXTRACT(YEAR FROM waktu_pencairan) = EXTRACT(YEAR FROM CURRENT_DATE)
            """)
        ).scalar()
        print(f"DEBUG: total_cair = {total_cair}")

        proyeksi_likuiditas = float(total_cair) * (1 - request.yield_persen / 100.0)
        print(f"DEBUG: proyeksi_likuiditas = {proyeksi_likuiditas}")

        # 2. Hitung rata-rata CCC aktual
        avg_ccc = db.execute(
            text("""
                SELECT COALESCE(AVG(rata_rata_dso_hari), 0)
                FROM (
                    SELECT AVG(EXTRACT(DAY FROM (pd.waktu_pencairan - inv.tgl_jatuh_tempo))) AS rata_rata_dso_hari
                    FROM tb_invoice inv
                    JOIN tb_bidding_factoring bf ON inv.id_invoice = bf.id_invoice
                    JOIN tb_pencairan_dana pd ON bf.id_bidding = pd.id_bidding
                    WHERE inv.status_lelang = 'Sold'
                    GROUP BY EXTRACT(QUARTER FROM pd.waktu_pencairan)
                ) sub
            """)
        ).scalar()
        avg_ccc = float(avg_ccc) if avg_ccc is not None else 0.0
        print(f"DEBUG: avg_ccc = {avg_ccc}")

        raw_skor = 100 - (avg_ccc - request.target_ccc_hari)
        skor = max(0, min(100, raw_skor))
        print(f"DEBUG: skor = {skor}")

        return WcoSimulationResponse(
            parameter=request,
            proyeksi_likuiditas=proyeksi_likuiditas,
            skor_kesehatan=int(skor)
        )
    except Exception as e:
        print(f"ERROR di simulate: {e}")
        import traceback
        traceback.print_exc()
        raise HTTPException(status_code=500, detail=str(e))


# ==================== ENDPOINT TEST KONEKSI ====================
@router.get("/test-db")
def test_db(
    db: Session = Depends(get_db),
    current_user: dict = Depends(get_current_user)
):
    result = db.execute(text("SELECT 1")).scalar()
    return {"status": "ok", "result": result}