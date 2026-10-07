package com.prototype001.app.ui.setup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun BookSelectionScreen(
    onBookSelected: (String) -> Unit,
    onBackToHome: () -> Unit = {}
) {
    val soundManager = rememberSoundEffectManager()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Kembali ke Utama",
                style = GradeOneTypography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable {
                        soundManager.playClickSound()
                        onBackToHome()
                    }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Quki — Pilih Buku", style = GradeOneTypography.headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Pilih buku pelajaran yang ingin kamu latih",
            style = GradeOneTypography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Book 1: Bahasa Indonesia
            BookCard(
                iconText = "📖",
                subjectName = "Bahasa Indonesia",
                bookTitle = "Aku Bisa! untuk SD/MI Kelas I",
                subtitle = "Kurikulum Merdeka — 8 Bab",
                onClick = {
                    soundManager.playClickSound()
                    onBookSelected("BI-G1-AKUBISA-REV")
                }
            )

            // Book 2: Matematika
            BookCard(
                iconText = "🔢",
                subjectName = "Matematika",
                bookTitle = "Belajar Bersama Temanmu Matematika Kelas I",
                subtitle = "Kurikulum Merdeka — 15 Bab",
                onClick = {
                    soundManager.playClickSound()
                    onBookSelected("MATH-G1-BELAJAR-BERSAMA-2021")
                }
            )

            // Book 3: Pendidikan Pancasila
            BookCard(
                iconText = "🇮🇩",
                subjectName = "Pendidikan Pancasila",
                bookTitle = "Pendidikan Pancasila untuk SD/MI Kelas I",
                subtitle = "Kurikulum Merdeka — 4 Bab",
                onClick = {
                    soundManager.playClickSound()
                    onBookSelected("PP-G1-BS-2023")
                }
            )

            // Book 4: Bahasa Inggris
            BookCard(
                iconText = "🇬🇧",
                subjectName = "Bahasa Inggris",
                bookTitle = "My Next Words Grade 1",
                subtitle = "Kurikulum Merdeka — 13 Unit",
                onClick = {
                    soundManager.playClickSound()
                    onBookSelected("ENG-G1-MYNEXTWORDS-2021")
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BookCard(
    iconText: String,
    subjectName: String,
    bookTitle: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = 28.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subjectName,
                    style = GradeOneTypography.headlineLarge.copy(fontSize = 22.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bookTitle,
                    style = GradeOneTypography.bodyLarge.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = GradeOneTypography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun HomeScreen(onStartClicked: () -> Unit) {
    BookSelectionScreen(onBookSelected = { onStartClicked() })
}

@Composable
fun ChapterScreen(
    onStartQuiz: (String) -> Unit,
    onBackToBooks: () -> Unit = {},
    viewModel: ChapterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val soundManager = rememberSoundEffectManager()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Pilih Buku",
                style = GradeOneTypography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable {
                        soundManager.playClickSound()
                        onBackToBooks()
                    }
                    .padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxSize(),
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
                                        text = if (chapter.sourceId.contains("ENG")) "Unit ${chapter.chapterNumber}" else "Bab ${chapter.chapterNumber}",
                                        style = GradeOneTypography.headlineLarge
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = chapter.userFacingTitle,
                                        style = GradeOneTypography.bodyLarge,
                                        textAlign = TextAlign.Center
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
}