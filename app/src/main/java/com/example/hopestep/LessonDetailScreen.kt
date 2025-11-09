package com.example.hopestep

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.hopestep.ui.theme.GradientEnd
import com.example.hopestep.ui.theme.GradientMiddle
import com.example.hopestep.ui.theme.GradientStart

@Composable
fun LessonDetailScreen(appViewModel: AppViewModel, navController: NavController) {
    val lesson by appViewModel.selectedLesson.collectAsState()
    val words by appViewModel.wordsForSelectedLesson.collectAsState()

    Scaffold {
        innerPadding ->
        lesson?.let { lessonData ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Заголовок урока
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            GradientStart.copy(alpha = 0.1f),
                                            GradientMiddle.copy(alpha = 0.15f),
                                            GradientEnd.copy(alpha = 0.1f)
                                        )
                                    )
                                )
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        GradientStart,
                                                        GradientMiddle
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lessonData.title,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = lessonData.description,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Список слов
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "📚 Слова урока (${words.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            words.forEach { word ->
                                WordItem(
                                    original = word.original,
                                    translation = word.translation,
                                    onSpeak = { appViewModel.speak(word.original) }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }

                // Режимы обучения
                item {
                    Text(
                        text = "🎯 Режимы обучения",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    LearningModeCard(
                        title = "Карточки",
                        description = "Изучайте слова с карточками",
                        icon = Icons.Default.PlayArrow,
                        gradientColors = listOf(
                            GradientStart.copy(alpha = 0.2f),
                            GradientMiddle.copy(alpha = 0.15f)
                        ),
                        onClick = { navController.navigate("flashcards") }
                    )
                }

                item {
                    LearningModeCard(
                        title = "Викторина",
                        description = "Проверьте свои знания",
                        icon = Icons.Default.Quiz,
                        gradientColors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ),
                        onClick = { navController.navigate("quiz") }
                    )
                }

                if (lessonData.isListening) {
                    item {
                        LearningModeCard(
                            title = "Аудирование 🎧",
                            description = "Тренируйте восприятие на слух",
                            icon = Icons.Default.Headphones,
                            gradientColors = listOf(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                            ),
                            onClick = { navController.navigate("listening_quiz") }
                        )
                    }
                }

                if (lessonData.isSpeaking) {
                    item {
                        LearningModeCard(
                            title = "Говорение 🎤",
                            description = "Практикуйте произношение",
                            icon = Icons.Default.Mic,
                            gradientColors = listOf(
                                androidx.compose.ui.graphics.Color(0xFFFF6B6B).copy(alpha = 0.2f),
                                androidx.compose.ui.graphics.Color(0xFFFF8E53).copy(alpha = 0.15f)
                            ),
                            onClick = { navController.navigate("speaking_quiz") }
                        )
                    }
                }

                if (lessonData.isSentenceBuilder) {
                    item {
                        LearningModeCard(
                            title = "Составление предложений 📝",
                            description = "Составьте правильное предложение",
                            icon = Icons.Default.Description,
                            gradientColors = listOf(
                                androidx.compose.ui.graphics.Color(0xFF4CAF50).copy(alpha = 0.2f),
                                androidx.compose.ui.graphics.Color(0xFF8BC34A).copy(alpha = 0.15f)
                            ),
                            onClick = { navController.navigate("sentence_builder_quiz") }
                        )
                    }
                }

                if (lessonData.isDialogue) {
                    item {
                        LearningModeCard(
                            title = "Диалоги 💬",
                            description = "Практикуйте разговорную речь",
                            icon = Icons.Default.ChatBubble,
                            gradientColors = listOf(
                                androidx.compose.ui.graphics.Color(0xFF2196F3).copy(alpha = 0.2f),
                                androidx.compose.ui.graphics.Color(0xFF03A9F4).copy(alpha = 0.15f)
                            ),
                            onClick = { navController.navigate("dialogue_quiz") }
                        )
                    }
                }

                if (lessonData.isWriting) {
                    item {
                        LearningModeCard(
                            title = "Письменный тест ✍️",
                            description = "Практикуйте написание слов",
                            icon = Icons.Default.Create,
                            gradientColors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            ),
                            onClick = { navController.navigate("writing_quiz") }
                        )
                    }
                }

                // Добавляем немного пространства снизу
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun WordItem(
    original: String,
    translation: String,
    onSpeak: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = original,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            FilledTonalButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Произнести",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun LearningModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    gradientColors: List<androidx.compose.ui.graphics.Color>,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
