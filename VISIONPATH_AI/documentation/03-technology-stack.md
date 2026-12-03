# Technology stack

| Area | Technology | Purpose |
|---|---|---|
| Mobile | Android Studio + **Kotlin** | Android application |
| Mobile | CameraX | Live camera frames |
| Mobile | **Google ARCore** | AR capability check now; anchored AR later |
| Mobile | **TensorFlow Lite / LiteRT** (Task Vision) | On-device object detection |
| Mobile | **Google ML Kit** | On-device OCR |
| Mobile | Fused Location + rotation-vector sensor | GPS and compass |
| AI | Object detector: EfficientDet-Lite0 (default) or **YOLO** | Real-time detection |
| AI | OpenCV (optional) | Pre-processing / lab experiments on a laptop |
| Backend | **Python + Flask** | REST API, JWT login |
| Database | **MySQL** (SQLite for quick tests) | Users, maps, sessions, detections, alerts |
| Web | **React.js** (Vite) | Admin dashboard |
| Web | **HTML + CSS + JavaScript** | Accessible styling and themes |
| Tools | VS Code, Android Studio, Python, Node.js, MySQL, GitHub | Development |

## Notes
* **YOLO needs conversion and optimisation** before it runs efficiently on Android, and the licence must be
  verified (Ultralytics is AGPL-3.0). See `ai_models/object_detection/README.md`. EfficientDet-Lite0 is the
  default because it loads directly with the Task Library and is Apache-2.0.
* The Java prototype (`navigation_prototype_java/`) was used to design and test the guidance logic.
