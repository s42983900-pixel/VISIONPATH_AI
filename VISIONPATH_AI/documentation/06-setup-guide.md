# Setup guide (Windows laptop)

## Step 1A - Project folder
1. Unzip `VISIONPATH_AI.zip` to Desktop or Downloads (keeps the folder name `VISIONPATH_AI`).
2. Open VS Code - File - Open Folder - choose `VISIONPATH_AI`.

## Step 1B - Check installed software (VS Code terminal, one by one)
```
python --version
node --version
npm --version
git --version
```
Or run `scripts\check_environment.bat`. Use the installed versions where possible; install only what is missing.

| Software | Purpose |
|---|---|
| VS Code | Backend and web development |
| Android Studio | Mobile application |
| Python 3.10+ | AI and backend |
| Node.js 18+ | React web application |
| MySQL (optional at first) | Database |
| GitHub / Git | Source control |

## Step 1C - First working prototype
Start the backend, then the mobile app, and demonstrate: camera - AI detection - spoken description - warning.
Test in a **controlled environment** only.

## Run the backend
```
cd backend
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
copy .env.example .env
python app.py
```
Runs at http://localhost:5000. Default admin (change it in `.env`): `admin@visionpath.local` / `ChangeMe123!`.
Automated tests: `python -m unittest discover -s tests -v`.

Switch to MySQL: create a database (`CREATE DATABASE visionpath CHARACTER SET utf8mb4;`) and set
`DATABASE_URL=mysql://user:password@localhost:3306/visionpath` in `.env`. Tables are created automatically.

## Run the web dashboard
```
cd web
copy .env.example .env
npm install
npm run dev
```
Open http://localhost:5173 and sign in with the admin account.

## Run the mobile app
1. Android Studio - Open - choose the `mobile` folder - wait for Gradle sync.
2. Copy the detection model into `mobile/app/src/main/assets/` (see `ai_models/object_detection/README.md`).
3. In `mobile/app/build.gradle.kts`, set `API_BASE_URL`:
   emulator = `http://10.0.2.2:5000`; real phone = `http://<laptop Wi-Fi IP>:5000` (same Wi-Fi network;
   allow Python through the Windows firewall; run Flask with host 0.0.0.0 - already the default).
4. Plug in the phone (USB debugging on) and press Run.
5. Register in the app. Log in to the dashboard as admin and add a location (outdoor with coordinates, or indoor with a map).

## Troubleshooting
| Problem | Fix |
|---|---|
| "AI model missing" spoken | Model file not in `assets/` or wrong name |
| App cannot reach server | Wrong `API_BASE_URL`, firewall, or different Wi-Fi |
| Gradle sync fails on versions | Use Android Studio's suggested plugin upgrade, keep Kotlin and AGP matching |
| No speech | Install a text-to-speech engine in phone settings |
| Dashboard shows "Failed to fetch" | Backend not running, or `CORS_ORIGIN` differs from the dashboard URL |
