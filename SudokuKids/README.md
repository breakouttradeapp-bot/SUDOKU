# 🧩 Sudoku Kids — Android Game

A production-ready, kid-friendly Sudoku game built with Kotlin + Jetpack Compose.
Monetized with AdMob, instrumented with Firebase, and ready for Google Play.

---

## 📁 Project Structure

```
SudokuKids/
├── app/
│   ├── src/main/
│   │   ├── kotlin/com/sudokukids/
│   │   │   ├── SudokuKidsApp.kt          ← Application class (AdMob + Firebase init)
│   │   │   ├── MainActivity.kt           ← Entry point
│   │   │   ├── ads/
│   │   │   │   ├── AdConstants.kt        ← ⚠️ Replace test IDs here before release
│   │   │   │   ├── AdManager.kt          ← Banner / Interstitial / Rewarded logic
│   │   │   │   └── BannerAdView.kt       ← Composable banner wrapper
│   │   │   ├── data/
│   │   │   │   ├── GameModels.kt         ← Data classes, enums, helpers
│   │   │   │   └── SettingsRepository.kt ← DataStore persistence
│   │   │   ├── domain/
│   │   │   │   └── SudokuGenerator.kt    ← Backtracking puzzle generator
│   │   │   ├── ui/
│   │   │   │   ├── navigation/
│   │   │   │   │   └── Navigation.kt     ← NavHost + routes
│   │   │   │   ├── screens/
│   │   │   │   │   ├── SplashScreen.kt
│   │   │   │   │   ├── HomeScreen.kt
│   │   │   │   │   ├── GameScreen.kt
│   │   │   │   │   ├── WinScreen.kt
│   │   │   │   │   └── SettingsScreen.kt
│   │   │   │   └── theme/
│   │   │   │       ├── Theme.kt          ← Kids color palette
│   │   │   │       └── Typography.kt
│   │   │   ├── utils/
│   │   │   │   └── SoundManager.kt       ← SoundPool + MediaPlayer
│   │   │   └── viewmodel/
│   │   │       └── GameViewModel.kt      ← All game logic + state
│   │   ├── res/
│   │   │   ├── drawable/                 ← App icons (vector)
│   │   │   ├── raw/                      ← Sound files (add your .mp3 files)
│   │   │   └── values/                   ← strings, styles
│   │   └── AndroidManifest.xml
│   ├── google-services.json              ← ⚠️ Replace with your real Firebase config
│   └── build.gradle.kts
└── gradle/
    └── libs.versions.toml                ← All dependency versions
```

---

## 🚀 Setup Instructions

### Step 1 — Android Studio
- Download Android Studio Hedgehog or newer
- Open this project folder

### Step 2 — Firebase Setup
1. Go to https://console.firebase.google.com
2. Create a new project named "SudokuKids"
3. Add an Android app with package name: `com.sudokukids.game`
4. Download `google-services.json`
5. Replace `app/google-services.json` with the real file
6. Enable Analytics and Crashlytics in Firebase console

### Step 3 — AdMob Setup
1. Go to https://admob.google.com
2. Create app "Sudoku Kids" (Android)
3. Create 3 ad units:
   - **Banner** → copy the Ad Unit ID
   - **Interstitial** → copy the Ad Unit ID
   - **Rewarded** → copy the Ad Unit ID
4. Open `app/src/main/kotlin/com/sudokukids/ads/AdConstants.kt`
5. Replace all test IDs with your real IDs:
   ```kotlin
   const val APP_ID = "ca-app-pub-XXXXXXXX~XXXXXXXXXX"
   const val BANNER_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
   const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
   const val REWARDED_AD_UNIT_ID = "ca-app-pub-XXXXXXXX/XXXXXXXXXX"
   ```
6. Also update `app/build.gradle.kts`:
   ```kotlin
   manifestPlaceholders["admobAppId"] = "ca-app-pub-XXXXXXXX~XXXXXXXXXX"
   ```

### Step 4 — Sound Files
Add real MP3 sound files to `app/src/main/res/raw/`:
- `sound_click.mp3` — short button tap (~0.1s)
- `sound_correct.mp3` — cheerful ding (~0.5s)
- `sound_wrong.mp3` — negative buzz (~0.5s)
- `sound_win.mp3` — celebration fanfare (~2s)
- `sound_hint.mp3` — sparkle/magic sound (~0.5s)
- `music_bg.mp3` — looping background music (~60s)

Free sources: freesound.org, zapsplat.com, mixkit.co

### Step 5 — App Icons
Replace the placeholder vector icons with proper raster PNGs:
- `mipmap-mdpi/ic_launcher.png` → 48×48
- `mipmap-hdpi/ic_launcher.png` → 72×72
- `mipmap-xhdpi/ic_launcher.png` → 96×96
- `mipmap-xxhdpi/ic_launcher.png` → 144×144
- `mipmap-xxxhdpi/ic_launcher.png` → 192×192

Use Android Studio's Image Asset Studio (right-click res → New → Image Asset)

### Step 6 — Build & Run
```bash
./gradlew assembleDebug     # Debug APK
./gradlew assembleRelease   # Release APK (needs signing config)
./gradlew bundleRelease     # AAB for Play Store
```

---

## 🏪 Google Play Store Release Checklist

- [ ] Replace all AdMob TEST IDs with real IDs
- [ ] Add real `google-services.json`
- [ ] Add sound files to `res/raw/`
- [ ] Create proper app icons
- [ ] Set up release signing in `build.gradle.kts`
- [ ] Test on physical device (especially ads)
- [ ] Screenshot all 5 screens
- [ ] Write store listing (title, description)
- [ ] Add Privacy Policy URL (required for ads)
- [ ] Set content rating (suitable for ages 3+)
- [ ] Build signed AAB: `./gradlew bundleRelease`
- [ ] Upload to Play Console

---

## 🔧 Key Customization Points

| File | What to Change |
|------|---------------|
| `AdConstants.kt` | AdMob IDs, frequency of interstitials, free hints count |
| `GameModels.kt` | Score formula, hint count defaults |
| `SudokuGenerator.kt` | Difficulty levels (% cells removed) |
| `Theme.kt` | Color palette |
| `res/raw/` | Sound files |

---

## 🎮 Game Features

- **3 grid sizes**: 4×4 (Easy), 6×6 (Medium), 9×9 (Hard)
- **Smart highlighting**: Same row, column, and box lit up
- **Instant validation**: Green for correct, red for wrong
- **3 free hints** per game + rewarded ad for more
- **Timer + score** with star rating on completion
- **Confetti win animation** 🎉
- **Mistake counter** — track your errors
- **Persistent settings**: Sound, music, dark mode
- **Best time tracking** per difficulty
- **Daily challenge card** (UI ready, logic to connect)

---

## 📊 AdMob Strategy

| Ad Type | When Shown | Goal |
|---------|-----------|------|
| Banner | Home + Game screen bottom | Passive revenue |
| Interstitial | Every 2nd game completion | Milestone monetization |
| Rewarded | User requests hint after free ones used | High eCPM + user value exchange |

---

## 📜 Privacy Policy Template

Required for AdMob. Host this at a URL and add to Play Store:

```
Sudoku Kids Privacy Policy

This app uses Google AdMob to display advertisements.
AdMob may collect device identifiers for ad personalization.

Data collected:
- Advertising ID (for ads)
- Crash reports (Firebase Crashlytics)
- Usage analytics (Firebase Analytics)

No personal information is collected or stored.
Children's privacy: This app is suitable for all ages.
For questions: your@email.com
```

---

## 🐛 Troubleshooting

**Ads not showing?**
- Ensure internet permission in Manifest ✓
- Check AdMob test IDs are correct
- Allow 1-2 hours for real IDs to activate after setup

**Firebase not working?**
- Verify `google-services.json` package name matches `applicationId`
- Enable services in Firebase console

**Build fails?**
- Run `./gradlew --refresh-dependencies`
- Check Java version: needs JDK 17+
