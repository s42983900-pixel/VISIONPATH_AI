"""Minimal DB layer that works with MySQL (PyMySQL) and SQLite using the same SQL.

SQL is written with '?' placeholders; they are converted to '%s' for MySQL.
"""
import sqlite3
from datetime import datetime, timezone
from urllib.parse import urlparse, unquote

from flask import g, current_app

SCHEMA = [
    """CREATE TABLE IF NOT EXISTS users (
        id {pk},
        name VARCHAR(120) NOT NULL,
        email VARCHAR(190) NOT NULL UNIQUE,
        password_hash VARCHAR(255) NOT NULL,
        role VARCHAR(20) NOT NULL DEFAULT 'user',
        created_at VARCHAR(32) NOT NULL,
        last_login VARCHAR(32) NULL
    )""",
    """CREATE TABLE IF NOT EXISTS emergency_contacts (
        id {pk},
        user_id INTEGER NOT NULL,
        name VARCHAR(120) NOT NULL,
        phone VARCHAR(40) NOT NULL,
        relationship VARCHAR(60) NULL
    )""",
    """CREATE TABLE IF NOT EXISTS locations (
        id {pk},
        name VARCHAR(160) NOT NULL,
        type VARCHAR(20) NOT NULL DEFAULT 'outdoor',
        description TEXT NULL,
        latitude DOUBLE NULL,
        longitude DOUBLE NULL,
        map_json {longtext} NULL,
        created_at VARCHAR(32) NOT NULL
    )""",
    """CREATE TABLE IF NOT EXISTS navigation_sessions (
        id {pk},
        user_id INTEGER NOT NULL,
        location_id INTEGER NULL,
        destination VARCHAR(200) NULL,
        mode VARCHAR(20) NOT NULL DEFAULT 'outdoor',
        status VARCHAR(20) NOT NULL DEFAULT 'active',
        distance_m DOUBLE NULL,
        started_at VARCHAR(32) NOT NULL,
        ended_at VARCHAR(32) NULL
    )""",
    """CREATE TABLE IF NOT EXISTS detection_events (
        id {pk},
        user_id INTEGER NOT NULL,
        session_id INTEGER NULL,
        label VARCHAR(60) NOT NULL,
        distance_m DOUBLE NULL,
        side VARCHAR(10) NULL,
        risk DOUBLE NULL,
        created_at VARCHAR(32) NOT NULL
    )""",
    """CREATE TABLE IF NOT EXISTS emergency_alerts (
        id {pk},
        user_id INTEGER NOT NULL,
        latitude DOUBLE NULL,
        longitude DOUBLE NULL,
        message VARCHAR(300) NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'open',
        created_at VARCHAR(32) NOT NULL
    )""",
]


def now_iso():
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


class Db:
    def __init__(self, url):
        self.url = url
        parsed = urlparse(url)
        self.kind = "mysql" if parsed.scheme.startswith("mysql") else "sqlite"
        self.parsed = parsed

    def connect(self):
        if self.kind == "sqlite":
            path = self.parsed.path
            path = path[1:] if path.startswith("/") and not path.startswith("//") else path
            conn = sqlite3.connect(path or ":memory:")
            conn.row_factory = sqlite3.Row
            return conn
        import pymysql
        from pymysql.cursors import DictCursor
        return pymysql.connect(
            host=self.parsed.hostname or "localhost",
            port=self.parsed.port or 3306,
            user=unquote(self.parsed.username or "root"),
            password=unquote(self.parsed.password or ""),
            database=self.parsed.path.lstrip("/"),
            cursorclass=DictCursor,
            charset="utf8mb4",
        )

    def prepare(self, sql):
        return sql if self.kind == "sqlite" else sql.replace("?", "%s")

    def create_tables(self):
        pk = "INTEGER PRIMARY KEY AUTOINCREMENT" if self.kind == "sqlite" else "INTEGER PRIMARY KEY AUTO_INCREMENT"
        longtext = "TEXT" if self.kind == "sqlite" else "LONGTEXT"
        conn = self.connect()
        try:
            cur = conn.cursor()
            for stmt in SCHEMA:
                cur.execute(stmt.format(pk=pk, longtext=longtext))
            conn.commit()
        finally:
            conn.close()


def get_db():
    if "db" not in g:
        g.db = current_app.config["DB"]
        g.conn = g.db.connect()
    return g.db, g.conn


def close_db(_exc=None):
    conn = g.pop("conn", None)
    g.pop("db", None)
    if conn is not None:
        conn.close()


def query(sql, params=()):
    db, conn = get_db()
    cur = conn.cursor()
    cur.execute(db.prepare(sql), params)
    rows = cur.fetchall()
    return [dict(r) for r in rows]


def query_one(sql, params=()):
    rows = query(sql, params)
    return rows[0] if rows else None


def execute(sql, params=()):
    """Run INSERT/UPDATE/DELETE, commit, and return lastrowid."""
    db, conn = get_db()
    cur = conn.cursor()
    cur.execute(db.prepare(sql), params)
    conn.commit()
    return cur.lastrowid
