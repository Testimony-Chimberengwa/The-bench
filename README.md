# The Bench

The Bench is an Android wellness and support app for university students in Zimbabwe. It combines anonymous peer storytelling, an AI companion, campus navigation, volunteer handoff, and moderation tools into one Compose-based mobile experience.

It is designed around a simple idea: give students a calm place to check in, talk safely, find support, and get connected to a real person when needed.

## What The App Does

The app ships with five student-facing tabs and two operator surfaces:

1. Home for a mood check-in, breathing/toolbox style support, and a quick entry point into the rest of the app.
2. Talk for anonymous AI chat or handoff to a human volunteer.
3. Stories for approved student testimonials and advice posts.
4. Find for a discreet campus support navigator.
5. Profile for account-style settings, privacy controls, theme toggles, and admin entry.
6. Admin for moderation of stories, advice posts, volunteers, and applications.
7. Volunteer console for live student conversations, availability toggles, and audio/video call support.

## Architecture

The app follows a layered structure:

- UI layer: Jetpack Compose screens under `app/src/main/java/com/example/ui`.
- State layer: `MainViewModel` holds app state, navigation, AI messaging, call state, and syncing logic.
- Data layer: Room, SharedPreferences, and Retrofit service clients live under `app/src/main/java/com/example/data`.
- Local persistence: Room stores testimonials, advice posts, volunteers, applications, chat sessions, and chat messages.
- Remote integrations: OpenRouter powers AI chat, Supabase handles optional remote sync, and Daily powers private calls when configured.

```mermaid
flowchart TB
	A[MainActivity] --> B[MainViewModel]
	B --> C[MainAppContainer]
	C --> H[Home]
	C --> T[Talk]
	C --> S[Stories]
	C --> F[Find]
	C --> P[Profile]

	B --> L[LocalPreferences]
	B --> R[Room Database]
	B --> O[OpenRouter API]
	B --> U[Supabase API]
	B --> D[Daily API or Jitsi fallback]

	T --> O
	T --> R
	S --> R
	F --> R
	P --> L
```

### Runtime Flow

1. `MainActivity` starts the Compose UI and loads `MainViewModel`.
2. `MainAppContainer` decides whether to show onboarding, the main tab layout, the admin dashboard, or the volunteer console.
3. On first launch, onboarding collects a username and stores preferences locally.
4. The Home tab reads mood and preference state from `LocalPreferences` and Room-backed data from the repository.
5. The Talk tab sends messages to OpenRouter with a safety-first system prompt, crisis keyword interception, and short chat history persistence.
6. If the AI or the student requests a human, the flow moves into volunteer selection and a chat session is created locally and optionally synced to Supabase.
7. Calls are created with Daily when configured, otherwise the app falls back to a Jitsi Meet room URL.
8. The Stories and Admin surfaces use Room-backed content seeded with Zimbabwe-focused sample data on first run.

## Feature Highlights

### Home

- Daily mood check-in with five emoji states.
- Friendly entry screen and a clearly visible crisis support banner.
- Quick actions into AI chat, human support, stories, and campus navigation.
- Offline awareness so the app can still guide users when the network is down.

### Talk

- Anonymous AI companion named Ruva.
- Crisis phrase detection before any model call is made.
- Optional handoff to a human volunteer when the conversation needs escalation.
- Voice and video call support, chat history, and lightweight session persistence.

### Stories

- Student testimonials shown separately from advice posts.
- Reactions, expansion cards, and sharing flow for anonymous submissions.
- Moderation queue for pending testimonials.

### Find

- Discreet support navigator with campus-oriented locations.
- Map-style and step-by-step directions for clinics, counseling, testing, contraceptives, ARV pickup, and crisis support.
- A cover-shield mode for privacy-sensitive situations.

### Profile

- Username management.
- Dark mode toggle.
- Voice input and voice output toggles.
- App reset and admin entry point.

### Admin and Volunteer Console

- Admin dashboard for testimonial moderation, advice post management, volunteer management, and application handling.
- Volunteer dashboard for availability status, student sessions, and chat/call handling.

## Tech Stack

- Kotlin
- Jetpack Compose Material 3
- AndroidX Navigation Compose
- Room
- Retrofit + Moshi
- Kotlin Coroutines and Flow
- KSP
- OpenRouter API
- Supabase REST API
- Daily API with Jitsi fallback

## Environment Variables

Create a `.env` file in the project root using `.env.example` as the template.

Required or supported keys:

- `GEMINI_API_KEY` for AI Studio runtime injection and generated build config support.
- `OPENROUTER_API_KEY` for AI chat requests.
- `OPENROUTER_BASE_URL` for the chat endpoint base URL.
- `OPENROUTER_MODEL` for the model name used by Ruva.
- `SUPABASE_URL` for volunteer and content sync.
- `SUPABASE_ANON_KEY` for Supabase REST access.
- `DAILY_API_KEY` for creating private call rooms.

Optional release signing keys used by the Gradle signing config:

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_PASSWORD`

## Run Locally

Prerequisite: Android Studio with a compatible Android SDK installed.

1. Open Android Studio.
2. Select Open and choose the cloned repository folder.
3. Let Android Studio sync Gradle and download dependencies.
4. Copy `.env.example` to `.env` and fill in the keys you want to use.
5. If you are only running a local debug build, you can keep the default debug signing setup or adjust it to match your machine.
6. Run the `app` module on an emulator or physical device.

## Build and Runtime Notes

- The app seeds local Room tables with Zimbabwe-focused starter data on first run.
- If Supabase credentials are missing, the app falls back to local storage for the volunteer list and chat data.
- If Daily is not configured, the app falls back to a Jitsi Meet room URL for calls.
- Chat history and user preferences are stored locally on the device.
- The crisis banner and crisis keyword filter are part of the safety flow and should stay visible and active.

## Project Structure

```text
app/src/main/java/com/example/
	data/      -> Room, preferences, OpenRouter, Supabase, Daily
	ui/        -> Compose screens and navigation containers
	ui/theme/  -> Colors, typography, and theme wrappers
```

Key files worth reading first:

- `app/src/main/java/com/example/ui/MainActivity.kt`
- `app/src/main/java/com/example/ui/MainAppContainer.kt`
- `app/src/main/java/com/example/ui/MainViewModel.kt`
- `app/src/main/java/com/example/data/AppDatabase.kt`
- `app/src/main/java/com/example/data/Repository.kt`
- `app/src/main/java/com/example/data/OpenRouterService.kt`
- `app/src/main/java/com/example/data/SupabaseService.kt`
- `app/src/main/java/com/example/data/DailyService.kt`

## Why This Repo Feels Different

The Bench is not just a chat app. It is a student wellness workflow:

- first it checks in on mood,
- then it offers self-help tools,
- then it opens a safe AI conversation,
- then it escalates to a human when needed,
- and finally it gives the student practical ways to find help on or near campus.

That end-to-end workflow is the real product.

## Notes For Contributors

- Keep the crisis and privacy language aligned across UI, prompts, and support flows.
- Treat local persistence as the offline baseline, not a fallback of last resort.
- When adding a new screen, check whether it belongs in the main tab flow, the admin surface, or the volunteer surface.
- When touching AI behavior, verify both the safety prompt and the handoff path.

## AI Studio

This project originated from Google AI Studio export metadata and still supports that workflow. The current README is focused on the actual Android app in this repository rather than the generic export scaffold.
