"""Create tables and the default admin account:  python init_db.py"""
from app import create_app

create_app()
print("Database ready. Admin account ensured (see ADMIN_EMAIL / ADMIN_PASSWORD in .env).")
