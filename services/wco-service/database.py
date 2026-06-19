"""
database.py — SQLAlchemy engine & session factory untuk wco-service.

Membaca DATABASE_URL dari file .env menggunakan python-dotenv.
Menyediakan dependency get_db() untuk diinjeksi ke setiap endpoint FastAPI.
"""

import os
from dotenv import load_dotenv
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

# Muat variabel dari .env sebelum apapun diakses
load_dotenv()

DATABASE_URL: str = os.getenv(
    "DATABASE_URL",
    "postgresql://gt_user:gt_password_dev@localhost:5432/globaltrade_db",
)

# Engine PostgreSQL (psycopg2-binary)
engine = create_engine(
    DATABASE_URL,
    pool_pre_ping=True,  # cek koneksi sebelum dipakai ulang
    pool_size=5,
    max_overflow=10,
    echo=False,          # ubah ke True untuk debug query di console
)

# Session factory
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

# Base class untuk ORM models
Base = declarative_base()


def get_db():
    """
    FastAPI dependency: buat DB session per-request, tutup setelah selesai.

    Penggunaan:
        @router.get("/...")
        def endpoint(db: Session = Depends(get_db)):
            ...
    """
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
