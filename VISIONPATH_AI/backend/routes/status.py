from flask import Blueprint, jsonify

from database.db import query, now_iso
from .auth_utils import admin_required

bp = Blueprint("status", __name__, url_prefix="/api/status")


@bp.get("")
def health():
    try:
        query("SELECT 1 AS ok")
        db_ok = True
    except Exception:  # noqa: BLE001 - report any DB failure as "down"
        db_ok = False
    return jsonify(status="ok" if db_ok else "degraded", database="up" if db_ok else "down", time=now_iso())


@bp.get("/summary")
@admin_required
def summary():
    def count(table, where=""):
        return query(f"SELECT COUNT(*) AS n FROM {table} {where}")[0]["n"]
    return jsonify(
        users=count("users"),
        locations=count("locations"),
        sessions=count("navigation_sessions"),
        active_sessions=count("navigation_sessions", "WHERE status = 'active'"),
        detections=count("detection_events"),
        open_alerts=count("emergency_alerts", "WHERE status = 'open'"),
        alerts=count("emergency_alerts"),
    )
