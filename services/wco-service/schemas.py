"""
schemas.py — Pydantic schemas untuk wco-service.

Referensi:
    04_output_design.md: Output 4 — Bar Chart CCC per kuartal, Donut Chart distribusi modal
    05_input_design.md : Input 4  — Yield 0.01–99.99%, Target CCC 1–365 hari
    12_construction.md : Query 5 (CCC trend), Query 6 (distribusi modal)
"""

from __future__ import annotations
from pydantic import BaseModel, Field


# =============================================================================
# Dashboard Response Items
# =============================================================================

class CccTrendItem(BaseModel):
    """Satu titik data tren CCC per kuartal — output Query 5."""
    kuartal: int
    rata_rata_dso_hari: float
    total_nilai_invoice: float

    class Config:
        from_attributes = True


class ModalDistribusiItem(BaseModel):
    """Satu komponen distribusi modal — output Query 6."""
    komponen: str
    nilai: float
    persentase: float

    class Config:
        from_attributes = True


class WcoDashboardResponse(BaseModel):
    """Response untuk GET /api/v1/wco/dashboard."""
    ccc_trend: list[CccTrendItem]
    distribusi_modal: list[ModalDistribusiItem]


# =============================================================================
# Simulasi Parameter
# =============================================================================

class WcoParameterRequest(BaseModel):
    """
    Request body untuk POST /api/v1/wco/simulate.
    Validasi sesuai Input 4 (05_input_design.md):
        - Yield_Persen : 0.01 – 99.99%
        - Target CCC   : 1 – 365 hari
    """
    yield_persen: float = Field(
        ...,
        ge=0.01,
        le=99.99,
        description="Yield factoring dalam persen (0.01–99.99)",
        examples=[5.5],
    )
    target_ccc_hari: int = Field(
        ...,
        ge=1,
        le=365,
        description="Target Cash Conversion Cycle dalam hari (1–365)",
        examples=[30],
    )


class WcoSimulationResponse(BaseModel):
    """Response untuk POST /api/v1/wco/simulate."""
    parameter: WcoParameterRequest
    proyeksi_likuiditas: float = Field(
        description="Total Nilai_Cair bulan ini × (1 - yield_persen/100)",
    )
    skor_kesehatan: int = Field(
        description="Skor 0–100: max(0, 100 - (CCC_aktual - target_ccc_hari))",
        ge=0,
        le=100,
    )
