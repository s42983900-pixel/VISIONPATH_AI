# Safety and testing

## Safety statement (shown in the app, dashboard footer, and spoken on first launch)
VisionPath AI is a navigation **aid**. It must never be presented as a reliable substitute for a white cane or
guide dog, especially around roads, stairs, platforms, water or other hazards.

## Rules for testing
* Test in a **controlled environment** (empty corridor, college lab, closed car park).
* A sighted helper stays within arm's reach during every test with a blind or low-vision participant.
* Obtain informed consent; do not record faces or save camera images (the app uploads only labels, distances and risk values).
* Report accuracy honestly: false negatives (missed obstacles) are the dangerous failure.

## Known limits (state these in your report)
* Distance from bounding-box height is an estimate; partly visible or unusual objects are mis-sized.
* COCO models do not know doors, stairs, kerbs or potholes - train a custom model for those.
* GPS is 5-20 m accurate and poor between tall buildings; compass drifts near metal.
* Step counting drifts; indoor positioning is dead-reckoning plus manual correction, not beacons.
* Phone must be held upright, camera forward; hand-held motion blurs frames.

## Test plan
| Area | Test | Pass criteria |
|---|---|---|
| Backend | `python -m unittest discover -s tests -v` | 7/7 pass |
| Auth | Register, duplicate email, wrong password, short password | Correct HTTP codes 201/409/401/400 |
| Authorisation | User token on admin routes | 403; no token 401 |
| Detection | 20 objects at 1, 2, 3, 5 m | Record detection rate and distance error per class |
| Warnings | Person walking toward the phone | Caution at about 2-3 steps, danger at 1 step; vibration matches |
| Latency | Stopwatch from object entering view to speech | Report average (aim under 1.5 s) |
| OCR | 30 signs and 10 room numbers | Report % read correctly |
| Voice | 10 commands in quiet and noisy rooms | Report recognition rate |
| GPS | Walk a 300 m route | Arrow and speech match the real direction; arrival within 10 m |
| Indoor | 3 routes on a mapped corridor | Arrives at the right door; note step-count drift |
| Emergency | Press and hold with 2 contacts | SMS received with map link; record appears on dashboard; short press does nothing |
| Offline | Airplane mode | Detection, voice, OCR still work; emergency uses cached contacts |
| Battery/thermal | 30 min continuous scanning | Report battery % used and heat |
| Accessibility | Script in `08-...` | No serious axe/Lighthouse issues |
| User study | 3-5 volunteers (with permission) | Collect usability feedback (SUS questionnaire) |
