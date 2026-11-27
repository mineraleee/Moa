# Moa
A Smart Personal Finance &amp; Pocket Budgeting App

Android app (Kotlin + Jetpack Compose) in [`frontend/`](frontend). It talks to **moa-backend** (separate repo).

## How to run

### 1. Firebase (once)
Use the **same Firebase project** as the backend's `serviceAccountKey.json`.

1. Firebase Console → **Authentication → Sign-in method** → enable **Email/Password**.
2. **Project settings → Add app → Android**, package name `com.example.moa` (SHA-1 not needed).
3. Download `google-services.json` and put it in `frontend/app/google-services.json`.
   It is git-ignored: share it privately, never commit it.

### 2. Backend
Set it up as described in the moa-backend README (`serviceAccountKey.json`, `.env`). Make sure
**`FIREBASE_WEB_API_KEY`** is set (Project settings → General → *Web API Key*), otherwise sign up / log in return 500.

Then start it (in the backend repo folder, PowerShell):
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat run
```
Check: `http://localhost:8080/health` → `{"status":"ok"}`

### 3. Phone over USB
Forward the phone's port 8080 to the laptop (the app calls `http://127.0.0.1:8080/`):
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```
Test from the phone: open Chrome → `http://localhost:8080/health` → `{"status":"ok"}` means it's connected.

> `adb reverse` is lost whenever the cable is unplugged, the phone restarts or adb restarts.
> If the app suddenly can't connect, run the command again.

### 3b. …or an emulator
Start the emulator first, then use **one** of these:

- **Same as a phone (simplest):** run the `adb reverse tcp:8080 tcp:8080` command above while the emulator is running.
  No other change needed. Run it again after restarting the emulator.
- **Without `adb reverse`:** the emulator reaches the laptop at `10.0.2.2`. Add this to
  `frontend/gradle.properties`, then Sync Gradle:
  ```properties
  moa.apiBaseUrl=http://10.0.2.2:8080/
  ```
  Remove the line again before testing on a real phone.

Test: open Chrome in the emulator → `http://localhost:8080/health` (with `adb reverse`) or
`http://10.0.2.2:8080/health` (without) → `{"status":"ok"}`.

### 4. App
Open the **`frontend/`** folder in Android Studio (not the repo root) → **Sync Gradle** → pick your phone or emulator → **Run ▶**.

To use a deployed backend instead of the laptop, set `moa.apiBaseUrl=https://<your-backend>/` in `frontend/gradle.properties`.
