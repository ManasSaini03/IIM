# User Instructions — How To Guide This Project

## Explicit user requirements
1. Keep it simple.
2. Use new/fast technologies such as Rust/Go if possible, but do not force them where they add complexity.
3. Android only.
4. App is personal-use only.
5. Build an APK and install it directly on the phone.
6. Google/Gmail login should allow data recovery and synchronization.
7. App should work offline.
8. Total cost must be ₹0.
9. Once logged in, do not automatically log the user out.
10. Notifications are skipped for the first version.
11. The 24-hour pie chart must show all logged time plus the remaining time as `Unlogged`.
12. Keep both coding and app usage as simple as possible.
13. Do not add extra features just because they might be useful.
14. Do not add unnecessary architecture, services, libraries, technologies, or complexity.
15. The user has created a GitHub repository and cloned it into Android Studio.
16. For every prompt during development, provide the full set of relevant steps for that task—not just a single step.
17. Every development response should clearly explain what to do and where to do it so the user can follow it in Android Studio.
18. When Google Cloud setup is needed, explain it step-by-step.
19. When Supabase setup is needed, explain it step-by-step.
20. Avoid wasting tokens on irrelevant information.
21. Do not add extra content above or below the requested instructions when the user asks for only the required information.

## Current technology decisions
- Android Studio.
- Kotlin.
- Jetpack Compose.
- Simple MVVM.
- Room/SQLite for local storage.
- Supabase for cloud database/sync.
- Google authentication through Supabase.
- No custom backend.
- Rust/Go are not required for V1.
