# Sante-Price Index

Sante-Price Index is an Android app for local market vendors, vegetable sellers, and micro-entrepreneurs. It calculates smart selling prices using wholesale cost, transport, labor, fees, desired margin, cached market prices, and AI-generated guidance.

## Tech Stack

- Kotlin
- Jetpack Compose and Material 3
- MVVM architecture
- Navigation Compose
- Firebase Authentication
- Firebase Firestore
- Retrofit
- Coroutines
- Room Database for offline cache
- Android Text-to-Speech
- Generative AI integration through Gemini-compatible API client

## Project Structure

```text
app/src/main/java/com/sante/priceindex
+-- MainActivity.kt
+-- SantePriceApplication.kt
+-- ai
+-- data
|   +-- local
|   +-- model
|   +-- remote
|   +-- repository
+-- navigation
+-- tts
+-- ui
|   +-- auth
|   +-- calculator
|   +-- dashboard
|   +-- digitalboard
|   +-- onboarding
|   +-- settings
|   +-- trend
|   +-- theme
+-- viewmodel
```

## Firebase Setup

1. Create a Firebase project.
2. Add an Android app with package name `com.sante.priceindex`.
3. Download `google-services.json`.
4. Replace `app/google-services.json` with your downloaded file.
5. Enable Email/Password authentication in Firebase Authentication.
6. Enable Anonymous authentication if you want Guest Login.
7. Create Firestore collections:
   - `users`
   - `market_prices`
   - `calculations`
8. Publish the included `firestore.rules` file from Firebase Console or Firebase CLI.

The app stores vendor profiles at `users/{uid}` with `uid`, `name`, `email`, `businessName`, `isGuest`, `createdAt`, `updatedAt`, and `lastLoginAt`. Saved calculator results are written under `users/{uid}/calculations`.

## AI Setup

Add your Gemini API key to `local.properties`:

```properties
GEMINI_API_KEY=your_api_key_here
```

The app falls back to vendor-friendly dummy insights when the key is not configured.

The calculator uses Generative AI to produce structured pricing recommendations with:

- suggested total selling price
- suggested price per unit
- optimized profit percentage
- expected profit
- demand prediction
- market insight
- profit optimization tip
- a vendor action plan

If Gemini is unavailable or returns invalid JSON, the app uses local fallback logic based on cost, desired margin, market trend, and demand.

## API Setup

`MarketApiService` is configured with `https://example.com/` as a placeholder. Replace it with a real mandi/market data API endpoint and adjust the response model if needed.

## Run

Open this folder in Android Studio and sync Gradle. The included Firebase JSON is a placeholder for project structure only; replace it before production builds.

## Features Included

- Login, signup, forgot password, and guest login flows
- Firestore user profile creation
- Dashboard with animated cards, market prices, trends, profit insight, and AI suggestions
- Product price calculator with total cost, suggested selling price, margin, and per-unit result
- AI recommendations for price, demand, profitable products, and financial tips
- Market trend chart with search and filter controls
- Full-screen digital price board with auto-refresh-style UI and TTS announcements
- Offline Room cache for market prices and saved calculations
- Settings for dark mode, language, currency, profile, and notification preferences
- Loading, error, and empty-state composables
