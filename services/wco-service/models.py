"""
models.py — SQLAlchemy ORM models untuk wco-service (READ-ONLY).

Model-model ini merefleksikan tabel yang dimiliki oleh layanan lain.
wco-service HANYA membaca data — tidak ada operasi INSERT/UPDATE/DELETE.

Tabel:
    tb_invoice           → scf-service
    tb_pencairan_dana    → scf-service
    tb_bidding_factoring → scf-service
"""

from sqlalchemy import Column, String, Numeric, Date, DateTime
from database import Base


class Invoice(Base):
    """Refleksi tb_invoice — data invoice eksportir di SCF Marketplace."""
    __tablename__ = "tb_invoice"

    ID_Invoice      = Column("ID_Invoice",      String(20),     primary_key=True)
    ID_Eksportir    = Column("ID_Eksportir",     String(15),     nullable=False)
    Nilai_Tagihan   = Column("Nilai_Tagihan",    Numeric(15, 2), nullable=False)
    Tgl_Jatuh_Tempo = Column("Tgl_Jatuh_Tempo", Date,           nullable=False)
    Status_Lelang   = Column("Status_Lelang",    String(10),     nullable=False)


class BiddingFactoring(Base):
    """Refleksi tb_bidding_factoring — penawaran bid bank mitra."""
    __tablename__ = "tb_bidding_factoring"

    ID_Bidding   = Column("ID_Bidding",   String(20),     primary_key=True)
    ID_Invoice   = Column("ID_Invoice",   String(20),     nullable=False)
    Yield_Persen = Column("Yield_Persen", Numeric(5, 2),  nullable=False)


class PencairanDana(Base):
    """Refleksi tb_pencairan_dana — rekam pencairan dana ke eksportir."""
    __tablename__ = "tb_pencairan_dana"

    No_Referensi    = Column("No_Referensi",    String(20),     primary_key=True)
    ID_Bidding      = Column("ID_Bidding",      String(20),     nullable=False)
    Nilai_Cair      = Column("Nilai_Cair",      Numeric(15, 2), nullable=False)
    Waktu_Pencairan = Column("Waktu_Pencairan", DateTime,       nullable=False)
