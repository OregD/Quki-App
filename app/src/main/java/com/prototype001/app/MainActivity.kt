package com.prototype001.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope // ADDED
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prototype001.app.data.local.KnowledgeSeeder // ADDED
import com.prototype001.app.data.local.dao.BookKnowledgeDao // ADDED
import com.prototype001.app.ui.analysis.LearningProfileScreen
import com.prototype001.app.ui.analysis.LearningProfileViewModel
import com.prototype001.app.ui.analysis.ResultScreen
import com.prototype001.app.ui.core.AppTheme
import com.prototype001.app.ui.navigation.Routes
import com.prototype001.app.ui.quiz.QuizActiveScreen
import com.prototype001.app.ui.quiz.QuizUiState
import com.prototype001.app.ui.quiz.QuizViewModel
import com.prototype001.app.ui.setup.ChapterScreen
import com.prototype001.app.ui.setup.HomeScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch // ADDED
import javax.inject.Inject // ADDED

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // ADDED: Inject the DAO via Hilt
    @Inject
    lateinit var bookKnowledgeDao: BookKnowledgeDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ADDED: Seed the database on app launch
        lifecycleScope.launch {
            val seeder = KnowledgeSeeder(applicationContext, bookKnowledgeDao)
            seeder.seedDatabase()
        }

        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = Routes.HOME) {
                        composable(Routes.HOME) {
                            HomeScreen(onStartClicked = { navController.navigate(Routes.createChapterRoute("BI-G1-AKUBISA-REV")) })
                        }
                        composable(Routes.CHAPTER) {
                            ChapterScreen(onStartQuiz = { blueprintId ->
                                navController.navigate(Routes.createQuizActiveRoute(blueprintId))
                            })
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
                                is QuizUiState.Loading -> Text("Memuat...")
                                is QuizUiState.Error -> Text(state.message)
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