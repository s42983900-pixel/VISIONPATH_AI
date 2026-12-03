# VISIONPATH AI
**AI-Powered Augmented Reality Navigation and Assistance System for Visually Impaired People**

An individual final-year project made of three connected applications:

1. **Mobile app** (Android, Kotlin) - used by visually impaired people: AI object detection, obstacle warnings,
   voice assistant, text reading (OCR), GPS and indoor navigation, AR arrow overlay, emergency alerts.
2. **Backend API** (Python Flask + MySQL) - accounts, locations/indoor maps, activity records, emergency alerts.
3. **Web dashboard** (React) - administrators monitor activity and manage locations. It is fully accessible
   (high-contrast themes, adjustable text, focus mode, keyboard and screen-reader support).

> **Safety:** VisionPath AI is a navigation aid. It must never replace a white cane or guide dog,
> especially around roads, stairs or other hazards. Test only in controlled environments with a helper present.

## Folder structure
```
VISIONPATH_AI/
├── mobile/                      Android Studio project (open this folder)
│   └── app/src/main/java/com/visionpath/ai/
│       ├── app/                 Login, Home, Detection, Navigation, Contacts screens, API client
│       ├── camera/              CameraX live feed
│       ├── ai_detection/        TFLite detector, risk assessor, hazard monitor, OCR
│       ├── voice_assistant/     Text-to-speech, voice commands, vibration patterns
│       ├── navigation/          GPS + compass, indoor graph (A*), step tracker
│       ├── ar_navigation/       Arrow overlay, ARCore check
│       └── emergency/           SMS + location alert
├── backend/                     Flask API (app.py, routes/, models/, database/, tests/)
├── web/                         React dashboard (src/components, src/pages, src/assets)
├── ai_models/                   object_detection/ and text_recognition/ notes (put the .tflite model in mobile assets)
├── navigation_prototype_java/   Original Java simulator that validated the guidance logic
├── documentation/               Architecture, modules, roadmap, setup, API, accessibility, safety/testing, report outline
├── scripts/                     Environment check and run scripts (Windows .bat and Linux/Mac .sh)
└── README.md
```

## Quick start (Windows)
1. `scripts\check_environment.bat` - checks Python, Node, npm, Git, Java.
2. `scripts\run_backend.bat` - starts the API at http://localhost:5000 (admin: `admin@visionpath.local` / `ChangeMe123!`, change in `backend/.env`).
3. `scripts\run_web.bat` - starts the dashboard at http://localhost:5173.
4. Android Studio - open `mobile/`, add the detection model (see `ai_models/object_detection/README.md`),
   set `API_BASE_URL` in `mobile/app/build.gradle.kts`, run on your phone.

Full instructions: `documentation/06-setup-guide.md`.

## First milestone - a working AI vision assistant
Open the app - activate the camera - detect an object with AI - convert it to a spoken description - audio/vibration warning.
This is `DetectionActivity`.

## What has and has not been verified in this package
| Part | Status |
|---|---|
| Backend (Flask) | **Tested:** 7 automated tests pass (auth, roles, sessions, detections, locations/indoor maps, emergency flow, health) on SQLite. MySQL path is written but not run here. |
| Web dashboard | **Compiles and renders:** the whole app bundles with esbuild and key components render server-side. It has not been run in a live browser against the API. Run `npm install` first. |
| Java prototype | **Tested:** compiles and runs end to end. |
| Android app | **Not compiled or run** - there is no Android SDK in the environment that built this package. Expect small fixes on the first Gradle sync (library or plugin versions). The `.tflite` model is not included. |
| Accessibility | Contrast ratios computed and verified. Screen-reader and device testing still need to be done by you (script in `documentation/08-...`). |

## Documentation index
`00-project-profile` - `01-architecture` - `02-modules-and-features` - `03-technology-stack` - `04-screens` -
`05-roadmap` - `06-setup-guide` - `07-api-reference` - `08-accessibility-and-design-system` -
`09-web-project-themes` - `10-safety-and-testing` - `11-future-work` - `12-report-outline`
