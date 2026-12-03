from flask import Blueprint, jsonify, g

from database.db import query, query_one, execute, now_iso
from .auth_utils import login_required, admin_required, body

bp = Blueprint("activity", __name__, url_prefix="/api/activity")


@bp.post("/sessions")
@login_required
def start_session():
    d = body()
    mode = d.get("mode", "outdoor")
    if mode not in ("outdoor", "indoor", "scan"):
        return jsonify(error="mode must be outdoor, indoor or scan"), 400
    sid = execute(
        "INSERT INTO navigation_sessions (user_id, location_id, destination, mode, status, started_at) "
        "VALUES (?,?,?,?,?,?)",
        (g.user["id"], d.get("location_id"), d.get("destination"), mode, "active", now_iso()),
    )
    return jsonify(session=query_one("SELECT * FROM navigation_sessions WHERE id = ?", (sid,))), 201


@bp.patch("/sessions/<int:sid>")
@login_required
def end_session(sid):
    s = query_one("SELECT * FROM navigation_sessions WHERE id = ? AND user_id = ?", (sid, g.user["id"]))
    if not s:
        return jsonify(error="Session not found"), 404
    d = body()
    status = d.get("status", s["status"])
    if status not in ("active", "completed", "aborted"):
        return jsonify(error="Invalid status"), 400
    ended = now_iso() if status != "active" else None
    execute(
        "UPDATE navigation_sessions SET status = ?, distance_m = ?, ended_at = ? WHERE id = ?",
        (status, d.get("distance_m", s["distance_m"]), ended, sid),
    )
    return jsonify(session=query_one("SELECT * FROM navigation_sessions WHERE id = ?", (sid,)))


@bp.get("/mine")
@login_required
def my_sessions():
    rows = query("SELECT * FROM navigation_sessions WHERE user_id = ? ORDER BY id DESC LIMIT 100", (g.user["id"],))
    return jsonify(sessions=rows)


@bp.get("/sessions")
@admin_required
def all_sessions():
    rows = query(
        "SELECT s.*, u.name AS user_name FROM navigation_sessions s "
        "JOIN users u ON u.id = s.user_id ORDER BY s.id DESC LIMIT 200"
    )
    return jsonify(sessions=rows)
