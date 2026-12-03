from flask import Blueprint, jsonify, g

from database.db import query, query_one, execute, now_iso
from .auth_utils import login_required, admin_required, body

bp = Blueprint("emergency", __name__, url_prefix="/api/emergency")


@bp.get("/contacts")
@login_required
def contacts():
    return jsonify(contacts=query("SELECT * FROM emergency_contacts WHERE user_id = ?", (g.user["id"],)))


@bp.post("/contacts")
@login_required
def add_contact():
    d = body()
    name, phone = (d.get("name") or "").strip(), (d.get("phone") or "").strip()
    if not name or len(phone) < 5:
        return jsonify(error="Name and a valid phone number are required"), 400
    cid = execute("INSERT INTO emergency_contacts (user_id, name, phone, relationship) VALUES (?,?,?,?)",
                  (g.user["id"], name, phone, d.get("relationship")))
    return jsonify(contact=query_one("SELECT * FROM emergency_contacts WHERE id = ?", (cid,))), 201


@bp.delete("/contacts/<int:cid>")
@login_required
def delete_contact(cid):
    execute("DELETE FROM emergency_contacts WHERE id = ? AND user_id = ?", (cid, g.user["id"]))
    return jsonify(deleted=cid)


@bp.post("/alert")
@login_required
def alert():
    """Record an alert. The phone sends the SMS itself; the server keeps the record
    and returns the user's contacts so the app can notify them."""
    d = body()
    aid = execute(
        "INSERT INTO emergency_alerts (user_id, latitude, longitude, message, status, created_at) VALUES (?,?,?,?,?,?)",
        (g.user["id"], d.get("latitude"), d.get("longitude"),
         (d.get("message") or "Emergency assistance requested")[:300], "open", now_iso()))
    contacts = query("SELECT * FROM emergency_contacts WHERE user_id = ?", (g.user["id"],))
    return jsonify(alert_id=aid, contacts=contacts), 201


@bp.get("/alerts")
@admin_required
def alerts():
    rows = query("SELECT a.*, u.name AS user_name FROM emergency_alerts a "
                 "JOIN users u ON u.id = a.user_id ORDER BY a.id DESC LIMIT 200")
    return jsonify(alerts=rows)


@bp.patch("/alerts/<int:aid>")
@admin_required
def resolve(aid):
    execute("UPDATE emergency_alerts SET status = ? WHERE id = ?", (body().get("status", "resolved"), aid))
    return jsonify(alert=query_one("SELECT * FROM emergency_alerts WHERE id = ?", (aid,)))
