@echo off
rem Requires JDK 11+ (javac). Builds NavAssist.jar
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
echo Main-Class: navassist.Main> manifest.txt
jar cfm NavAssist.jar manifest.txt -C out .
echo Built NavAssist.jar
