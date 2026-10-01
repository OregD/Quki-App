package com.prototype001.app.ui.quiz

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototype001.app.domain.engine.QuizPresentationRandomizer
import com.prototype001.app.domain.model.AnswerData
import com.prototype001.app.domain.model.Question
import com.prototype001.app.domain.model.SourceEvidence
import com.prototype001.app.domain.model.SourceEvidenceDetails
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

@Composable
fun QuizActiveScreen(
    state: QuizUiState.Active,
    sourceDetails: SourceEvidenceDetails?,
    onAnswerSelected: (AnswerData) -> Unit,
    onNextClicked: () -> Unit,
    onSourceIconClicked: (SourceEvidence?) -> Unit,
    onDismissSourceDialog: () -> Unit
) {
    val soundManager = rememberSoundEffectManager()

    if (sourceDetails != null) {
        SourceEvidenceDialog(
            details = sourceDetails,
            onDismiss = onDismissSourceDialog
        )
    }

    val scrollState = rememberScrollState()

    // Reset scroll position to top when transitioning to a new question
    LaunchedEffect(state.currentIndex) {
        scrollState.scrollTo(0)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            soundManager.playClickSound()
                            onNextClicked()
                        },
                        enabled = state.canContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        Text("Lanjut →", style = GradeOneTypography.labelLarge)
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row with Question Counter & Source Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Soal ${state.currentIndex + 1} dari ${state.totalCount}",
                    style = GradeOneTypography.bodyLarge,
                    color = Color.Gray
                )

                IconButton(
                    onClick = {
                        soundManager.playClickSound()
                        onSourceIconClicked(state.question.sourceEvidence)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = "Sumber soal",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Question Prompt Text
            Text(
                text = state.question.content.localizedText ?: "",
                style = GradeOneTypography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Question Content (MCQ options, Short Answer, or Trace/Oral instructions)
            when (val q = state.question) {
                is Question.MultipleChoice -> {
                    q.options.forEachIndexed { index, option ->
                        val label = QuizPresentationRandomizer.getOptionLabel(index)
                        val isSelected = (state.currentInput as? AnswerData.SelectedOption)?.optionId == option.optionId
                        AnswerCard(
                            label = label,
                            text = option.content.localizedText ?: "",
                            isSelected = isSelected,
                            onClick = {
                                soundManager.playClickSound()
                                onAnswerSelected(AnswerData.SelectedOption(option.optionId))
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                is Question.ShortAnswer -> {
                    var textValue by remember(q.id) {
                        mutableStateOf((state.currentInput as? AnswerData.TextResponse)?.text ?: "")
                    }
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = {
                            textValue = it
                            onAnswerSelected(AnswerData.TextResponse(it))
                        },
                        label = { Text("Tulis jawabanmu...") },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        textStyle = GradeOneTypography.bodyLarge
                    )
                }
                is Question.TraceLetter, is Question.OralResponse -> {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "Latihan ini membutuhkan bantuan guru atau orang tua.",
                            style = GradeOneTypography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    LaunchedEffect(q.id) {
                        onAnswerSelected(AnswerData.TextResponse("MANUAL_GRADING"))
                    }
                }
            }

            // Bottom Spacing within scroll container to prevent content clipping
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AnswerCard(
    label: String,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 3.dp else 1.5.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFE0E0E0),
                shape = MaterialTheme.shapes.medium
            ),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        tonalElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // A/B/C/D Option Label Badge
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = GradeOneTypography.headlineLarge.copy(fontSize = 20.sp),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Option Text Content
            Text(
                text = text,
                style = GradeOneTypography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SourceEvidenceDialog(
    details: SourceEvidenceDetails,
    onDismiss: () -> Unit
) {
    val soundManager = rememberSoundEffectManager()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Sumber Soal",
                    style = GradeOneTypography.headlineLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = details.bookTitle,
                        style = GradeOneTypography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!details.edition.isNullOrEmpty()) {
                        Text(
                            text = details.edition,
                            style = GradeOneTypography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }

                HorizontalDivider()

                val chText = buildString {
                    if (details.chapterNumber != null) append("Bab ${details.chapterNumber}")
                    if (!details.chapterTitle.isNullOrEmpty()) {
                        if (isNotEmpty()) append(" — ")
                        append(details.chapterTitle)
                    }
                }
                if (chText.isNotEmpty()) {
                    Text(
                        text = chText,
                        style = GradeOneTypography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                val pageText = if (!details.pageRange.isNullOrEmpty()) {
                    "Halaman buku: ${details.pageRange}"
                } else {
                    "Halaman buku: Tidak tersedia"
                }
                Text(
                    text = pageText,
                    style = GradeOneTypography.bodyMedium
                )

                if (!details.activityReference.isNullOrEmpty()) {
                    Column {
                        Text(
                            text = "Bagian:",
                            style = GradeOneTypography.labelLarge,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = details.activityReference,
                            style = GradeOneTypography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    soundManager.playClickSound()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(
                    text = "Tutup",
                    style = GradeOneTypography.labelLarge
                )
            }
        }
    )
}