@echo off
echo ===== VisionPath AI - environment check (Step 1B) =====
echo.
echo [Python]
python --version
echo [Node.js]
node --version
echo [npm]
npm --version
echo [Git]
git --version
echo [Java - needed only for the Java prototype]
java -version
echo [MySQL - optional, SQLite works for testing]
mysql --version
echo.
echo If a command says "not recognized", install that tool or reopen VS Code after installing.
echo Android Studio is checked by opening it: Help - About shows the version.
pause
