<div align="center">
  <h1>Moa</h1>
  <p><strong>A Smart Personal Finance &amp; Pocket Budgeting App</strong></p>
  <p><em>Project for the Mobile App Development course</em></p>
  <br>
  <img src="docs/moa.jpeg" alt="Moa home screen: spending per card, monthly budget and pockets" width="220">
</div>

<br>

Moa connects to your bank accounts and cards, sorts every payment into a *pocket* (Food, Transport,
Shopping, Fun, …), and tells you when a pocket is close to its monthly budget.

---

## Features

- **Onboarding & account**: sign up, log in, forgot password (6-digit reset code). The session is stored
  encrypted with an Android Keystore key.
- **Connect your bank**: choose from 22 Korean banks and connect several accounts or cards.
- **Home dashboard**: spending per card, the monthly budget with daily average and days left, a weekly
  spending chart and recent transactions.
- **Pockets**: payments are sorted into pockets automatically. If you move a payment to another pocket,
  Moa sends that shop's future payments to the new pocket too.
- **Budgets**: set a monthly budget per pocket. The month picker also shows past months' spending.
- **All transactions**: grouped by day, with a pocket filter and pull-to-refresh.
- **Notifications**: an in-app list with an unread badge, plus push notifications for new payments and
  for pockets that reach 80% or 100% of their budget.
- **Currency**: compares KRW exchange rates from official central bank sources.
- **Profile**: your connected accounts, with disconnect.

## Tech stack

| Area | Used |
|---|---|
| Language / UI | Kotlin 2.3, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose with type-safe routes |
| Networking | Retrofit 3, OkHttp, kotlinx.serialization |
| Images | Coil 3 (SVG illustrations) |
| Push | Firebase Cloud Messaging |
| Security | Android Keystore (AES-256-GCM) for the session |
| Build | Android Gradle Plugin 9, min SDK 34, target SDK 36 |

The backend is a separate repository: [ava-builds/moa-backend](https://github.com/ava-builds/moa-backend).
It is **already deployed**, so you don't need to run it.

---

## Download the app

Just want to try Moa? Install the APK, no Android Studio needed. Get it from either place:

- **Release [v1.0.0](https://github.com/mineraleee/Moa/releases/tag/v1.0.0)**: download `moa-v1.0.apk` from the *Assets* list.
- **In this repository**: [`frontend/app/release/moa-v1.0.apk`](frontend/app/release/moa-v1.0.apk), then tap **Download raw file**.

To install it:

1. Download the APK on an Android phone running **Android 14 or newer**.
2. Open the file. If Android asks, allow your browser or file manager to **install unknown apps**.
3. Tap **Install**, open Moa, and sign up. To connect a bank, use a demo account from [Try it](#5-try-it).

---

## Getting started

Want to build the app yourself instead? Follow these steps.

### 1. Requirements

- [Android Studio](https://developer.android.com/studio) (latest stable).
- An Android phone or emulator running **Android 14 (API 34) or newer**.

### 2. Get the code

```bash
git clone https://github.com/mineraleee/Moa.git
```

### 3. Add `google-services.json`

The app uses Firebase for push notifications and won't build without this file.

1. Ask a team member for **`google-services.json`**.
2. Put it at **`frontend/app/google-services.json`**.

### 4. Open and run

1. In Android Studio, open the **`frontend/`** folder, not the repository root.
2. Wait for **Gradle Sync** to finish.
3. Pick your phone or emulator, then press **Run ▶**.

The app is already set up to use the deployed backend (`moa.apiBaseUrl` in
[`frontend/gradle.properties`](frontend/gradle.properties)).

> **First request is slow:** the backend runs on a free server that goes to sleep when nobody uses it.
> The first request after that can take up to ~1 minute. If you see a connection error, wait a moment and
> pull down to refresh.

### 5. Try it

1. **Sign up** with any email and a password of at least 6 characters.
2. **Connect a bank** with a demo account. Both use the same username and password:

   | Bank | Account | Username | Password |
   |---|---|---|---|
   | KB국민은행 (KB Kookmin Bank) | KB Check Card, with sample payments | `minji.demo` | `demo1234` |
   | 신한은행 (Shinhan Bank) | Shinhan Savings, bank account | `minji.demo` | `demo1234` |

   Connect one, then use **Add card** on Home to connect the other.

3. Allow notifications when asked, so you get payment and budget alerts.
4. Open **Pockets**, set a budget, and move a payment to another pocket to see the app learn.

### Forgot password

No email is sent. The 6-digit reset code is written to the **backend's server log**, and is valid for
10 minutes. So, we as developer can read it from the log and give it to you.

---

## Project structure

```
Moa/
├── docs/                     # Screenshots
├── ui/                       # Design references
└── frontend/                 # Android Studio project (open this folder)
    └── app/src/main/
        ├── assets/           # SVG illustrations (onboarding, pockets)
        ├── res/              # Strings, icons (vector drawables), fonts, themes
        └── java/com/example/moa/
            ├── MainActivity.kt
            ├── MoaApplication.kt      # Starts the DI container and the notification channel
            ├── ui/                    # MoaApp: scaffold, bottom bar, session handling
            ├── navigation/            # MoaNavHost and the bottom-bar tabs
            ├── core/
            │   ├── designsystem/      # Theme (colors, type, spacing, shapes) and shared components
            │   ├── ui/                # Shared UI helpers (error text, budget sheet, pocket visuals)
            │   ├── model/             # Domain models used by the UI
            │   ├── network/           # Retrofit APIs, DTOs, error handling, auth interceptors
            │   ├── data/              # Repositories, mappers, encrypted session store
            │   ├── push/              # FCM service, token handling, notifications
            │   ├── di/                # AppContainer (manual dependency injection)
            │   └── util/              # Formatting, time zone
            └── feature/               # One folder per screen or flow
                ├── onboarding/
                ├── auth/              # login, register, forgot password
                ├── bank/              # connect bank
                ├── home/
                ├── pockets/           # Pockets tab + pocket detail
                ├── transactions/      # All transactions
                ├── notifications/
                ├── currency/
                └── profile/
```

Each feature follows the same pattern:

```
Screen (Compose) → ViewModel (StateFlow UI state) → Repository → Retrofit API → moa-backend
```

- **Screens** only draw UI state and pass user actions to the ViewModel.
- **Repositories** return `Result<T>` and turn network DTOs into domain models, so screens never see JSON.
- An expired login token is refreshed automatically. If that fails, the app returns to the Login screen.

---

## Want to run the backend on your own laptop?

You don't have to: the app already works with the deployed backend. But if you'd like to run everything
locally (to change the backend, read its logs, or avoid the slow first request), here's how.

**1. Start the backend.** Clone [ava-builds/moa-backend](https://github.com/ava-builds/moa-backend) and
follow its README: add `serviceAccountKey.json` and `.env` (including `FIREBASE_WEB_API_KEY`), then run it.
When `http://localhost:8080/health` returns `{"status":"ok"}`, it's ready.

> Your `google-services.json` must come from the **same Firebase project** as the backend's
> `serviceAccountKey.json`, otherwise push notifications won't arrive.

**2. Point the app to your laptop.** In [`frontend/gradle.properties`](frontend/gradle.properties), change
`moa.apiBaseUrl` (keep the trailing `/`):

| Running the app on | Set | Also do |
|---|---|---|
| A phone over USB | `moa.apiBaseUrl=http://127.0.0.1:8080/` | Run `adb reverse tcp:8080 tcp:8080`. Run it again whenever you unplug the cable or restart the phone. |
| The emulator | `moa.apiBaseUrl=http://10.0.2.2:8080/` | Nothing else. |

**3. Sync Gradle and run the app again.**

To check the connection, open Chrome on the phone or emulator and go to the same address followed by
`health` (for example `http://127.0.0.1:8080/health`). You should see `{"status":"ok"}`.

When you're done, set `moa.apiBaseUrl` back to the deployed URL. Plain `http://` only works for
`127.0.0.1`, `localhost` and `10.0.2.2`. Any other server needs `https://`.

---

## Team

| Name | GitHub |
|---|---|
| Aliya Rizqiningrum Salamun | [@aliyars](https://github.com/aliyars) |
| Najwa Kahani Fatima | [@najwakahanifatima](https://github.com/najwakahanifatima) |
| Heleni Gratia Tampubolon | [@mineraleee](https://github.com/mineraleee) |
| 에이데다소이 | [@ava-builds](https://github.com/ava-builds) |

Thank you ~