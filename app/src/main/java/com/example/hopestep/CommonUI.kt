package com.example.hopestep

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ContinueLearningCard(lesson: Lesson, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Продолжить обучение", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Урок: ${lesson.title}", style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Продолжить")
        }
    }
}

@Composable
fun ReviewPromptCard(count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Повторение - мать учения!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("У вас $count слов для повторения.", style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Default.Sync, contentDescription = "Повторить", modifier = Modifier.size(40.dp))
        }
    }
}

// ИСПРАВЛЕНИЕ: Добавляем цвет для неразблокированных достижений
@Composable
fun AchievementCard(achievement: Achievement, isUnlocked: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 4.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = achievement.icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = if (isUnlocked) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    Color.Gray.copy(alpha = 0.4f)
                }
            )
            Spacer(modifier = Modifier.padding(horizontal = 16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        Color.Gray
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    } else {
                        Color.Gray.copy(alpha = 0.5f)
                    }
                )
                if (isUnlocked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✓ Разблокировано",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun LevelProgressCard(levelProgress: LevelProgress, totalXP: Int) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = "Уровень", tint = Color(0xFFFFD700))
                Text(" Уровень ${levelProgress.level}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Опыт: $totalXP XP", style = MaterialTheme.typography.bodyMedium)
            Text("До следующего уровня: ${levelProgress.xpForNextLevel - levelProgress.xpInCurrentLevel} XP", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            val animatedProgress by animateFloatAsState(
                targetValue = levelProgress.progress, 
                animationSpec = tween(1000),
                label = "LevelProgressAnimation"
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )
        }
    }
}

@Composable
fun StreakCard(streak: Int) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocalFireDepartment, contentDescription = "Ударный режим", tint = Color.Red, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Text("Ударный режим: $streak дней", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DailyGoalCard(isCompleted: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val iconColor = if (isCompleted) Color(0xFF4CAF50) else Color.Gray
            Icon(Icons.Default.CheckCircle, contentDescription = "Цель", tint = iconColor, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Text(if (isCompleted) "Ежедневная цель достигнута!" else "Ежедневная цель не выполнена", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
