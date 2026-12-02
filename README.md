# QuantIQ — AI-Powered Quantitative Reasoning Game

> **Tagline:** *"Train Your Brain. Challenge Your Limits."*

QuantIQ is an interactive native Android quantitative reasoning and mental-math training game built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase (Firestore, Google Sign-In, App Check)**, and **Gemini AI via Firebase AI Logic**.

---

## 1. Where AI Is Used (Gemini Integration)

QuantIQ uses **Firebase AI Logic** (`com.google.firebase.ai.ai`, model **`gemini-3.8-flash`**) protected by **Firebase App Check** (`configureAppCheck(this, intent)` in `MainActivity.kt` before UI setup). All AI calls live in `app/src/main/java/com/example/firebase/AiTutorRepository.kt` and are surfaced in the following places:

1. **Streaming AI Math Tutor Chat (`AiTutorScreen.kt`, `AiTutorViewModel.kt`)**
   - Uses `chatModel.startChat(...)` + `sendMessageStream(...)` to stream step-by-step explanations in real time.
   - Configured with a teacher system prompt so Gemini explains solutions simply, teaches formulas, and gives hints without immediately spoiling the answer.
   - Supports direct quick-action chips: **Analyze Mistakes**, **Generate Practice Q**, **Key Formulas**, and **Hint Challenge**.

2. **In-Game & Post-Game Mistake Explanations (`GameplayOverlayScreen.kt`, `AiTutorViewModel.kt`)**
   - When a student answers a question incorrectly (or finishes a session with missed questions), tapping **AI Tutor** / **Review Missed Question with AI Tutor** sends the exact question prompt, the student's chosen answer, and the correct answer to Gemini for a tailored step-by-step breakdown and mental shortcut.
   - Recent missed questions saved in Firestore (`/users/{uid}/mistakes`) also appear as one-tap explainable chips inside the **AI Tutor** tab.

3. **Recurring Mistake Pattern Diagnostics (`AiTutorViewModel.diagnoseRecurringMistakes`)**
   - Combines the student's per-topic accuracy/difficulty stats and recent mistake history to identify recurring mathematical error patterns and recommend targeted practice topics.

4. **Structured JSON Practice Question Generation (`AiTutorRepository.generateVerifiedQuestion`)**
   - Uses `generationConfig { responseMimeType = "application/json"; responseSchema = questionSchema }` (`Schema.obj(...)`) so Gemini returns strongly typed JSON containing `question`, `topic`, `difficulty`, `options` (4 items), `correct_answer`, `explanation`, `hint`, and `solution_steps`.
   - Every generated question runs through `parseAndVerifyQuestion(...)` to validate:
     - Non-empty prompt (8+ characters)
     - Exactly 4 distinct non-empty options
     - Exact match between `correct_answer` and one of the 4 options
     - Non-empty explanation & step-by-step solution
   - Used in two places:
     - **Play Mode Setup (`GameplayOverlayScreen.kt`)**: Optional **"Include Gemini AI Question"** toggle before starting a round.
     - **AI Tutor Interactive Practice Cards (`AiTutorScreen.kt`)**: Generates an interactive multiple-choice card directly inside the chat with hint toggle and step-by-step solution reveal.
   - **Graceful Fallback**: If Gemini is unreachable or fails verification, QuantIQ transparently falls back to its built-in curated question bank (`QuestionRepository`) without crashing or blocking gameplay.

5. **Personalized AI Brain Profile Recommendation (`ProgressScreen.kt`, `QuantIQViewModel.kt`)**
   - Calls `AiTutorRepository.generateAdaptiveRecommendation(...)` using live Firestore `topic_stats` and `mistakes` to display a 3-sentence personalized coaching tip and one-tap **Recommended Next** game launch.

---

## 2. Features & Game Modes Implemented

### Home Dashboard & Adaptive Navigation (`HomeScreen.kt`, `MainActivity.kt`)
- **5-Tab Navigation**: `Home`, `Play`, `AI Tutor`, `Progress`, `Profile` (uses `NavigationBar` on phones and automatically switches to `NavigationRail` on screens `>= 640dp`).
- **Home Overview**: QuantIQ branding, student avatar & level badge, animated XP progress bar, Coins, Daily Streak, Overall Accuracy, **Daily Brain Challenge** (6-mode mixed gauntlet with +60 bonus XP), **Continue Playing**, **AI Tutor** shortcut, horizontal Game Modes carousel, **Weekly Performance** trend chart, and **Recent Achievements**.

### Six Interactive Game Modes (`PlayModesScreen.kt`, `data/*Bank.kt`)
All modes follow a consistent 10-step gameplay loop (`GameplayOverlayScreen.kt`): Instructions & Difficulty Selection → Question Prompt (with optional chart/mission banner) → 4 Multiple-Choice Options → Countdown Timer → Selection & Scoring → Correct/Incorrect Feedback → Explanation → Next Question → 8-Metric Results Screen → Retry / Dashboard / AI Review.

| Mode | Focus | Curated & Dynamic Content |
| :--- | :--- | :--- |
| **Number Sequence** | Arithmetic, geometric, square/cube, alternating & Fibonacci-like progressions | 32 curated questions across 4 difficulty tiers (`SequenceAndSpeedBank.kt`) |
| **Speed Mathematics** | Rapid mental arithmetic, fractions, percentages & square roots | 32 curated + infinite algorithmic session generation (`SequenceAndSpeedBank.kt` & `QuestionRepository.kt`) |
| **Logical Reasoning** | Number relationships, operator puzzles, syllogisms & quantitative equations | 30 curated questions (`LogicAndRatioBank.kt`) |
| **Percentage & Ratio Master** | Profit/loss, discounts, proportions, averages, simple & compound interest | 30 curated practical scenario questions (`LogicAndRatioBank.kt`) |
| **Data Interpretation** | Interactive Canvas **Bar Charts**, **Pie/Donut Charts**, **Line Graphs**, and **Data Tables** | 20 interactive chart-backed questions (`DataAndMissionsBank.kt`, `QuantIQComponents.kt`) |
| **Real-Life Math Missions** | Travel time, speed/distance, discount comparisons, budgets, ages & work/time | 20 mission-styled problems with reward tags (`DataAndMissionsBank.kt`) |

- **Non-Repeating Session Selection**: `QuestionRepository` tracks recently served question IDs in memory so consecutive sessions avoid repeats.

### Adaptive Learning Engine & Gamification (`AdaptiveEngine.kt`, `GameModels.kt`)
- **Dynamic Difficulty Scaling**: Tracks per-topic consecutive correct/wrong streaks and session speed/accuracy across 7 `BrainTopic` domains (`BEGINNER` → `INTERMEDIATE` → `ADVANCED` → `EXPERT`).
- **Performance-Weighted Rewards**: Points scale with difficulty multiplier, response speed, and streak bonus; XP and Coins scale with accuracy tier.
- **8 Player Ranks**: `Brain Starter` (Lv.1) up to `Grandmaster Tactician` (Lv.8).
- **9 Unlockable Achievements**: `First Spark`, `Flawless Mind`, `Lightning Reflex`, `3-Day Momentum`, `Unstoppable Week`, `Daily Conqueror`, `Logic Architect`, `Seasoned Strategist`, and `Quantum Club`.

### Progress, AI Brain Profile & Leaderboard (`ProgressScreen.kt`)
- **AI Brain Profile Tab**: Strongest & Focus Next topic highlights, Gemini AI recommendation card, **Accuracy Improvement Over Recent Sessions** line graph (plotted from real recorded sessions), and 7-topic mastery progress bars.
- **Live Leaderboard Tab**: Real-time top-25 ranking synced via Firestore `/leaderboard`.

### Profile & Settings (`ProfileScreen.kt`, `PreferencesRepository.kt`)
- Edit username and choose from 6 themed avatars (`Cosmic Owl`, `Cyber Fox`, `Quantum Bot`, `Nebula Sage`, `Matrix Knight`, `Star Scholar`).
- View personal best scores per mode and full achievement showcase.
- Toggle **Sound Effects** (`SoundEffectsPlayer.kt`), **Daily Practice Reminders**, and **Theme Appearance** (`Dark`, `Light`, `System`) persisted locally via Jetpack DataStore.
- **Reset All Progress** (clears XP, coins, stats, sessions, mistakes, and achievements while keeping account identity) and **Sign Out**.

---

## 3. UI & Visual Design System

- **Theme Architecture (`ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/components/QuantIQComponents.kt`)**:
  - Uses a semantic `QuantIQPalette` (`MaterialTheme.quantColors`) alongside Material 3 `ColorScheme` and explicit `LocalContentColor` propagation so all text, icons, chips, inputs, buttons, and charts remain high-contrast and legible in both **Dark Mode** (Deep Space Navy `#070C1F` / `#120B2E` with Electric Cyan `#22D3EE` & Violet `#A78BFA`) and **Light Mode** (Soft Sky `#F4F7FF` with crisp `#FFFFFF` cards and deep `#0284C7` / `#6D28D9` / `#047857` / `#B45309` accents).
  - **Bundled Local Typography (`res/font/`, `ui/theme/Type.kt`)**: `Space Grotesk` (display/headings), `Plus Jakarta Sans` (body/UI), and `JetBrains Mono` (timers, scores, numbers).
  - **Custom Adaptive Launcher Icon & Art Assets (`res/drawable/`, `res/mipmap-*/`)**: Custom QuantIQ launcher icon, cosmic hero banner (`img_quantiq_hero.jpg`), and AI Tutor avatar (`img_ai_tutor_avatar.jpg`).

---

## 4. Backend & Security Architecture

- **Firebase Project**: `gen-lang-client-0170597450`
- **Firestore Database ID**: `ai-studio-android-quantiq-2355260f-fca2-4fee-a025-e23d6c743b19` (configured in `app/src/main/res/values/firebase_applet_config.xml` and accessed via `FirebaseFirestore.getInstance(dbId)`)
- **Authentication (`AuthHelper.kt`, `AuthScreen.kt`)**: Google Sign-In exclusively using Jetpack `CredentialManager` (`GetSignInWithGoogleOption` + `GetGoogleIdOption` auto sign-in).
- **Firestore Collections (`firebase-blueprint.json`, `firestore.rules`, `QuantIQRepository.kt`)**:
  - `/users/{userId}`: Player profile, XP, coins, streak, weekly trend, best scores, unlocked achievements.
  - `/users/{userId}/topic_stats/{topicId}`: Adaptive difficulty & accuracy per topic.
  - `/users/{userId}/sessions/{sessionId}`: Completed round history.
  - `/users/{userId}/mistakes/{mistakeId}`: Incorrect attempts used by AI Tutor diagnostics.
  - `/leaderboard/{userId}`: Non-PII public rankings readable by signed-in users (`xp >= 0` query) and writable only by the owner.
- **Zero-Trust Security Rules (`firestore.rules`)**: Enforces owner-only access, field allow-lists, type/range checks, and cross-user isolation.

---

## 5. Project Structure & Key Files

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # App Check init, auth gate, NavigationBar/Rail & Scaffold
├── model/
│   ├── GameModels.kt                # GameMode, BrainTopic, ChartSpec, Question, Achievements, Levels
│   └── FirestoreModels.kt           # UserProfile, TopicStat, GameSessionRecord, MistakeRecord, LeaderboardEntry
├── data/
│   ├── SequenceAndSpeedBank.kt      # Curated Mode A & Mode B question banks (64 questions)
│   ├── LogicAndRatioBank.kt         # Curated Mode C & Mode D question banks (60 questions)
│   ├── DataAndMissionsBank.kt       # Curated Mode E (chart specs) & Mode F questions (40 questions)
│   ├── QuestionRepository.kt        # Non-repeating selection + dynamic Speed Math generator
│   ├── AdaptiveEngine.kt            # Difficulty scaling, scoring, XP/coins, streak & achievement engine
│   ├── PreferencesRepository.kt     # DataStore user settings (sound, notifications, theme)
│   └── SoundEffectsPlayer.kt        # Tactile audio cues during gameplay
├── firebase/
│   ├── AppCheckHelper.kt            # Firebase App Check provider setup
│   ├── AuthHelper.kt                # Credential Manager Google Sign-In & Sign-Out
│   ├── AiTutorRepository.kt         # Gemini streaming chat, adaptive coach & verified JSON generator
│   ├── QuantIQRepository.kt         # Firestore streams & transactional writes
│   └── FirestoreErrorHandler.kt     # Structured Firestore error reporting
├── viewmodel/
│   ├── QuantIQViewModel.kt          # Game loop timer, scoring, Firestore sync, AI recommendation state
│   └── AiTutorViewModel.kt          # Streaming chat state, mistake diagnostics, practice cards
└── ui/
    ├── theme/                       # Color.kt, Type.kt, Theme.kt (QuantIQPalette + M3 color schemes)
    ├── components/                  # QuantIQComponents.kt (GlassCard, charts, XP bar, avatar badges)
    └── screens/                     # AuthScreen, HomeScreen, PlayModesScreen, GameplayOverlayScreen,
                                     # AiTutorScreen, ProgressScreen, ProfileScreen
```

---

## 6. Verification & Tests

- **Firestore Security Rules (`firestore.test.js`)**: Verified against the local Firestore emulator (`4/4` tests passing for unauthenticated denial, profile create/update & cross-user isolation, subcollection validation, and leaderboard query/write rules) and deployed via `DeployRules`.
- **Unit Tests (`app/src/test/java/com/example/QuantIQEngineTest.kt`)**: Verifies adaptive difficulty step-up/step-down, question bank completeness across all 6 modes and 4 difficulty levels, non-repeating session generation, speed-weighted scoring, and achievement/XP progression.
- **Build Verification**: Run `gradle :app:testDebugUnitTest --tests "com.example.QuantIQEngineTest" --tests "com.example.ExampleUnitTest"` and `gradle :app:assembleDebug`.
