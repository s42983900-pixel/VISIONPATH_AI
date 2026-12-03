#!/bin/sh
# Requires JDK 11+ (javac). Builds out/ and NavAssist.jar
set -e
rm -rf out && mkdir out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
printf "Main-Class: navassist.Main\n" > manifest.txt
jar cfm NavAssist.jar manifest.txt -C out .
echo "Built NavAssist.jar"
