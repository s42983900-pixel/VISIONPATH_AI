import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))
from app import create_app  # noqa: E402


class ApiTests(unittest.TestCase):
    def setUp(self):
        fd, self.path = tempfile.mkstemp(suffix=".db")
        os.close(fd)
        self.app = create_app({"DATABASE_URL": f"sqlite:///{self.path}", "TESTING": True,
                               "ADMIN_EMAIL": "admin@test.local", "ADMIN_PASSWORD": "AdminPass123"})
        self.c = self.app.test_client()

    def tearDown(self):
        os.remove(self.path)

    def auth(self, token):
        return {"Authorization": f"Bearer {token}"}

    def login_admin(self):
        r = self.c.post("/api/auth/login", json={"email": "admin@test.local", "password": "AdminPass123"})
        self.assertEqual(r.status_code, 200)
        return r.get_json()["token"]

    def register(self, email="user@test.local"):
        r = self.c.post("/api/auth/register", json={"name": "Test User", "email": email, "password": "password123"})
        self.assertEqual(r.status_code, 201)
        return r.get_json()["token"]

    def test_register_login_and_me(self):
        tok = self.register()
        r = self.c.get("/api/auth/me", headers=self.auth(tok))
        self.assertEqual(r.get_json()["user"]["email"], "user@test.local")
        self.assertNotIn("password_hash", r.get_data(as_text=True))
        self.assertEqual(self.c.post("/api/auth/login", json={"email": "user@test.local", "password": "bad"}).status_code, 401)

    def test_duplicate_and_weak_password(self):
        self.register()
        r = self.c.post("/api/auth/register", json={"name": "x", "email": "user@test.local", "password": "password123"})
        self.assertEqual(r.status_code, 409)
        r = self.c.post("/api/auth/register", json={"name": "x", "email": "a@b.c", "password": "short"})
        self.assertEqual(r.status_code, 400)

    def test_admin_only_routes(self):
        tok = self.register()
        self.assertEqual(self.c.get("/api/users", headers=self.auth(tok)).status_code, 403)
        self.assertEqual(self.c.get("/api/users").status_code, 401)
        admin = self.login_admin()
        r = self.c.get("/api/users", headers=self.auth(admin))
        self.assertEqual(len(r.get_json()["users"]), 2)

    def test_sessions_detections_and_stats(self):
        tok = self.register()
        h = self.auth(tok)
        s = self.c.post("/api/activity/sessions", json={"mode": "scan"}, headers=h).get_json()["session"]
        r = self.c.post("/api/detections", json={"events": [
            {"label": "person", "distance_m": 2, "side": "AHEAD", "risk": 1.5, "session_id": s["id"]},
            {"label": "chair", "distance_m": 3, "side": "LEFT", "risk": 0.7}]}, headers=h)
        self.assertEqual(r.get_json()["saved"], 2)
        done = self.c.patch(f"/api/activity/sessions/{s['id']}", json={"status": "completed", "distance_m": 120}, headers=h)
        self.assertEqual(done.get_json()["session"]["status"], "completed")
        admin = self.auth(self.login_admin())
        st = self.c.get("/api/detections/stats", headers=admin).get_json()
        self.assertEqual(st["total"], 2)
        self.assertEqual(st["high_risk"], 1)
        summ = self.c.get("/api/status/summary", headers=admin).get_json()
        self.assertEqual(summ["sessions"], 1)

    def test_locations_with_indoor_map(self):
        admin = self.auth(self.login_admin())
        bad = self.c.post("/api/locations", json={"name": "Lab", "type": "indoor", "map": {"nodes": []}}, headers=admin)
        self.assertEqual(bad.status_code, 400)
        ok = self.c.post("/api/locations", headers=admin, json={
            "name": "Block A", "type": "indoor",
            "map": {"nodes": [{"id": "door", "x": 0, "y": 0}, {"id": "room1", "x": 5, "y": 0}],
                    "edges": [["door", "room1"]]}})
        self.assertEqual(ok.status_code, 201)
        tok = self.register()
        locs = self.c.get("/api/locations", headers=self.auth(tok)).get_json()["locations"]
        self.assertEqual(locs[0]["map"]["nodes"][1]["id"], "room1")
        self.assertEqual(self.c.post("/api/locations", json={"name": "x"}, headers=self.auth(tok)).status_code, 403)

    def test_emergency_flow(self):
        tok = self.register()
        h = self.auth(tok)
        self.assertEqual(self.c.post("/api/emergency/contacts", json={"name": "Mum", "phone": "+911234567890"}, headers=h).status_code, 201)
        a = self.c.post("/api/emergency/alert", json={"latitude": 13.08, "longitude": 80.27}, headers=h).get_json()
        self.assertEqual(len(a["contacts"]), 1)
        admin = self.auth(self.login_admin())
        alerts = self.c.get("/api/emergency/alerts", headers=admin).get_json()["alerts"]
        self.assertEqual(alerts[0]["status"], "open")
        r = self.c.patch(f"/api/emergency/alerts/{alerts[0]['id']}", json={"status": "resolved"}, headers=admin)
        self.assertEqual(r.get_json()["alert"]["status"], "resolved")

    def test_health(self):
        self.assertEqual(self.c.get("/api/status").get_json()["status"], "ok")


if __name__ == "__main__":
    unittest.main()
