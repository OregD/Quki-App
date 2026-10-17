package com.prototype001.app.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.tooling.preview.Preview
import com.prototype001.app.ui.core.AppTheme
import com.prototype001.app.ui.core.GradeOneTypography
import com.prototype001.app.ui.core.rememberSoundEffectManager

enum class OptionFeedbackState {
    DEFAULT,
    SELECTED,
    CORRECT,
    INCORRECT
}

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

    // Local UI state to track if answer has been checked/submitted for current question
    var isSubmitted by remember(state.currentIndex) { mutableStateOf(false) }

    // Reset scroll position to top when transitioning to a new question
    LaunchedEffect(state.currentIndex) {
        scrollState.scrollTo(0)
    }

    val question = state.question
    val currentSelectedOptionId = (state.currentInput as? AnswerData.SelectedOption)?.optionId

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
                    val isMcqOrSa = question is Question.MultipleChoice || question is Question.ShortAnswer

                    if (!isSubmitted && isMcqOrSa) {
                        Button(
                            onClick = {
                                soundManager.playClickSound()
                                isSubmitted = true
                                if (question is Question.MultipleChoice) {
                                    if (currentSelectedOptionId == question.correctOptionId) {
                                        soundManager.playSuccessSound()
                                    } else {
                                        soundManager.playErrorSound()
                                    }
                                }
                            },
                            enabled = state.canContinue,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        ) {
                            Text("Periksa Jawaban", style = GradeOneTypography.labelLarge)
                        }
                    } else {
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
                        onSourceIconClicked(question.sourceEvidence)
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
                text = question.content.localizedText ?: "",
                style = GradeOneTypography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Question Content (MCQ options, Short Answer, or Trace/Oral instructions)
            when (val q = question) {
                is Question.MultipleChoice -> {
                    q.options.forEachIndexed { index, option ->
                        val label = QuizPresentationRandomizer.getOptionLabel(index)

                        val feedbackState = when {
                            !isSubmitted -> {
                                if (currentSelectedOptionId == option.optionId) OptionFeedbackState.SELECTED
                                else OptionFeedbackState.DEFAULT
                            }
                            option.optionId == q.correctOptionId -> OptionFeedbackState.CORRECT
                            option.optionId == currentSelectedOptionId -> OptionFeedbackState.INCORRECT
                            else -> OptionFeedbackState.DEFAULT
                        }

                        AnswerCard(
                            label = label,
                            text = option.content.localizedText ?: "",
                            feedbackState = feedbackState,
                            enabled = !isSubmitted,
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
                        enabled = !isSubmitted,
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

            // Explanation & Feedback Banner when submitted
            if (isSubmitted && (question is Question.MultipleChoice || question is Question.ShortAnswer)) {
                val isCorrect = if (question is Question.MultipleChoice) {
                    currentSelectedOptionId == question.correctOptionId
                } else {
                    val userText = (state.currentInput as? AnswerData.TextResponse)?.text?.trim() ?: ""
                    (question as Question.ShortAnswer).acceptedAnswers.any { it.equals(userText, ignoreCase = true) }
                }

                val expText = question.explanation.localizedText

                Surface(
                    color = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.5.dp, if (isCorrect) Color(0xFF2E7D32) else Color(0xFFEF6C00)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isCorrect) "Hebat! Jawabanmu Benar 🎉" else "Yuk, Pelajari Lagi!",
                                style = GradeOneTypography.headlineLarge.copy(fontSize = 18.sp),
                                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFE65100),
                                fontWeight = FontWeight.Bold
                            )
                            if (!expText.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = expText,
                                    style = GradeOneTypography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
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
    feedbackState: OptionFeedbackState,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when (feedbackState) {
        OptionFeedbackState.CORRECT -> Color(0xFF2E7D32)
        OptionFeedbackState.INCORRECT -> Color(0xFFC62828)
        OptionFeedbackState.SELECTED -> MaterialTheme.colorScheme.primary
        OptionFeedbackState.DEFAULT -> Color(0xFFE0E0E0)
    }

    val borderWidth = when (feedbackState) {
        OptionFeedbackState.DEFAULT -> 1.5.dp
        else -> 3.dp
    }

    val containerColor = when (feedbackState) {
        OptionFeedbackState.CORRECT -> Color(0xFFE8F5E9)
        OptionFeedbackState.INCORRECT -> Color(0xFFFFEBEE)
        OptionFeedbackState.SELECTED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        OptionFeedbackState.DEFAULT -> MaterialTheme.colorScheme.surface
    }

    val badgeColor = when (feedbackState) {
        OptionFeedbackState.CORRECT -> Color(0xFF2E7D32)
        OptionFeedbackState.INCORRECT -> Color(0xFFC62828)
        OptionFeedbackState.SELECTED -> MaterialTheme.colorScheme.primary
        OptionFeedbackState.DEFAULT -> MaterialTheme.colorScheme.surfaceVariant
    }

    val badgeTextColor = when (feedbackState) {
        OptionFeedbackState.DEFAULT -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> Color.White
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = MaterialTheme.shapes.medium
            ),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        tonalElevation = if (feedbackState != OptionFeedbackState.DEFAULT) 4.dp else 1.dp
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
                color = badgeColor,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = GradeOneTypography.headlineLarge.copy(fontSize = 20.sp),
                        color = badgeTextColor,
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

            // Trailing Feedback Icon for Correct/Incorrect
            when (feedbackState) {
                OptionFeedbackState.CORRECT -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Benar",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(28.dp)
                    )
                }
                OptionFeedbackState.INCORRECT -> {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Salah",
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(28.dp)
                    )
                }
                else -> {}
            }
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

@Preview(showBackground = true)
@Composable
fun AnswerCardPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnswerCard(
                label = "A",
                text = "Kucing",
                feedbackState = OptionFeedbackState.DEFAULT,
                enabled = true,
                onClick = {}
            )
            AnswerCard(
                label = "B",
                text = "Anjing",
                feedbackState = OptionFeedbackState.SELECTED,
                enabled = true,
                onClick = {}
            )
            AnswerCard(
                label = "C",
                text = "Ayam",
                feedbackState = OptionFeedbackState.CORRECT,
                enabled = false,
                onClick = {}
            )
            AnswerCard(
                label = "D",
                text = "Bebek",
                feedbackState = OptionFeedbackState.INCORRECT,
                enabled = false,
                onClick = {}
            )
        }
    }
}