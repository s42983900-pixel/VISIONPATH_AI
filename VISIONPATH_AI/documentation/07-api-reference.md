# REST API reference
Base URL `http://localhost:5000/api`. Send `Authorization: Bearer <token>` on protected routes. Errors: `{"error": "..."}`.

| Method | Path | Who | Purpose |
|---|---|---|---|
| POST | /auth/register | public | `{name, email, password>=8}` returns `{token, user}` |
| POST | /auth/login | public | `{email, password}` returns `{token, user}` |
| GET | /auth/me | user | Current user |
| GET | /users | admin | List users |
| PATCH | /users/{id} | admin | Change name/role |
| DELETE | /users/{id} | admin | Delete user and their records |
| POST | /activity/sessions | user | Start session `{mode: outdoor|indoor|scan, destination?, location_id?}` |
| PATCH | /activity/sessions/{id} | user | `{status: completed|aborted, distance_m?}` |
| GET | /activity/mine | user | My sessions |
| GET | /activity/sessions | admin | All sessions |
| GET | /locations | user | Locations, indoor `map` included |
| POST/PUT/DELETE | /locations[/{id}] | admin | Manage. Indoor map = `{nodes:[{id,x,y}], edges:[[a,b]]}` |
| POST | /detections | user | `{events:[{label,distance_m,side,risk,session_id}]}` |
| GET | /detections/stats, /detections/recent | admin | Statistics |
| GET/POST/DELETE | /emergency/contacts[/{id}] | user | My contacts |
| POST | /emergency/alert | user | Record alert, returns contacts for the phone to SMS |
| GET | /emergency/alerts | admin | All alerts |
| PATCH | /emergency/alerts/{id} | admin | Mark resolved |
| GET | /status | public | Health check |
| GET | /status/summary | admin | Totals for the dashboard |

Emergency contacts are added in the app (Home - Emergency contacts, `ContactsActivity`).
