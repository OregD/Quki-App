package com.prototype001.app.ui.analysis

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Card Container for Stats & Hero Element
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Screen Title
                Text(
                    text = "Hasil Latihan Otomatis",
                    style = GradeOneTypography.headlineLarge.copy(fontSize = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // Hero Element: Animated Circular Score Indicator
                AnimatedCircularScoreRing(
                    targetScorePercentage = autoScore,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    size = 210.dp,
                    strokeWidth = 22.dp
                )

                // Stat Pill Badge
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🎯", fontSize = 18.sp)
                        Text(
                            text = "Jawaban benar: $autoCorrect dari $autoTotal soal",
                            style = GradeOneTypography.bodyLarge.copy(fontSize = 16.sp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Soft Grey Note for Manual Assessment
        if (manualCount > 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "✏️", fontSize = 20.sp)
                    Text(
                        text = "Ada $manualCount kegiatan yang memerlukan penilaian manual oleh guru.",
                        style = GradeOneTypography.bodyLarge.copy(fontSize = 14.sp),
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        // Bottom Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Primary Filled Button
            Button(
                onClick = {
                    soundManager.playClickSound()
                    onViewProfileClicked()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Lihat Profil Belajar", style = GradeOneTypography.labelLarge)
            }

            // Secondary Outlined Button
            OutlinedButton(
                onClick = {
                    soundManager.playClickSound()
                    onRetryClicked()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Text("Ulangi Ujian", style = GradeOneTypography.labelLarge)
            }
        }
    }
}

@Composable
fun AnimatedCircularScoreRing(
    targetScorePercentage: Int,
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
    strokeWidth: Dp = 20.dp,
    size: Dp = 200.dp
) {
    var animationTriggered by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationTriggered) (targetScorePercentage / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "ScoreRingProgress"
    )

    val animatedScoreText by animateIntAsState(
        targetValue = if (animationTriggered) targetScorePercentage else 0,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "ScoreRingText"
    )

    LaunchedEffect(Unit) {
        animationTriggered = true
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()

            // Draw Background Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // Draw Animated Progress Arc
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }

        // Percentage Text Centered Inside Ring
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$animatedScoreText%",
                style = GradeOneTypography.headlineLarge.copy(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
            )
            Text(
                text = "SKOR",
                style = GradeOneTypography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor.copy(alpha = 0.7f),
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}