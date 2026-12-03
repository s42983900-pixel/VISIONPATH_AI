"""VisionPath AI backend (Flask). Run:  python app.py"""
from flask import Flask, jsonify, request
from werkzeug.security import generate_password_hash

from config import Config
from database.db import Db, close_db, query_one, execute, now_iso
from routes import auth, users, activity, locations, detections, emergency, status


def create_app(overrides=None):
    app = Flask(__name__)
    app.config.from_object(Config)
    if overrides:
        app.config.update(overrides)

    db = Db(app.config["DATABASE_URL"])
    db.create_tables()
    app.config["DB"] = db
    app.teardown_appcontext(close_db)

    for module in (auth, users, activity, locations, detections, emergency, status):
        app.register_blueprint(module.bp)

    @app.after_request
    def cors(resp):
        resp.headers["Access-Control-Allow-Origin"] = app.config["CORS_ORIGIN"]
        resp.headers["Access-Control-Allow-Headers"] = "Content-Type, Authorization"
        resp.headers["Access-Control-Allow-Methods"] = "GET, POST, PUT, PATCH, DELETE, OPTIONS"
        return resp

    @app.route("/api/<path:_p>", methods=["OPTIONS"])
    def preflight(_p):
        return ("", 204)

    @app.errorhandler(404)
    def not_found(_e):
        return jsonify(error="Not found"), 404

    @app.errorhandler(500)
    def server_error(_e):
        return jsonify(error="Server error"), 500

    with app.app_context():
        ensure_admin(app)
    return app


def ensure_admin(app):
    email = app.config["ADMIN_EMAIL"].lower()
    if not query_one("SELECT id FROM users WHERE email = ?", (email,)):
        execute("INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?,?,?,?,?)",
                ("Administrator", email, generate_password_hash(app.config["ADMIN_PASSWORD"]), "admin", now_iso()))


if __name__ == "__main__":
    create_app().run(host="0.0.0.0", port=5000, debug=True)
