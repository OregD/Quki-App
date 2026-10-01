package com.prototype001.app.ui.analysis

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun LearningProfileScreen(
    state: LearningProfileUiState,
    onBackClicked: () -> Unit
) {
    val soundManager = rememberSoundEffectManager()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            text = "← Kembali",
            style = GradeOneTypography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                soundManager.playClickSound()
                onBackClicked()
            }.padding(bottom = 24.dp)
        )

        Text(text = "Profil Belajarku", style = GradeOneTypography.headlineLarge)
        Text(text = "Bab 1 — Bunyi Apa?", style = GradeOneTypography.bodyLarge, color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))

        when (state) {
            is LearningProfileUiState.Loading -> Text("Memuat profil...", style = GradeOneTypography.bodyLarge)
            is LearningProfileUiState.Error -> Text(state.message, color = Color.Red, style = GradeOneTypography.bodyLarge)
            is LearningProfileUiState.Success -> {
                val result = state.result

                // UI translation map to avoid showing internal LO-BI1-XX IDs to students
                val objectiveNames = mapOf(
                    "LO-BI1-01" to "Menyimak cerita dan suara",
                    "LO-BI1-02" to "Menyebutkan bunyi di sekitar",
                    "LO-BI1-03" to "Membedakan bunyi keras dan pelan",
                    "LO-BI1-04" to "Membaca ba, bi, bu, be, bo",
                    "LO-BI1-05" to "Menulis nama sendiri",
                    "LO-BI1-06" to "Menulis huruf B dan b"
                )

                // 1. Strong Objectives
                val strongObjectives = result.objectiveScores.keys.filter { it !in result.weakObjectives && it != "LO-BI1-06" && it != "LO-BI1-02" }
                if (strongObjectives.isNotEmpty()) {
                    Text("Yang sudah kamu latih", style = GradeOneTypography.headlineMedium, color = Color(0xFF4CAF50))
                    strongObjectives.forEach { id ->
                        Text("✓ ${objectiveNames[id] ?: id}", style = GradeOneTypography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 2. Weak Objectives
                if (result.weakObjectives.isNotEmpty()) {
                    Text("Perlu dilatih lagi", style = GradeOneTypography.headlineMedium, color = Color(0xFFE53935))
                    result.weakObjectives.forEach { id ->
                        Text("• ${objectiveNames[id] ?: id}", style = GradeOneTypography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 3. Manual Evaluation
                Text("Perlu dinilai guru atau orang tua", style = GradeOneTypography.headlineMedium, color = Color(0xFF1976D2))
                Text("✏ Menulis huruf B dan b", style = GradeOneTypography.bodyLarge)
                Text("🗣 Menyebutkan bunyi hewan", style = GradeOneTypography.bodyLarge)
            }
        }
    }
}