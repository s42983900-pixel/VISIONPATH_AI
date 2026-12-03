import json

from flask import Blueprint, jsonify

from database.db import query, query_one, execute, now_iso
from .auth_utils import login_required, admin_required, body

bp = Blueprint("locations", __name__, url_prefix="/api/locations")


def _clean(d):
    name = (d.get("name") or "").strip()
    typ = d.get("type", "outdoor")
    if not name or typ not in ("outdoor", "indoor"):
        return None, "Name is required and type must be outdoor or indoor"
    map_json = d.get("map")
    if map_json is not None:
        if isinstance(map_json, str):
            try:
                map_json = json.loads(map_json)
            except ValueError:
                return None, "map must be valid JSON"
        if not isinstance(map_json, dict) or "nodes" not in map_json or "edges" not in map_json:
            return None, "Indoor map needs 'nodes' and 'edges'"
        map_json = json.dumps(map_json)
    return (name, typ, d.get("description"), d.get("latitude"), d.get("longitude"), map_json), None


def _out(row):
    row = dict(row)
    row["map"] = json.loads(row.pop("map_json")) if row.get("map_json") else None
    return row


@bp.get("")
@login_required
def list_locations():
    return jsonify(locations=[_out(r) for r in query("SELECT * FROM locations ORDER BY name")])


@bp.post("")
@admin_required
def create_location():
    vals, err = _clean(body())
    if err:
        return jsonify(error=err), 400
    lid = execute(
        "INSERT INTO locations (name, type, description, latitude, longitude, map_json, created_at) "
        "VALUES (?,?,?,?,?,?,?)", vals + (now_iso(),))
    return jsonify(location=_out(query_one("SELECT * FROM locations WHERE id = ?", (lid,)))), 201


@bp.put("/<int:lid>")
@admin_required
def update_location(lid):
    if not query_one("SELECT id FROM locations WHERE id = ?", (lid,)):
        return jsonify(error="Location not found"), 404
    vals, err = _clean(body())
    if err:
        return jsonify(error=err), 400
    execute(
        "UPDATE locations SET name=?, type=?, description=?, latitude=?, longitude=?, map_json=? WHERE id=?",
        vals + (lid,))
    return jsonify(location=_out(query_one("SELECT * FROM locations WHERE id = ?", (lid,))))


@bp.delete("/<int:lid>")
@admin_required
def delete_location(lid):
    execute("DELETE FROM locations WHERE id = ?", (lid,))
    return jsonify(deleted=lid)
