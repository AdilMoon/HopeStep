package com.example.hopestep

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hopestep.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SpeakingQuizScreen(appViewModel: AppViewModel, onQuizComplete: () -> Unit) {
    val context = LocalContext.current
    val words by appViewModel.wordsForSelectedLesson.collectAsState()
    val lesson by appViewModel.selectedLesson.collectAsState()
    val allLanguages by appViewModel.allLanguages.collectAsState()
    val selectedLanguage = lesson?.let { l -> allLanguages.find { it.id == l.languageId } }

    var currentIndex by remember { mutableStateOf(0) }
    var correctAnswers by remember { mutableStateOf(0) }
    var isChecked by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(false) }
    
    val speechRecognitionManager = remember { SpeechRecognitionManager(context) }
    val recognitionState by speechRecognitionManager.recognitionState.collectAsState()
    val recognizedText by speechRecognitionManager.recognizedText.collectAsState()

    // Запрос разрешения на микрофон
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognitionManager.destroy()
        }
    }

    if (words.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Загрузка...",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }

    if (!hasPermission) {
        PermissionRequiredScreen(onRequestPermission = {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        })
        return
    }

    if (currentIndex >= words.size) {
        SpeakingResultsScreen(
            correctAnswers = correctAnswers,
            totalQuestions = words.size,
            onComplete = {
                lesson?.id?.let { appViewModel.markLessonAsCompleted(it, onQuizComplete) }
            }
        )
        return
    }

    val currentWord = words[currentIndex]
    val progress = (currentIndex + 1).toFloat() / words.size
    val languageCode = selectedLanguage?.let { 
        SpeechRecognitionManager.getLanguageCode(it.localeCode)
    } ?: "en-US"

    // Проверка правильности ответа
    LaunchedEffect(recognizedText) {
        if (recognizedText != null && !isChecked) {
            delay(500) // Небольшая задержка для плавности
            val isCorrect = recognizedText!!.lowercase().trim() == currentWord.original.lowercase().trim()
            if (isCorrect) {
                correctAnswers++
            }
            isChecked = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Прогресс-бар
        ProgressSection(
            currentIndex = currentIndex,
            totalQuestions = words.size,
            correctAnswers = correctAnswers,
            progress = progress
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Карточка с заданием
        TaskCard(translation = currentWord.translation)

        Spacer(modifier = Modifier.height(32.dp))

        // Микрофон и анимация
        MicrophoneSection(
            recognitionState = recognitionState,
            isChecked = isChecked,
            onStartListening = {
                if (!isChecked) {
                    speechRecognitionManager.startListening(languageCode)
                }
            },
            onStopListening = {
                speechRecognitionManager.stopListening()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Распознанный текст и обратная связь
        AnimatedVisibility(
            visible = recognizedText != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RecognizedTextCard(
                    recognizedText = recognizedText ?: "",
                    isChecked = isChecked,
                    isCorrect = recognizedText?.lowercase()?.trim() == currentWord.original.lowercase().trim()
                )
                
                if (isChecked) {
                    Spacer(modifier = Modifier.height(16.dp))
                    FeedbackCard(
                        isCorrect = recognizedText?.lowercase()?.trim() == currentWord.original.lowercase().trim(),
                        correctAnswer = currentWord.original
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Кнопки действий
        ActionButtons(
            isChecked = isChecked,
            recognizedText = recognizedText,
            onNext = {
                currentIndex++
                isChecked = false
                speechRecognitionManager.reset()
            },
            onSkip = {
                currentIndex++
                isChecked = false
                speechRecognitionManager.reset()
            }
        )
    }
}

@Composable
private fun ProgressSection(
    currentIndex: Int,
    totalQuestions: Int,
    correctAnswers: Int,
    progress: Float
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Вопрос ${currentIndex + 1}/$totalQuestions",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            Text(
                text = "$correctAnswers правильных",
                style = MaterialTheme.typography.bodyMedium,
                color = Success,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = GradientMiddle,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun TaskCard(translation: String) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎤 Произнесите слово",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = translation,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Как это будет на другом языке?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MicrophoneSection(
    recognitionState: SpeechRecognitionManager.RecognitionState,
    isChecked: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    val isListening = recognitionState is SpeechRecognitionManager.RecognitionState.Listening
    val scale by animateFloatAsState(
        targetValue = if (isListening) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )

    val rotation by animateFloatAsState(
        targetValue = if (isListening) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(if (isListening) scale else 1f),
            contentAlignment = Alignment.Center
        ) {
            // Внешнее кольцо (анимация при прослушивании)
            if (isListening) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GradientStart.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Кнопка микрофона
            FilledIconButton(
                onClick = {
                    if (!isChecked) {
                        if (isListening) {
                            onStopListening()
                        } else {
                            onStartListening()
                        }
                    }
                },
                modifier = Modifier.size(100.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = when (recognitionState) {
                        is SpeechRecognitionManager.RecognitionState.Listening -> Error
                        is SpeechRecognitionManager.RecognitionState.Processing -> Warning
                        is SpeechRecognitionManager.RecognitionState.Success -> Success
                        is SpeechRecognitionManager.RecognitionState.Error -> Error
                        else -> MaterialTheme.colorScheme.primary
                    },
                    disabledContainerColor = MaterialTheme.colorScheme.outline
                ),
                enabled = !isChecked
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = if (isListening) "Остановить" else "Начать запись",
                    modifier = Modifier.size(56.dp),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Статус
        Text(
            text = when (recognitionState) {
                is SpeechRecognitionManager.RecognitionState.Idle -> 
                    if (isChecked) "Проверено" else "Нажмите, чтобы говорить"
                is SpeechRecognitionManager.RecognitionState.Listening -> "Слушаю... 👂"
                is SpeechRecognitionManager.RecognitionState.Processing -> "Обрабатываю... ⚙️"
                is SpeechRecognitionManager.RecognitionState.Success -> "Распознано! ✓"
                is SpeechRecognitionManager.RecognitionState.Error -> 
                    "Ошибка: ${(recognitionState as SpeechRecognitionManager.RecognitionState.Error).message}"
            },
            style = MaterialTheme.typography.titleMedium,
            color = when (recognitionState) {
                is SpeechRecognitionManager.RecognitionState.Error -> Error
                is SpeechRecognitionManager.RecognitionState.Success -> Success
                else -> MaterialTheme.colorScheme.onBackground
            },
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RecognizedTextCard(
    recognizedText: String,
    isChecked: Boolean,
    isCorrect: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (isChecked) {
                    if (isCorrect) Success else Error
                } else {
                    MaterialTheme.colorScheme.outline
                },
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) {
                if (isCorrect) Success.copy(alpha = 0.15f) else Error.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Вы сказали:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = recognizedText,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeedbackCard(
    isCorrect: Boolean,
    correctAnswer: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                color = if (isCorrect) Success else Error,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect)
                Success.copy(alpha = 0.15f)
            else
                Error.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                contentDescription = null,
                tint = if (isCorrect) Success else Error,
                modifier = Modifier.size(32.dp)
            )
            Column {
                Text(
                    text = if (isCorrect) "Отлично! 🎉" else "Попробуйте еще раз",
                    style = MaterialTheme.typography.titleMedium,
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
    }
}

@Composable
private fun ActionButtons(
    isChecked: Boolean,
    recognizedText: String?,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isChecked && recognizedText == null) {
            Button(
                onClick = onSkip,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Пропустить",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isChecked) {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GradientMiddle
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Далее",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PermissionRequiredScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Требуется разрешение",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Для режима говорения необходим доступ к микрофону",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onRequestPermission,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "Предоставить разрешение",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SpeakingResultsScreen(
    correctAnswers: Int,
    totalQuestions: Int,
    onComplete: () -> Unit
) {
    val percentage = (correctAnswers.toFloat() / totalQuestions * 100).toInt()
    val isExcellent = percentage >= 80

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GradientStart.copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(
                    if (isExcellent)
                        Brush.linearGradient(
                            colors = listOf(GradientStart, GradientMiddle)
                        )
                    else
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = if (isExcellent) "Отлично!" else "Хорошая работа!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ваш результат",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$correctAnswers из $totalQuestions",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (isExcellent) Success else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GradientMiddle
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "Завершить",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

