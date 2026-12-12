# Productivity App — Project Specification

## Purpose
A simple personal Android productivity app to track the major activities done during each day, the time spent on them, and a daily 1–5 rating.

The app is for personal use only. It will be built as an APK and installed directly on an Android phone; it will not be published to the Play Store.

## Core requirements
- Android only.
- Keep the app and code as simple as possible.
- Total cost should be ₹0.
- Use modern/fast technologies where they genuinely simplify the project.
- Google login.
- Once logged in, keep the user logged in. Do not automatically log out.
- User can explicitly log out from Profile.
- Work offline.
- Save data locally first.
- Sync data to the cloud when internet is available.
- Data must be recoverable after reinstalling the app by logging into the same Google account.
- No notifications in V1.

## Technology decisions
- IDE: Android Studio.
- Language: Kotlin.
- UI: Jetpack Compose.
- Architecture: simple MVVM.
- Local database: Room/SQLite.
- Cloud/backend: Supabase free plan.
- Authentication: Google login through Supabase.
- No custom backend.
- No Rust/Go in V1 unless a real need appears.
- No unnecessary technologies, libraries, services, or architecture.

## Main navigation
Exactly three main tabs:
1. Today
2. History
3. Profile

## Today screen
Keep it clean.

Show:
- A 24-hour pie chart for today.
- Total time logged.
- All active activities listed below the chart.
- User can select an activity and enter the amount of time spent on it.
- Daily rating from 1 to 5.

### 24-hour pie chart
The chart must always represent the complete 24 hours of the day.

Example:
- Work: 8h
- Gym: 1h
- Learning: 2h
- Entertainment: 2h
- Unlogged: 11h
- Total: 24h

The remaining time after subtracting all logged activity time is shown as `Unlogged` in the pie chart.

## Activities
Activities have:
- Name.
- Daily time goal.

Activities support CRUD:
- Create.
- Read/list.
- Update.
- Delete/deactivate.

Historical records should not disappear just because an activity is no longer active. Prefer deactivation/soft deletion for activities that have historical logs.

## Activity logging
Each daily log records:
- Activity.
- Date.
- Time spent in minutes.
- Created/updated information as needed for sync.

Logging should be quick and simple.

## Daily rating
Each date can have a rating from 1 to 5.

## History screen
Show activity history using line graphs.

Controls:
- 1 week.
- 2 weeks.
- 4 weeks.
- 8 weeks.

Prefer selecting one activity at a time for the graph to keep the screen clean.

For the selected activity show:
- Line graph.
- Average time per day.
- Total time for the selected period.
- Daily goal where useful.

## Profile screen
Show:
- Google profile/name.
- Google email.
- Sync status if useful.
- Logout.

No unnecessary profile functionality.

## Notifications
Not part of V1. The previously discussed reminders and quotes are intentionally postponed.

## Suggested data model
Keep the database small, approximately:
- users/profile/auth handled by Supabase as appropriate.
- activities.
- activity_logs.
- daily_ratings.
- quotes are NOT required for V1 because notifications/quotes are postponed.

Activity:
- id
- name
- goal_minutes_per_day
- created_at
- is_active

ActivityLog:
- id
- activity_id
- date
- minutes
- created_at
- updated_at

DailyRating:
- date
- rating (1–5)

Sync-related fields may be added only when needed.

## Offline-first behavior
The app should work without internet.

Normal flow:
Android App → Room/local database first.

When internet is available:
Room/local data ↔ Supabase cloud database.

The app should not require internet just to record daily activity.

## Authentication and recovery
Google account is used for identity/authentication.

The productivity data itself is stored in the Supabase database associated with the authenticated user.

Login flow:
- First launch → Google login.
- After successful login → stay logged in.
- Later launches → open the app directly without asking the user to log in again.
- Explicit logout is available from Profile.

## APK
The project must build a release APK that can be installed directly on an Android device without Play Store publication.

## Development approach
Build incrementally and verify each part before moving on.

The assistant should provide complete step-by-step instructions for each prompt, not only one step at a time. Instructions must say:
- What to click.
- Which file/folder to open.
- What to add/change.
- Where to add it.
- What to run.
- What result to expect.

Do not add features that were not requested.
