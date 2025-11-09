package com.example.hopestep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AchievementsScreen(appViewModel: AppViewModel) {
    // Получаем набор ID разблокированных достижений
    val unlockedAchievementIds by appViewModel.unlockedAchievements.collectAsState()
    // Получаем полный список всех возможных достижений
    val allAchievements = AchievementManager.allAchievements
    
    val unlockedCount = unlockedAchievementIds.size
    val totalCount = allAchievements.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "Достижения",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Разблокировано: $unlockedCount из $totalCount 🏆",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        
        items(allAchievements) { achievement ->
            // Проверяем, разблокировано ли текущее достижение
            val isUnlocked = unlockedAchievementIds.contains(achievement.id)
            AchievementCard(achievement = achievement, isUnlocked = isUnlocked)
        }
    }
}
