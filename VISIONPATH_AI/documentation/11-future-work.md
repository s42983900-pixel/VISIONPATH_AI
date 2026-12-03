# Future work and optional upgrades
1. **ARCore world-anchored arrows:** create an ARCore `Session`, anchor a 3D arrow along the route (Sceneform/Filament or OpenGL).
2. **Street-following routes:** implement `RouteProvider` with the Google Directions API (walking) or OpenRouteService.
3. **Custom model** for doors, stairs, kerbs, potholes, zebra crossings; add depth from ARCore Depth API or LiDAR where available.
4. **Indoor positioning** with BLE beacons, Wi-Fi RTT, QR/NFC tags at junctions, or ARCore Cloud Anchors.
5. **YOLO** via the plain TFLite `Interpreter` (see `ai_models/object_detection/README.md`).
6. **Multi-language** speech and OCR (Tamil, Hindi, ...).
7. **Dashboard:** map-based indoor editor (drag nodes), charts over time, CSV export, push notifications for emergency alerts.
8. **Security hardening:** HTTPS, token refresh, rate limiting, audit log, move emergency SMS server-side with a gateway.
9. **Wearables:** haptic belt or smart-glasses camera feeding the same `HazardMonitor`.
