# Idiot in Motion (IIM)

A simple, offline-first personal Android productivity app for tracking daily activities, time spent, and long-term consistency across a 24-hour day.

Built for personal use as a direct-install APK (not published on the Play Store) using free-tier cloud infrastructure (₹0 cost).

---

## Features

- **Today Tab**
  - **24-Hour Overview Pie Chart:** Visualizes every logged activity alongside the remaining time as **Unlogged** (always totaling 24 hours).
  - **Quick Time Logging:** Tap any active activity to enter **Hours** and **Minutes** (with `+15m`, `+30m`, and `+1h` quick buttons). Minutes roll over into hours automatically when saved.
  - **Log Past Days:** Use the calendar button to pick any date up to today and backfill or edit missed logs.
  - **Activity Management:** Add activities with custom daily goals and choose from **20 colors**. Use **Manage** to edit or disable activities, and re-enable them anytime from **Disabled Activities** without losing historical data.
- **History Tab**
  - Single-activity **line graph** with a dashed daily goal reference line.
  - Switch between **1W**, **2W**, **4W**, and **8W** ranges.
  - View **Total**, **Avg / day**, and **Daily goal** for the selected period (including disabled activities).
- **Profile Tab**
  - Displays signed-in Google account name and email.
  - **Cloud Sync** status (`Synced`, `Syncing...`, `Offline`) with last-synced timestamp and manual **Sync** button (also accessible from the top bar on all tabs).
  - **Appearance** switcher: **System** (default), **Light**, and **Dark** modes.
  - Explicit **Logout** (local session stays logged in offline and across app restarts).
- **Offline-First & Recoverable**
  - All writes go straight to local **Room/SQLite** first and work without internet.
  - When online, changes sync automatically to **Supabase** and can be restored on reinstall by signing in with the same Google account.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin (`2.1.20`) |
| UI | Jetpack Compose, Material 3, Navigation Compose, custom `Canvas` charts |
| Architecture | Offline-first MVVM (`ViewModel` + `StateFlow`) |
| Local Database | Room (`2.7.1`) with KSP + SQLite (explicit schema migrations) |
| Cloud Database | Supabase (`3.1.4`, `postgrest-kt`) on PostgreSQL with Row Level Security (RLS) |
| Authentication | Google Sign-In via Android Credential Manager (`1.5.0`) + Supabase Auth (`auth-kt`) |
| Networking | Ktor Android client (`3.1.2`) + `kotlinx.serialization` |
| Tooling | Android Studio, Gradle (`8.13`), Version Catalog (`libs.versions.toml`) |
| Android Target | `minSdk 26` (Android 8.0) / `compileSdk 36` / `targetSdk 36` |

---

## Project Structure

```text
app/src/main/java/com/iim/productivity/
├── IIMApplication.kt          # Lazy singleton container (DB, repositories, preferences)
├── MainActivity.kt            # Single-activity host, edge-to-edge, auth gate, 3-tab NavHost
├── data/
│   ├── AuthRepository.kt      # Credential Manager Google login + offline-safe session cache
│   ├── ProductivityRepository.kt # Local-first Room CRUD operations
│   ├── SyncRepository.kt      # Mutex-serialized two-way push/pull sync with Supabase
│   ├── ThemePreference.kt     # System / Light / Dark mode persistence
│   ├── local/                 # Room entities, DAOs, AppDatabase (with migrations)
│   └── remote/                # Supabase client provider and @Serializable DTOs
└── ui/
    ├── components/            # Shared IIMTopBar (logo, title, sync icon)
    ├── screens/               # LoginScreen, TodayScreen/VM, HistoryScreen/VM, ProfileScreen
    └── theme/                 # Material 3 Light & Dark color schemes
```

---

## How to Install

### Option 1: Install the Built APK Directly
1. Download or copy `app-release.apk` to your Android phone (Android 8.0+).
2. Tap the APK file and allow **Install unknown apps** if prompted.
   - *Or install from PC via ADB:*
     ```powershell
     adb install -r path\to\app-release.apk
     ```
3. Open **Idiot in Motion** and tap **Sign in with Google**.

### Option 2: Build from Source in Android Studio
1. **Clone the repository** and open the folder in **Android Studio**.
2. Wait for **Gradle Sync** to finish (ensure Android SDK `36` and JDK `17+` are configured).
3. **Set up Supabase (Free Tier):**
   - Create a project on [supabase.com](https://supabase.com).
   - Run the table and RLS SQL in **SQL Editor**:
     ```sql
     create table if not exists public.activities (
       id uuid primary key,
       user_id uuid not null references auth.users(id) on delete cascade,
       name text not null,
       goal_minutes_per_day integer not null,
       created_at bigint not null,
       updated_at bigint not null,
       is_active boolean not null default true,
       color_hex bigint
     );

     create table if not exists public.activity_logs (
       id uuid primary key,
       user_id uuid not null references auth.users(id) on delete cascade,
       activity_id uuid not null references public.activities(id) on delete restrict,
       date text not null,
       minutes integer not null,
       created_at bigint not null,
       updated_at bigint not null,
       unique (user_id, activity_id, date)
     );

     create table if not exists public.daily_ratings (
       user_id uuid not null references auth.users(id) on delete cascade,
       date text not null,
       rating integer not null check (rating between 1 and 5),
       updated_at bigint not null,
       primary key (user_id, date)
     );

     alter table public.activities enable row level security;
     alter table public.activity_logs enable row level security;
     alter table public.daily_ratings enable row level security;

     create policy "Users manage own activities"
       on public.activities for all
       using (auth.uid() = user_id)
       with check (auth.uid() = user_id);

     create policy "Users manage own activity_logs"
       on public.activity_logs for all
       using (auth.uid() = user_id)
       with check (auth.uid() = user_id);

     create policy "Users manage own daily_ratings"
       on public.daily_ratings for all
       using (auth.uid() = user_id)
       with check (auth.uid() = user_id);
     ```
   - In **Authentication → Sign In / Providers → Google**, enable Google Sign-In using your Google Web OAuth Client ID and Secret.
4. **Set up Google Cloud Console:**
   - Configure the OAuth consent screen and add your Gmail address(es) under **Test users**.
   - Create a **Web application** OAuth Client ID with redirect URI:
     `https://<YOUR-PROJECT-REF>.supabase.co/auth/v1/callback`
   - Create **Android** OAuth Client ID(s) for package `com.iim.productivity` with your **Debug** and/or **Release** keystore `SHA-1` fingerprint.
5. **Configure `app/build.gradle.kts`:**
   - Update the `buildConfigField` values for `SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `GOOGLE_WEB_CLIENT_ID` with your own project values.
6. **Build & Run:**
   - For testing: click **Run 'app'** (`▶`) on a physical Android device with a Google account signed in.
   - For a release APK: **Build → Generate Signed App Bundle / APK... → APK → release**.

---

## How to Use

1. **Sign In:** Launch the app and sign in with your Google account. You stay logged in across restarts and offline usage.
2. **Add an Activity:** On **Today**, tap **+ Add**, enter a name, daily goal (hours & minutes), and pick a color.
3. **Log Time:** Tap an activity card to log time spent for the day (or use the calendar icon to log a past date). The 24-hour pie chart updates immediately.
4. **Edit or Disable Activities:** Tap **Manage** next to **Activities** to edit details or disable an activity. Disabled activities move to **Disabled Activities** below and can be re-enabled anytime while keeping past logs intact.
5. **Track History:** Open **History**, select an activity chip, and switch between `1W`, `2W`, `4W`, and `8W` to inspect your trend line, total time, and daily average.
6. **Sync & Settings:** Sync runs automatically when changes are made or when the app opens online. Tap the sync icon in the top bar (or **Sync** in **Profile**) to sync manually. A red sync icon with `Offline` status in **Profile** indicates no connection—data stays safely saved locally and syncs once you're back online.
