# Text recognition (OCR)

The app uses **Google ML Kit Text Recognition** (Latin script). The model is downloaded/bundled by Google Play
services and the Gradle dependency, so **no model file is needed in this folder**.

Used for: signboards, room numbers, notice boards (`ai_detection/TextReader.kt`).

Tips for good results (include them in the user guide):
* Hold the phone 30-60 cm from the sign, steady, with good light.
* Room numbers (2-4 digits, optional letter) are picked out and announced separately.

Other scripts (Tamil, Hindi, Devanagari, Chinese, Japanese, Korean) need the matching ML Kit dependency, e.g.
`com.google.mlkit:text-recognition-devanagari`, and a different recognizer options class.

Test plan idea: photograph 30 real signs, count how many are read correctly, report the accuracy.
