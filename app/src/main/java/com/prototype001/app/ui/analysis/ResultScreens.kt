package com.prototype001.app.ui.analysis

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun ResultScreen(
    autoScore: Int,
    autoCorrect: Int,
    autoTotal: Int,
    manualCount: Int,
    onViewProfileClicked: () -> Unit,
    onRetryClicked: () -> Unit
) {
    val soundManager = rememberSoundEffectManager()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Hasil Latihan Otomatis", style = GradeOneTypography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Skor: $autoScore%",
            style = GradeOneTypography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Jawaban benar: $autoCorrect dari $autoTotal soal.", style = GradeOneTypography.bodyLarge)

        if (manualCount > 0) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Ada $manualCount kegiatan yang memerlukan penilaian manual oleh guru.",
                style = GradeOneTypography.bodyLarge,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Primary Button
        Button(
            onClick = {
                soundManager.playClickSound()
                onViewProfileClicked()
            },
            modifier = Modifier.fillMaxWidth().height(80.dp)
        ) {
            Text("Lihat Profil Belajar", style = GradeOneTypography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Secondary Button: Retry Quiz
        OutlinedButton(
            onClick = {
                soundManager.playClickSound()
                onRetryClicked()
            },
            modifier = Modifier.fillMaxWidth().height(80.dp)
        ) {
            Text("Ulangi Ujian", style = GradeOneTypography.labelLarge)
        }
    }
}