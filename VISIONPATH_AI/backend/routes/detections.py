from flask import Blueprint, jsonify, g

from database.db import query, execute, now_iso
from .auth_utils import login_required, admin_required, body

bp = Blueprint("detections", __name__, url_prefix="/api/detections")


@bp.post("")
@login_required
def log_events():
    d = body()
    events = d.get("events") if isinstance(d.get("events"), list) else [d]
    saved = 0
    for e in events[:200]:
        if not e.get("label"):
            continue
        execute(
            "INSERT INTO detection_events (user_id, session_id, label, distance_m, side, risk, created_at) "
            "VALUES (?,?,?,?,?,?,?)",
            (g.user["id"], e.get("session_id"), str(e["label"])[:60], e.get("distance_m"),
             e.get("side"), e.get("risk"), now_iso()),
        )
        saved += 1
    return jsonify(saved=saved), 201


@bp.get("/stats")
@admin_required
def stats():
    total = query("SELECT COUNT(*) AS n FROM detection_events")[0]["n"]
    by_label = query("SELECT label, COUNT(*) AS count, AVG(risk) AS avg_risk FROM detection_events "
                     "GROUP BY label ORDER BY count DESC LIMIT 15")
    by_side = query("SELECT COALESCE(side,'unknown') AS side, COUNT(*) AS count FROM detection_events GROUP BY side")
    high = query("SELECT COUNT(*) AS n FROM detection_events WHERE risk >= 1.5")[0]["n"]
    return jsonify(total=total, high_risk=high, by_label=by_label, by_side=by_side)


@bp.get("/recent")
@admin_required
def recent():
    rows = query("SELECT e.*, u.name AS user_name FROM detection_events e "
                 "JOIN users u ON u.id = e.user_id ORDER BY e.id DESC LIMIT 100")
    return jsonify(events=rows)
