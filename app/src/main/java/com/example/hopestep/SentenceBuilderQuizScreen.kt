package com.example.hopestep

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hopestep.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SentenceBuilderQuizScreen(
    appViewModel: AppViewModel,
    onComplete: () -> Unit
) {
    val words by appViewModel.wordsForSelectedLesson.collectAsState()
    
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var availableWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var correctAnswer by remember { mutableStateOf("") }
    var showFeedback by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }

    LaunchedEffect(currentQuestionIndex) {
        if (currentQuestionIndex < words.size) {
            val currentWord = words[currentQuestionIndex]
            // Создаем предложение с этим словом
            val sentence = "I want to learn ${currentWord.translation}."
            correctAnswer = sentence
            
            // Разбиваем на слова и перемешиваем
            val wordsList = sentence.split(" ").shuffled()
            availableWords = wordsList
            selectedWords = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(20.dp)
    ) {
        // Прогресс
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${currentQuestionIndex + 1}/${words.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { if (words.isNotEmpty()) (currentQuestionIndex + 1) / words.size.toFloat() else 0f },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = GradientMiddle
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Инструкция
        Text(
            text = "Составьте предложение:",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (currentQuestionIndex < words.size) {
            val currentWord = words[currentQuestionIndex]
            Text(
                text = "\"Я хочу изучить ${currentWord.translation}\"",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = GradientMiddle,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Область для составленного предложения
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = if (selectedWords.isEmpty()) Alignment.Center else Alignment.TopStart
            ) {
                if (selectedWords.isEmpty()) {
                    Text(
                        text = "Нажмите на слова ниже",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectedWords.chunked(4).forEach { chunk ->
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(chunk) { word ->
                                    WordChip(
                                        word = word,
                                        isSelected = true,
                                        onClick = {
                                            selectedWords = selectedWords - word
                                            availableWords = availableWords + word
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Доступные слова
        Text(
            text = "Доступные слова:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            availableWords.chunked(3).forEach { chunk ->
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chunk) { word ->
                        WordChip(
                            word = word,
                            isSelected = false,
                            onClick = {
                                selectedWords = selectedWords + word
                                availableWords = availableWords - word
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Кнопка проверки
        Button(
            onClick = {
                val userAnswer = selectedWords.joinToString(" ")
                isCorrect = userAnswer.equals(correctAnswer, ignoreCase = true)
                if (isCorrect) score++
                showFeedback = true
            },
            enabled = selectedWords.isNotEmpty() && !showFeedback,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Проверить", style = MaterialTheme.typography.titleMedium)
        }

        // Обратная связь
        AnimatedVisibility(
            visible = showFeedback,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            SentenceFeedbackCard(
                isCorrect = isCorrect,
                correctAnswer = correctAnswer,
                onNext = {
                    showFeedback = false
                    if (currentQuestionIndex < words.size - 1) {
                        currentQuestionIndex++
                    } else {
                        appViewModel.markLessonAsCompleted(0, onComplete)
                    }
                }
            )
        }
    }
}

@Composable
private fun WordChip(
    word: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.95f,
        animationSpec = spring(dampingRatio = 0.5f)
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            GradientStart.copy(alpha = 0.3f),
                            GradientMiddle.copy(alpha = 0.3f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) GradientMiddle else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = word,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun SentenceFeedbackCard(
    isCorrect: Boolean,
    correctAnswer: String,
    onNext: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isCorrect) Success.copy(alpha = 0.15f) else Error.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (isCorrect) Success else Error,
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCorrect) "Правильно! ✨" else "Неправильно",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isCorrect) Success else Error,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isCorrect) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Правильный ответ: $correctAnswer",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Продолжить", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

