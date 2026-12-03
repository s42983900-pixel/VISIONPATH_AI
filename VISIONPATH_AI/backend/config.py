import os


def load_env_file(path=".env"):
    """Tiny .env reader so no extra dependency is needed."""
    if not os.path.exists(path):
        return
    with open(path, encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                k, v = line.split("=", 1)
                os.environ.setdefault(k.strip(), v.strip())


load_env_file()


class Config:
    SECRET_KEY = os.environ.get("SECRET_KEY", "dev-secret-change-me")
    DATABASE_URL = os.environ.get("DATABASE_URL", "sqlite:///visionpath.db")
    ADMIN_EMAIL = os.environ.get("ADMIN_EMAIL", "admin@visionpath.local")
    ADMIN_PASSWORD = os.environ.get("ADMIN_PASSWORD", "ChangeMe123!")
    CORS_ORIGIN = os.environ.get("CORS_ORIGIN", "http://localhost:5173")
    TOKEN_HOURS = 24
