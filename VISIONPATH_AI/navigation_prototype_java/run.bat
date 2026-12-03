@echo off
if not exist NavAssist.jar call build.bat
java -jar NavAssist.jar %*
