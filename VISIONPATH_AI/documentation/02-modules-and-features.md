# Modules and features

| # | Module | Functionality | Where it lives | Status |
|---|---|---|---|---|
| 1 | User authentication | Registration and login | `backend/routes/auth.py`, `mobile/.../app/LoginActivity.kt`, `web/src/pages/Login.jsx` | Backend tested; app/web code written |
| 2 | AI object detection | People, vehicles, chairs, benches, etc. | `mobile/.../ai_detection/ObjectDetectorEngine.kt` | Code written; needs model file + device test |
| 3 | Obstacle detection | Risk scoring and warnings | `RiskAssessor.kt`, `HazardMonitor.kt` (logic proven in the Java prototype) | Code written; device test needed |
| 4 | Voice assistant | Voice commands in, speech out | `voice_assistant/SpeechManager.kt`, `VoiceCommandListener.kt`, `HapticManager.kt` | Code written; device test needed |
| 5 | Text recognition | Signboards, room numbers | `ai_detection/TextReader.kt` (ML Kit) | Code written; device test needed |
| 6 | AR navigation | Directional arrow over camera | `ar_navigation/DirectionArrowView.kt`, `ArSupport.kt` | Overlay + ARCore check done; world-anchored AR is future work |
| 7 | GPS navigation | Outdoor guidance | `navigation/GpsNavigator.kt` | Straight-line routes; street routing is a plug-in |
| 8 | Indoor navigation | Mapped rooms and corridors | `navigation/IndoorNavigator.kt`, `StepTracker.kt`, dashboard map editor | Graph + A* done; no beacon positioning |
| 9 | Emergency assistance | SMS + location to contacts | `emergency/EmergencyManager.kt`, `backend/routes/emergency.py` | Backend tested; SMS needs device test |
| 10 | Web dashboard | Monitor and manage | `web/` | Compiles and renders; run `npm install` to use |

## Dashboard capabilities (as specified)
Admin login - user management - navigation activity records - location and indoor-map management -
AI detection statistics - emergency notification records - system status.
