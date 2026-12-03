# Java navigation-engine prototype

The original standalone Java version: a simulated grid map with A* route planning, a risk-scoring obstacle
detector, spoken turn-by-turn guidance and a Swing visualiser. It is the proving ground for the logic that was
ported to Kotlin in `mobile/` (`RiskAssessor`, `IndoorNavigator`, guidance wording).

Run (JDK 11+):  `./build.sh` then `./run.sh` (GUI) or `./run.sh --cli --map` (console, add `--voice` for speech).
Windows: `build.bat` and `run.bat`.
