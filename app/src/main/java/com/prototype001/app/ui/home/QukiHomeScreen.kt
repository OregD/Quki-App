package com.prototype001.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.prototype001.app.domain.model.ChildProfile
import com.prototype001.app.ui.core.AppTheme
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun QukiHomeScreen(
    onNavigateToBooks: () -> Unit,
    onNavigateToKisiKisi: () -> Unit,
    onNavigateToRemedial: () -> Unit,
    viewModel: QukiHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    QukiHomeScreen(
        uiState = uiState,
        onNavigateToBooks = onNavigateToBooks,
        onNavigateToKisiKisi = onNavigateToKisiKisi,
        onNavigateToRemedial = onNavigateToRemedial
    )
}

@Composable
fun QukiHomeScreen(
    uiState: QukiHomeUiState,
    onNavigateToBooks: () -> Unit,
    onNavigateToKisiKisi: () -> Unit,
    onNavigateToRemedial: () -> Unit
) {
    val soundManager = rememberSoundEffectManager()
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 2.dp,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quki",
                        style = GradeOneTypography.headlineLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )

                    when (val state = uiState) {
                        is QukiHomeUiState.Success -> {
                            GamificationHeaderBadge(profile = state.profile)
                        }
                        QukiHomeUiState.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            when (val state = uiState) {
                is QukiHomeUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is QukiHomeUiState.Success -> {
                    val p = state.profile

                    // Welcome Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Halo, ${p.displayName}! 👋",
                                style = GradeOneTypography.headlineLarge.copy(fontSize = 24.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Yuk, tingkatkan kemampuan belajarmu hari ini!",
                                style = GradeOneTypography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Mode Belajar",
                        style = GradeOneTypography.headlineLarge.copy(fontSize = 20.sp),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode 1: Quiz berdasarkan Buku
                    QukiModeCard(
                        iconText = "📚",
                        title = "Quiz berdasarkan Buku",
                        description = "Latihan soal per bab dari buku teks Kurikulum Merdeka",
                        badgeText = "Aktif",
                        badgeColor = Color(0xFF2E7D32),
                        onClick = {
                            soundManager.playClickSound()
                            onNavigateToBooks()
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode 2: Quiz berdasarkan Kisi-kisi
                    QukiModeCard(
                        iconText = "🎯",
                        title = "Quiz berdasarkan Kisi-kisi",
                        description = "Latihan kuis berdasarkan kisi-kisi capaian pembelajaran",
                        badgeText = "Aktif",
                        badgeColor = Color(0xFF1565C0),
                        onClick = {
                            soundManager.playClickSound()
                            onNavigateToKisiKisi()
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode 3: Tanding Quiz (Battle)
                    QukiModeCard(
                        iconText = "⚔️",
                        title = "Tanding Quiz (Battle)",
                        description = "Adu ketangkasan kuis bersama teman",
                        badgeText = "Segera Hadir",
                        badgeColor = Color.Gray,
                        enabled = false,
                        onClick = {}
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Fitur Tambahan",
                        style = GradeOneTypography.headlineLarge.copy(fontSize = 20.sp),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Extra 1: Remedial & Profil Belajar
                    QukiModeCard(
                        iconText = "🔄",
                        title = "Remedial & Profil Belajar",
                        description = "Lihat capaian materi dan penguatan topik yang perlu dilatih",
                        badgeText = "Aktif",
                        badgeColor = Color(0xFF2E7D32),
                        onClick = {
                            soundManager.playClickSound()
                            onNavigateToRemedial()
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Extra 2: Tantangan Harian
                    QukiModeCard(
                        iconText = "🔥",
                        title = "Tantangan Harian",
                        description = "Selesaikan tantangan harian untuk bonus XP",
                        badgeText = "Segera Hadir",
                        badgeColor = Color.Gray,
                        enabled = false,
                        onClick = {}
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun GamificationHeaderBadge(profile: ChildProfile) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Level ${profile.level}", style = GradeOneTypography.labelLarge.copy(fontSize = 14.sp), fontWeight = FontWeight.Bold)
            Text(text = "⭐ ${profile.xp} XP", style = GradeOneTypography.bodyMedium.copy(fontSize = 13.sp))
            Text(text = "🪙 ${profile.points}", style = GradeOneTypography.bodyMedium.copy(fontSize = 13.sp))
        }
    }
}

@Composable
fun QukiModeCard(
    iconText: String,
    title: String,
    description: String,
    badgeText: String,
    badgeColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = GradeOneTypography.headlineLarge.copy(fontSize = 18.sp),
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else Color.Gray,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = badgeColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = badgeText,
                            style = GradeOneTypography.labelLarge.copy(fontSize = 11.sp),
                            color = badgeColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = GradeOneTypography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QukiHomeScreenPreview() {
    AppTheme {
        QukiHomeScreen(
            uiState = QukiHomeUiState.Success(
                ChildProfile(
                    userId = "user_1",
                    displayName = "Budi",
                    avatarId = "👦",
                    level = 1,
                    xp = 100,
                    points = 50,
                    streakDays = 2
                )
            ),
            onNavigateToBooks = {},
            onNavigateToKisiKisi = {},
            onNavigateToRemedial = {}
        )
    }
}