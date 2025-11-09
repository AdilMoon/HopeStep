package com.example.hopestep

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hopestep.ui.theme.*

data class DialogueLine(
    val speaker: String,
    val text: String,
    val isUser: Boolean
)

data class DialogueQuestion(
    val context: List<DialogueLine>,
    val question: String,
    val options: List<String>,
    val correctAnswer: Int
)

@Composable
fun DialogueQuizScreen(
    appViewModel: AppViewModel,
    onComplete: () -> Unit
) {
    // Пример диалогов
    val dialogues = remember {
        listOf(
            DialogueQuestion(
                context = listOf(
                    DialogueLine("Clerk", "Hello! How can I help you?", false),
                    DialogueLine("You", "Hi! I'm looking for a book.", true)
                ),
                question = "Продавец спрашивает: \"What kind of book?\"",
                options = listOf(
                    "I want a mystery novel.",
                    "Yes, please.",
                    "No, thank you.",
                    "I don't know."
                ),
                correctAnswer = 0
            ),
            DialogueQuestion(
                context = listOf(
                    DialogueLine("Friend", "Are you free this weekend?", false)
                ),
                question = "Как ответить, если вы свободны?",
                options = listOf(
                    "No, I'm busy.",
                    "Yes, I have plans.",
                    "Yes, I'm free. Why?",
                    "Maybe next time."
                ),
                correctAnswer = 2
            )
        )
    }

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var showFeedback by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }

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
        LinearProgressIndicator(
            progress = { (currentQuestionIndex + 1) / dialogues.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = GradientMiddle
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (currentQuestionIndex < dialogues.size) {
            val currentDialogue = dialogues[currentQuestionIndex]

            // Диалог
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    currentDialogue.context.forEach { line ->
                        DialogueBubble(line)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Вопрос
            Text(
                text = currentDialogue.question,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Варианты ответов
            currentDialogue.options.forEachIndexed { index, option ->
                AnswerOption(
                    text = option,
                    isSelected = selectedAnswer == index,
                    isCorrect = showFeedback && index == currentDialogue.correctAnswer,
                    isWrong = showFeedback && selectedAnswer == index && index != currentDialogue.correctAnswer,
                    onClick = {
                        if (!showFeedback) {
                            selectedAnswer = index
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Кнопка проверки
            Button(
                onClick = {
                    if (selectedAnswer == currentDialogue.correctAnswer) score++
                    showFeedback = true
                },
                enabled = selectedAnswer != null && !showFeedback,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Проверить")
            }

            if (showFeedback) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        showFeedback = false
                        selectedAnswer = null
                        if (currentQuestionIndex < dialogues.size - 1) {
                            currentQuestionIndex++
                        } else {
                            onComplete()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (currentQuestionIndex < dialogues.size - 1) "Далее" else "Завершить")
                }
            }
        }
    }
}

@Composable
private fun DialogueBubble(line: DialogueLine) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (line.isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text(
                text = line.speaker,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (line.isUser) {
                            GradientMiddle.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun AnswerOption(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = when {
                isCorrect -> Success.copy(alpha = 0.2f)
                isWrong -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                isSelected -> GradientMiddle.copy(alpha = 0.1f)
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (isCorrect) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Success)
            } else if (isWrong) {
                Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

