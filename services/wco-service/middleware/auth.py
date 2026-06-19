"""
middleware/auth.py — JWT Authentication dependency untuk wco-service.

Menggunakan python-jose untuk decode dan validasi JWT.
Secret dibaca dari .env (JWT_SECRET).
Algorithm: HS256 — kompatibel dengan semua service Spring Boot GlobalTrade.
"""

import os
from dotenv import load_dotenv
from fastapi import Depends, HTTPException, status
from fastapi.security import OAuth2PasswordBearer
from jose import JWTError, jwt

load_dotenv()

JWT_SECRET: str = os.getenv(
    "JWT_SECRET",
    "GlobalTrade2025SuperSecretKeyForJWTToken1234567890123456",
)
JWT_ALGORITHM: str = "HS256"

# OAuth2 scheme: membaca token dari header "Authorization: Bearer <token>"
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/api/v1/auth/login")


def get_current_user(token: str = Depends(oauth2_scheme)) -> dict:
    """
    FastAPI dependency — validasi JWT Bearer token.

    1. Decode JWT dengan JWT_SECRET + HS256.
    2. Cek field "sub" ada di payload.
    3. Jika gagal → HTTP 401 Unauthorized.

    Returns:
        dict payload JWT, contoh: {"sub": "admin", "iat": ..., "exp": ...}
    """
    credentials_exception = HTTPException(
        status_code=status.HTTP_401_UNAUTHORIZED,
        detail="Token tidak valid atau sudah expired. Silakan login kembali.",
        headers={"WWW-Authenticate": "Bearer"},
    )

    try:
        payload: dict = jwt.decode(
            token,
            JWT_SECRET,
            algorithms=[JWT_ALGORITHM],
            options={"verify_aud": False},
        )
        username: str | None = payload.get("sub")
        if username is None:
            raise credentials_exception
        return payload
    except Exception as e:
        print(f"Auth error: {e}")
        raise HTTPException(status_code=401, detail="Invalid token")
