# Object detection model

The Android app loads **`efficientdet_lite0.tflite`** from `mobile/app/src/main/assets/`.

## Recommended default: EfficientDet-Lite0 (COCO)
* Runs well on phones, fully offline, licence **Apache-2.0**.
* Must be the TensorFlow Lite version **with metadata**, because the TensorFlow Lite Task Library reads the class
  labels from the file. Search "EfficientDet-Lite0 TFLite" on Kaggle Models / TensorFlow Hub / MediaPipe model pages.
* Copy the downloaded file to `mobile/app/src/main/assets/efficientdet_lite0.tflite`.
* It detects the 80 COCO classes (person, car, bus, bicycle, chair, bench, dog, traffic light, ...).
  Doors, stairs and potholes are **not** COCO classes - see "Training your own" below.

## Using YOLO instead
* Ultralytics YOLO models are released under **AGPL-3.0** (a commercial licence is sold separately).
  For a college project that is usually fine, but confirm with your guide and read the current licence terms.
* Export: `yolo export model=yolo11n.pt format=tflite imgsz=320`
* YOLO exports normally carry **no Task-Library metadata**, so you must replace `ObjectDetectorEngine.kt` with
  code that uses the plain `Interpreter` API (resize to 320x320, run, decode boxes, apply non-max suppression).
  Keep the `RawDetection` output type and the rest of the app does not change.

## Training your own (doors, stairs, kerbs)
1. Collect 300-1000 photos per class in real corridors and streets (different light, angles).
2. Label them (Roboflow / Label Studio / CVAT).
3. Fine-tune with TensorFlow Lite Model Maker style tooling or Ultralytics, export to TFLite.
4. Add the new labels to the `weight` and `realHeightM` tables in `RiskAssessor.kt`
   (e.g. `"stairs" to 4`, `"door" to 1`, door height 2.0 m).

## Checking the model
Put 20 test photos in a folder, run them through the model on a laptop first and record precision/recall per class
for your report. Re-test on the phone: speed (frames per second) and battery use matter as much as accuracy.
