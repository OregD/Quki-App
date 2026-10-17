package com.prototype001.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prototype001.app.data.local.KnowledgeSeeder
import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.domain.repository.PrototypeRepository
import com.prototype001.app.ui.analysis.LearningProfileScreen
import com.prototype001.app.ui.analysis.LearningProfileViewModel
import com.prototype001.app.ui.analysis.ResultScreen
import com.prototype001.app.ui.core.AppTheme
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.home.QukiHomeScreen
import com.prototype001.app.ui.navigation.Routes
import com.prototype001.app.ui.quiz.QuizActiveScreen
import com.prototype001.app.ui.quiz.QuizUiState
import com.prototype001.app.ui.quiz.QuizViewModel
import com.prototype001.app.ui.setup.BookSelectionScreen
import com.prototype001.app.ui.setup.ChapterScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var bookKnowledgeDao: BookKnowledgeDao

    @Inject
    lateinit var prototypeRepository: PrototypeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            val seeder = KnowledgeSeeder(applicationContext, bookKnowledgeDao)
            seeder.seedDatabase()
            prototypeRepository.seedInitialData()
        }

        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = Routes.HOME) {
                        composable(Routes.HOME) {
                            QukiHomeScreen(
                                onNavigateToBooks = {
                                    navController.navigate(Routes.BOOK_SELECTION)
                                },
                                onNavigateToKisiKisi = {
                                    navController.navigate(Routes.BOOK_SELECTION)
                                },
                                onNavigateToRemedial = {
                                    navController.navigate(Routes.createProfileRoute("user_default_child"))
                                }
                            )
                        }
                        composable(Routes.BOOK_SELECTION) {
                            BookSelectionScreen(
                                onBookSelected = { sourceId ->
                                    navController.navigate(Routes.createChapterRoute(sourceId))
                                },
                                onBackToHome = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Routes.CHAPTER) {
                            ChapterScreen(
                                onStartQuiz = { blueprintId ->
                                    navController.navigate(Routes.createQuizActiveRoute(blueprintId))
                                },
                                onBackToBooks = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Routes.PROFILE) {
                            val viewModel: LearningProfileViewModel = hiltViewModel()
                            val state by viewModel.uiState.collectAsState()
                            LearningProfileScreen(
                                state = state,
                                onBackClicked = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.QUIZ_ACTIVE) {
                            val viewModel: QuizViewModel = hiltViewModel()
                            val uiState by viewModel.uiState.collectAsState()
                            val sourceDetails by viewModel.sourceDetails.collectAsState()

                            when (val state = uiState) {
                                is QuizUiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                                is QuizUiState.Error -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = state.message,
                                            style = GradeOneTypography.headlineLarge,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(32.dp))
                                        Button(
                                            onClick = { navController.popBackStack() },
                                            modifier = Modifier.fillMaxWidth().height(60.dp)
                                        ) {
                                            Text("Kembali ke Daftar Bab", style = GradeOneTypography.labelLarge)
                                        }
                                    }
                                }
                                is QuizUiState.Finished -> {
                                    ResultScreen(
                                        autoScore = state.autoScore,
                                        autoCorrect = state.autoCorrect,
                                        autoTotal = state.autoTotal,
                                        manualCount = state.manualCount,
                                        onViewProfileClicked = {
                                            navController.navigate(Routes.createProfileRoute(state.attemptId))
                                        },
                                        onRetryClicked = {
                                            viewModel.retryQuiz()
                                        }
                                    )
                                }
                                is QuizUiState.Active -> {
                                    QuizActiveScreen(
                                        state = state,
                                        sourceDetails = sourceDetails,
                                        onAnswerSelected = viewModel::onAnswerSelected,
                                        onNextClicked = viewModel::onNextClicked,
                                        onSourceIconClicked = viewModel::onSourceIconClicked,
                                        onDismissSourceDialog = viewModel::dismissSourceDialog
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}