# Project profile

| Item | Value |
|---|---|
| **Project name** | VisionPath AI |
| **Full title** | AI-Powered Augmented Reality Navigation and Assistance System for Visually Impaired People |
| **Type** | Individual final-year project |
| **Applications** | 1. Android mobile app for visually impaired users  2. Web admin dashboard  3. Python backend API |
| **Objective** | An intelligent navigation system that understands the user's surroundings with computer vision, gives real-time voice guidance, detects obstacles, recognises text, and assists indoor and outdoor navigation. |
| **Design principle** | Basic assistance runs **on the phone** (offline). The server only stores accounts, maps and records. |
| **Safety principle** | AR arrows are supplementary. Every essential instruction is also spoken and vibrated. The app never replaces a white cane or guide dog. |

## Answers to the "which setup / focus" questions
| Question | Answer used in this project |
|---|---|
| Tech stack | Kotlin (Android Studio) + TensorFlow Lite + ML Kit + ARCore; Python Flask + MySQL; React + HTML/CSS/JS |
| Project scope | Final-year college project, built by one person, in 10 phases |
| Preferred focus | Daily-life navigation (AI, voice, GPS, indoor) **plus** an accessibility-first web design system |

## Two details to confirm before real-device testing (fill these in)
1. **Android phone brand and model:** ______________________
   * Check ARCore support on Google's "ARCore supported devices" list. The app also reports it on screen
     ("ARCore: supported / not supported").
   * Needs Android 8.0 (API 26) or newer, a rear camera, vibration motor, and (for indoor step counting) a step sensor.
2. **Android Studio installed on the laptop?**  Yes / No. If no, install the current stable version, open the
   `mobile/` folder and let it sync Gradle. The first sync downloads the Android SDK and libraries (internet needed).

> The project cannot be compiled without these, but the backend and web dashboard run without an Android phone.
