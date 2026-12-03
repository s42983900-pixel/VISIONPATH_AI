# System architecture

Five layers. Offline-first: Layers 1-3 work without internet; Layers 4-5 add accounts, shared maps and monitoring.

```
+-------------------------------------------------------------+
| Layer 1  MOBILE APP  (Android, Kotlin)                      |
|  Camera - Microphone - GPS - Voice - Vibration              |
+----------------------------+--------------------------------+
| Layer 2  AI PROCESSING (on phone)                           |
|  Object detection (TFLite) - OCR (ML Kit) - Scene/risk -    |
|  Distance estimation                                        |
+----------------------------+--------------------------------+
| Layer 3  NAVIGATION ENGINE (on phone)                       |
|  GPS + compass - Route planning (A*) - Indoor graph +       |
|  step counting - Obstacle alerts                            |
+----------------------------+--------------------------------+
                             | HTTPS / JSON (when online)
+----------------------------v--------------------------------+
| Layer 4  BACKEND (Python Flask)                             |
|  REST API - MySQL - Users - Emergency contacts              |
+----------------------------+--------------------------------+
| Layer 5  WEB DASHBOARD (React)                              |
|  Admin panel - Activity - Locations/indoor maps - Alerts    |
+-------------------------------------------------------------+
```

## Per-frame data flow (the heart of the system)
1. CameraX delivers a frame (`camera/CameraController`).
2. `ObjectDetectorEngine` finds objects (TensorFlow Lite, on device).
3. `RiskAssessor` estimates each object's distance from its bounding-box height and gives it a risk score:
   `risk = class weight / distance in steps`.
4. `HazardMonitor` chooses the most dangerous object: risk >= 1.5 gives a *caution* (spoken warning + two short
   pulses); risk >= 3.0 gives *danger* (urgent "Stop..." + one long pulse).
5. Events are batched and sent to the backend every 5 seconds (skipped silently when offline).

## Outdoor navigation
GPS position + compass heading -> bearing to next waypoint -> "continue straight / bear left / turn right / turn around"
+ distance, spoken and vibrated; an arrow is drawn over the camera view. Route source is pluggable (`RouteProvider`).

## Indoor navigation
Administrators draw a building as a graph (entrance, junctions, rooms with x/y metres) in the dashboard.
The app runs A* on that graph and turns the path into steps such as "Turn left, then walk forward 12 meters".
Distance is tracked with the step sensor (about 0.7 m/step); an "I reached this point" button fixes drift.

## Security notes
* Passwords are hashed (Werkzeug PBKDF2). API uses signed JWT tokens (24 h).
* Dashboard accepts **administrator** accounts only; the dashboard can read data but never controls a user's movement.
* Change `SECRET_KEY`, the admin password, and use HTTPS before any real deployment.
