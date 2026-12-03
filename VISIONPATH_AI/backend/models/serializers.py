"""Helpers that turn DB rows into safe JSON (never exposes password hashes)."""


def public_user(row):
    return {
        "id": row["id"],
        "name": row["name"],
        "email": row["email"],
        "role": row["role"],
        "created_at": row["created_at"],
        "last_login": row.get("last_login"),
    }
