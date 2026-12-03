Put the on-device object-detection model here, named exactly:

    efficientdet_lite0.tflite

It must be a TensorFlow Lite model WITH metadata (the TensorFlow Lite Task Library reads labels
from it). EfficientDet-Lite0 (COCO, Apache-2.0) is the recommended default. See
ai_models/object_detection/README.md in the project root for download steps and for using a YOLO model.
Without the file the app still starts and tells the user that the AI model is missing.
