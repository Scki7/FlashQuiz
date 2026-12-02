<div align="center">
#  FlashQuiz
 
**Android app for studying with flashcards and quizzes**
 
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-2.8-3DDC84?logo=android&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
 
</div>
---
 
##  About
 
FlashQuiz lets you create decks of flashcards (e.g. *"Kotlin basics"*, *"English words"*), add cards to them,
study in **Flashcards** or **Learn** mode and take a **Quiz** with score counting.
 
Decks are stored locally, can be **imported from an online trivia API** and **exported to / imported from JSON files**.
 
---
 
##  Features
 
| Feature | Description |
|---|---|
| **Decks and cards** | Create, edit and delete decks and flashcards. Each card has a question, a correct answer and wrong answer options |
| **Flashcards mode** | Flip through cards with a progress indicator and a finish action |
| **Learn mode** | Practice cards; at the end see correct answers and wrong attempts |
| **Quiz mode** | One question at a time, score counting, result screen with *Try again* and *Back to decks* |
| **Import from internet** | Load questions from the Open Trivia Database and save them as a deck. States: Loading, Success, Error, Empty, Retry |
| **Export / import JSON** | Save a deck to a file and load it back with the system file picker. The file is validated before saving |
| **Settings** | Light / dark theme switch, saved between launches |
| **Local storage** | All data stays after the app is closed |
 
Trivia categories: *Computers, General knowledge, Science & Nature, Geography*.
 
---
 
##  Advanced Android feature: File Storage (Requirement 10, Option C)
 
| Action | Where | How |
|---|---|---|
| **Export** | Deck screen → **Export deck** | `CreateDocument("application/json")` |
| **Import** | Deck list → **Import from file** | `OpenDocument` |
 
- File reading and writing is done in `FileStorageRepository` on `Dispatchers.IO`.
- The imported JSON is validated: deck name, cards list, question, answer and wrong answers.
- An invalid file shows an error message instead of crashing the app.
Example file:
 
```json
{
  "name": "Test deck",
  "cards": [
    { "question": "2 + 2?", "answer": "4", "wrongAnswers": ["3", "5", "22"] }
  ]
}
```
 
---
 
## Technologies
 
| Area | Technology |
|---|---|
| Language and UI | Kotlin, Jetpack Compose, Material Design 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Navigation | Navigation Compose (arguments `deckId`, `score`, `total`) |
| Local database | Room |
| Settings | DataStore Preferences |
| Network | Retrofit, Gson, OkHttp logging interceptor (Open Trivia DB API) |
| Async | Kotlin Coroutines and Flow |
| Files | Android Storage Access Framework |
| Build | Gradle, KSP |
 
---
 
## Architecture
 
Data flow:
 
```
UI (Compose)  →  ViewModel (StateFlow)  →  Repository  →  Room / Retrofit / File storage
```
 
Project structure:
 
```
app/src/main/java/com/example/flashquiz
├── data
│   ├── local         Room (entities, DAOs, database, converters), ThemePreferences (DataStore)
│   ├── remote        TriviaApi, RetrofitClient, DTOs
│   ├── repository    FlashQuizRepository, TriviaRepository, FileStorageRepository
│   └── model         Deck, Flashcard, UI states, DeckFile, CardFile
├── viewmodel         FlashQuizViewModel, ImportViewModel, FlashQuizViewModelFactory
├── navigation        Screen, AppNavGraph
└── ui
    ├── screens       DeckList, DeckDetail, AddCard, Flashcard, Learn, Quiz, Result, Import, Settings
    ├── components    DeckCard
    └── theme         Color, Theme, Type
```
 
---
 

 
##  How to run
 
1. Clone the repository:
```bash
git clone https://github.com/Scki7/FlashQuiz.git
```
2. Open the project in Android Studio.
3. Install Android SDK 37 in the SDK Manager.
4. Run the app on an emulator or a device (Android 7.0 / API 24 or newer).
Internet access is needed only for **Import from internet**.
 
---
 
##  Team and contributions
 
| Member | Contribution |
|---|---|
| **Yerassyl Taubayev** | Project setup, data models, ViewModel, state, navigation |
| | External API: Retrofit and Gson setup, DTOs and mapper to `Flashcard`, `TriviaRepository` with error handling |
| | `ImportViewModel`, `ImportScreen` (Loading / Success / Error / Empty / Retry), saving imported questions as a deck, Import route in navigation |
| **Aibergen Tolepbergen** | UI screens, reusable composables, theme |
| | Room: entities, DAOs, database, repository, connection to the ViewModel, edit and delete for decks and cards |
| | DataStore for theme preferences, settings screen, light and dark color schemes |
| | Learn and Flashcards screens (progress, restart, finish actions) |
| | File Storage feature: `DeckFile` / `CardFile`, `FileStorageRepository`, import and export in the ViewModel and UI, JSON validation |
 
