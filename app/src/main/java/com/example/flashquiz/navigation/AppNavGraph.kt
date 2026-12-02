package com.example.flashquiz.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flashquiz.ui.screens.AddCardScreen
import com.example.flashquiz.ui.screens.DeckDetailScreen
import com.example.flashquiz.ui.screens.DeckListScreen
import com.example.flashquiz.ui.screens.FlashcardScreen
import com.example.flashquiz.ui.screens.ImportScreen
import com.example.flashquiz.ui.screens.LearnScreen
import com.example.flashquiz.ui.screens.QuizScreen
import com.example.flashquiz.ui.screens.ResultScreen
import com.example.flashquiz.ui.screens.SettingsScreen
import com.example.flashquiz.viewmodel.FlashQuizViewModel
import com.example.flashquiz.viewmodel.ImportViewModel
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.flashquiz.data.repository.FileStorageRepository

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: FlashQuizViewModel = viewModel(),
    isDarkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {},
    importViewModel: ImportViewModel = viewModel()
) {
    val context = LocalContext.current
    val fileRepository = remember(context) {
        FileStorageRepository(context.applicationContext)
    }
    val decks by viewModel.decks.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val flashcardState by viewModel.flashcardState.collectAsState()
    val learnState by viewModel.learnState.collectAsState()

    val importState by importViewModel.uiState.collectAsState()
    val selectedCategory by importViewModel.selectedCategory.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.DeckList.route
    ) {

        composable(Screen.DeckList.route) {

            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    viewModel.importDeckFromFile(
                        uri = uri,
                        fileRepository = fileRepository,
                        onResult = { message ->
                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }

            DeckListScreen(
                decks = decks,
                onDeckClick = { id ->
                    navController.navigate(
                        Screen.DeckDetail.createRoute(id)
                    )
                },
                onAddDeck = { name ->
                    viewModel.addDeck(name)
                },
                onUpdateDeck = { deckId, newName ->
                    viewModel.updateDeck(deckId, newName)
                },
                onDeleteDeck = { deckId ->
                    viewModel.deleteDeck(deckId)
                },
                onSettingsClick = {
                    navController.navigate("settings")
                },
                onImport = {
                    navController.navigate(Screen.Import.route)
                },
                onImportFile = {
                    importLauncher.launch(
                        arrayOf("application/json", "text/plain")
                    )
                }
            )
        }

        composable(
            route = Screen.DeckDetail.route,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val deckId = entry.arguments?.getInt("deckId") ?: -1
            val deck = decks.find { it.id == deckId }

            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument(
                    "application/json"
                )
            ) { uri ->
                if (uri != null) {
                    viewModel.exportDeckToFile(
                        deckId = deckId,
                        uri = uri,
                        fileRepository = fileRepository,
                        onResult = { message ->
                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }

            DeckDetailScreen(
                deck = deck,
                onAddCard = {
                    navController.navigate(
                        Screen.AddCard.createRoute(deckId)
                    )
                },
                onStudy = {
                    viewModel.startFlashcards(deckId)
                    navController.navigate(
                        Screen.Flashcards.createRoute(deckId)
                    )
                },
                onStartLearn = {
                    navController.navigate(
                        Screen.Learn.createRoute(deckId)
                    )
                },
                onStartQuiz = {
                    viewModel.startQuiz(deckId)
                    navController.navigate(
                        Screen.Quiz.createRoute(deckId)
                    )
                },
                onBack = {
                    navController.popBackStack()
                },
                onUpdateCard = {
                        cardId, deckId, question, answer, wrongAnswers ->
                    viewModel.updateCard(
                        cardId,
                        deckId,
                        question,
                        answer,
                        wrongAnswers
                    )
                },
                onDeleteCard = { cardId ->
                    viewModel.deleteCard(cardId)
                },
                onExport = {
                    val fileName = deck?.name
                        ?.replace(Regex("[^\\p{L}\\p{N}_-]"), "_")
                        ?: "flashquiz_deck"

                    exportLauncher.launch("$fileName.json")
                }
            )
        }

        composable(
            route = Screen.AddCard.route,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val deckId = entry.arguments?.getInt("deckId") ?: -1

            AddCardScreen(
                onSave = { question, answer, wrongAnswers ->
                    viewModel.addCard(
                        deckId = deckId,
                        question = question,
                        answer = answer,
                        wrongAnswers = wrongAnswers
                    )
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Quiz.route,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val deckId = entry.arguments?.getInt("deckId") ?: -1

            LaunchedEffect(quizState.isFinished) {
                if (quizState.isFinished) {
                    navController.navigate(
                        Screen.Result.createRoute(
                            quizState.score,
                            quizState.total,
                            deckId
                        )
                    ) {
                        popUpTo(Screen.Quiz.route) {
                            inclusive = true
                        }
                    }
                }
            }

            QuizScreen(
                state = quizState,
                onSubmit = {
                    viewModel.submitAnswer(it)
                },
                onNext = {
                    viewModel.nextQuestion()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("score") {
                    type = NavType.IntType
                },
                navArgument("total") {
                    type = NavType.IntType
                },
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val score = entry.arguments?.getInt("score") ?: 0
            val total = entry.arguments?.getInt("total") ?: 0
            val deckId = entry.arguments?.getInt("deckId") ?: -1

            ResultScreen(
                score = score,
                total = total,
                onTryAgain = {
                    viewModel.startQuiz(deckId)

                    navController.navigate(
                        Screen.Quiz.createRoute(deckId)
                    ) {
                        popUpTo(Screen.Result.route) {
                            inclusive = true
                        }
                    }
                },
                onBackToDecks = {
                    navController.popBackStack(
                        Screen.DeckList.route,
                        inclusive = false
                    )
                }
            )
        }

        composable(
            route = Screen.Flashcards.route,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) {
            FlashcardScreen(
                state = flashcardState,
                onFlip = {
                    viewModel.flipCard()
                },
                onNext = {
                    viewModel.nextCard()
                },
                onPrevious = {
                    viewModel.previousCard()
                },
                onFinish = {
                    navController.popBackStack()
                },
                onToggleKnown = {
                    viewModel.toggleKnown()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Learn.route,
            arguments = listOf(
                navArgument("deckId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val deckId = entry.arguments?.getInt("deckId") ?: -1

            LaunchedEffect(deckId) {
                if (deckId != -1) {
                    viewModel.startLearn(deckId)
                }
            }

            LearnScreen(
                state = learnState,
                onAnswerSelected = { answer ->
                    viewModel.submitLearnAnswer(answer)
                },
                onContinue = {
                    viewModel.nextLearnQuestion()
                },
                onPracticeAgain = {
                    viewModel.startLearn(deckId)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Import.route) {
            ImportScreen(
                state = importState,
                selectedCategory = selectedCategory,
                onCategorySelected = {
                    importViewModel.selectCategory(it)
                },
                onLoad = {
                    importViewModel.load()
                },
                onSave = { cards ->
                    viewModel.importDeck(
                        "Trivia: ${selectedCategory.title}",
                        cards
                    )
                    importViewModel.reset()
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}