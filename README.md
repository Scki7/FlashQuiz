FlashQuiz

FlashQuiz is an Android app for studying with flashcards and quizzes, built with Kotlin and Jetpack Compose. Users create decks of flashcards (e.g. "Kotlin basics", "English words"), add cards to them, study them in flashcard or learn mode, and take a quiz with score counting. Decks are stored locally, can be imported from an online trivia API, and can be exported to / imported from JSON files.

Main features
Create, edit and delete decks and flashcards
Each card has a question, a correct answer and wrong answer options
Flashcards mode – flip through cards with progress and a finish action
Learn mode – practice cards and see correct answers and wrong attempts at the end
Quiz mode – one question at a time, score counting, result screen with "Try again" and "Back to decks"
Import from internet – load questions from the Open Trivia Database (categories: Computers, General knowledge, Science & Nature, Geography) and save them as a deck; Loading / Success / Error / Empty states with Retry
Export / import deck as a JSON file – save a deck to a file with the system file picker and load it back (the imported file is validated before it is saved)
Settings – light / dark theme switch, saved between launches
Data is stored locally and stays after the app is closed
Advanced Android feature (Requirement 10, Option C – File Storage)

Decks can be exported to a .json file (CreateDocument) from the deck screen ("Export deck") and imported from a .json file (OpenDocument) from the deck list ("Import from file"). File reading and writing is done in FileStorageRepository on Dispatchers.IO. The imported JSON is validated (deck name, cards list, question, answer, wrong answers); invalid files show an error message instead of crashing the app.


Technologies
Kotlin, Jetpack Compose, Material Design 3
MVVM architecture (ViewModel + StateFlow)
Navigation Compose (screens with arguments deckId, score, total)
Room (local database: decks and flashcards)
DataStore Preferences (theme setting)
Retrofit + Gson + OkHttp logging interceptor (Open Trivia DB API)
Kotlin Coroutines and Flow
Android Storage Access Framework (file import / export)
KSP
Architecture
app/src/main/java/com/example/flashquiz
├── data
│   ├── local        Room: DeckEntity, FlashcardEntity, DAOs, database, converters; DataStore: ThemePreferences
│   ├── remote       Retrofit: TriviaApi, RetrofitClient, DTOs
│   ├── repository   FlashQuizRepository (Room), TriviaRepository (API), FileStorageRepository (files)
│   └── model        Domain models and UI states (Deck, Flashcard, QuizUiState, ImportUiState, DeckFile, ...)
├── viewmodel        FlashQuizViewModel, ImportViewModel, FlashQuizViewModelFactory
├── navigation       Screen routes, AppNavGraph
└── ui
    ├── screens      DeckList, DeckDetail, AddCard, Flashcard, Learn, Quiz, Result, Import, Settings
    ├── components   Reusable composables (DeckCard)
    └── theme        Material theme, light and dark color schemes

Data flow: UI (Compose) → ViewModel (StateFlow) → Repository → Room / Retrofit / File storage.

Screenshots

Add screenshots to the screenshots/ folder and update the file names below.

Deck list	Deck details	Quiz
Deck list	Deck details	Quiz
Result	Import from internet	Settings (dark theme)
Result	Import	Settings
How to run
Clone the repository: git clone https://github.com/Scki7/FlashQuiz.git
Open the project in Android Studio.
Make sure the Android SDK 37 is installed (SDK Manager).
Run the app on an emulator or a device (Android 7.0 / API 24 or newer).
Internet access is needed only for "Import from internet".
Group members and contributions
Yerassyl Taubayev
Project setup, data models, ViewModel, state, navigation
External API integration: Retrofit and Gson setup, DTOs and mapper to Flashcard, TriviaRepository with error handling, ImportViewModel, ImportScreen (Loading / Success / Error / Empty / Retry), saving imported questions as a deck, Import route in navigation
Merged the API branch into the main project
Aibergen Tolepbergen
UI screens, reusable composables, theme
Room database: entities, DAOs, database, repository, connecting Room to the ViewModel, edit and delete for decks and cards, saving answer options
DataStore for theme preferences, settings screen, light and dark color schemes
Learn and Flashcards screens (progress, restart, finish actions)
Advanced feature (File Storage): DeckFile / CardFile models, FileStorageRepository, import and export in the ViewModel, import and export buttons, JSON validation
