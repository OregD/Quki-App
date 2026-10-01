package com.prototype001.app.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun HomeScreen(onStartClicked: () -> Unit) {
    val soundManager = rememberSoundEffectManager()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Halo, Aku Bisa!", style = GradeOneTypography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Yuk, latihan bersama!", style = GradeOneTypography.bodyLarge)
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = {
                soundManager.playClickSound()
                onStartClicked()
            },
            modifier = Modifier.fillMaxWidth().height(80.dp)
        ) {
            Text(text = "Mulai Belajar", style = GradeOneTypography.labelLarge)
        }
    }
}

@Composable
fun ChapterScreen(
    onStartQuiz: (String) -> Unit,
    viewModel: ChapterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val soundManager = rememberSoundEffectManager()

    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (val state = uiState) {
            is ChapterUiState.Loading -> {
                CircularProgressIndicator()
            }
            is ChapterUiState.Error -> {
                Text(text = "Gagal memuat: ${state.message}", style = GradeOneTypography.bodyLarge)
            }
            is ChapterUiState.Success -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.chapters) { chapter ->
                        Card(
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Bab ${chapter.chapterNumber}",
                                    style = GradeOneTypography.headlineLarge
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = chapter.userFacingTitle,
                                    style = GradeOneTypography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = {
                                        soundManager.playClickSound()
                                        viewModel.validateAndStartQuiz(chapter) { dynamicBlueprintId ->
                                            onStartQuiz(dynamicBlueprintId)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(60.dp)
                                ) {
                                    Text(text = "Mulai Latihan", style = GradeOneTypography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}