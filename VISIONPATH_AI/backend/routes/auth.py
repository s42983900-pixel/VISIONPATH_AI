from flask import Blueprint, jsonify, g
from werkzeug.security import generate_password_hash, check_password_hash

from database.db import query_one, execute, now_iso
from models.serializers import public_user
from .auth_utils import make_token, login_required, body

bp = Blueprint("auth", __name__, url_prefix="/api/auth")


@bp.post("/register")
def register():
    d = body()
    name = (d.get("name") or "").strip()
    email = (d.get("email") or "").strip().lower()
    password = d.get("password") or ""
    if not name or "@" not in email or len(password) < 8:
        return jsonify(error="Name, a valid email and a password of 8+ characters are required"), 400
    if query_one("SELECT id FROM users WHERE email = ?", (email,)):
        return jsonify(error="Email already registered"), 409
    uid = execute(
        "INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?,?,?,?,?)",
        (name, email, generate_password_hash(password), "user", now_iso()),
    )
    user = query_one("SELECT * FROM users WHERE id = ?", (uid,))
    return jsonify(token=make_token(user), user=public_user(user)), 201


@bp.post("/login")
def login():
    d = body()
    email = (d.get("email") or "").strip().lower()
    user = query_one("SELECT * FROM users WHERE email = ?", (email,))
    if not user or not check_password_hash(user["password_hash"], d.get("password") or ""):
        return jsonify(error="Invalid email or password"), 401
    execute("UPDATE users SET last_login = ? WHERE id = ?", (now_iso(), user["id"]))
    return jsonify(token=make_token(user), user=public_user(user))


@bp.get("/me")
@login_required
def me():
    return jsonify(user=public_user(g.user))
