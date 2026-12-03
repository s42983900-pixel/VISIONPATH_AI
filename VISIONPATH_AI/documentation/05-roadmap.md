# Development roadmap (individual project, built in stages)

| Phase | Work | Deliverable | Status in this package |
|---|---|---|---|
| 1 | Project setup and UI | Basic working screens | Done (layouts, dashboard shell) |
| 2 | Backend and database | API and user accounts | Done and tested (7 automated tests) |
| 3 | Camera integration | Live camera feed | Code written (`CameraController`) |
| 4 | AI object detection | Working detection | Code written; add the model file |
| 5 | Voice assistant and OCR | Spoken descriptions | Code written |
| 6 | GPS navigation | Outdoor route guidance | Code written (straight-line routing) |
| 7 | AR integration | AR indicators | Arrow overlay done; ARCore anchors = future work |
| 8 | Indoor navigation | Mapped indoor routes | Graph + A* + step counting written |
| 9 | Web dashboard | Admin website | Done (compiles; run it) |
| 10 | Testing and documentation | Final project | Docs + test plan done; on-device testing is yours |

**Development order matters:** make AI detection and voice assistance work first (phases 3-5), then add navigation
and AR. Do not spend time on visual polish before the core system works.

## First milestone: a working AI vision assistant
1. Open the mobile app. 2. Activate the camera. 3. Detect an object with AI.
4. Convert the detection into a spoken description. 5. Give an audio or vibration warning.
(`DetectionActivity` implements exactly this flow.)
