#!/bin/sh
# Usage: ./run.sh            (GUI)   |  ./run.sh --cli --map   |  add --voice for speech
[ -f NavAssist.jar ] || ./build.sh
java -jar NavAssist.jar "$@"
