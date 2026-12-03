from flask import Blueprint, jsonify

from database.db import query, query_one, execute
from models.serializers import public_user
from .auth_utils import admin_required, body

bp = Blueprint("users", __name__, url_prefix="/api/users")


@bp.get("")
@admin_required
def list_users():
    return jsonify(users=[public_user(u) for u in query("SELECT * FROM users ORDER BY id")])


@bp.patch("/<int:uid>")
@admin_required
def update_user(uid):
    d = body()
    user = query_one("SELECT * FROM users WHERE id = ?", (uid,))
    if not user:
        return jsonify(error="User not found"), 404
    role = d.get("role", user["role"])
    if role not in ("user", "admin"):
        return jsonify(error="Role must be 'user' or 'admin'"), 400
    execute("UPDATE users SET name = ?, role = ? WHERE id = ?", (d.get("name", user["name"]), role, uid))
    return jsonify(user=public_user(query_one("SELECT * FROM users WHERE id = ?", (uid,))))


@bp.delete("/<int:uid>")
@admin_required
def delete_user(uid):
    if not query_one("SELECT id FROM users WHERE id = ?", (uid,)):
        return jsonify(error="User not found"), 404
    for table in ("emergency_contacts", "detection_events", "navigation_sessions", "emergency_alerts"):
        execute(f"DELETE FROM {table} WHERE user_id = ?", (uid,))
    execute("DELETE FROM users WHERE id = ?", (uid,))
    return jsonify(deleted=uid)
