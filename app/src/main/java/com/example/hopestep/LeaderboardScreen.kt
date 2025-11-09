package com.example.hopestep

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToFriends: () -> Unit
) {
    val currentUserId by appViewModel.userId.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    var leaderboardEntries by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }
    var currentUserEntry by remember { mutableStateOf<LeaderboardEntry?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(selectedTab, currentUserId) {
        isLoading = true
        leaderboardEntries = appViewModel.loadLeaderboard(selectedTab == 0, currentUserId)
        currentUserEntry = appViewModel.getCurrentUserLeaderboardEntry(currentUserId)
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Заголовок
        TopAppBar(
            title = {
                Text(
                    "Лидерборд",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                }
            },
            actions = {
                IconButton(onClick = onNavigateToFriends) {
                    Icon(Icons.Default.People, contentDescription = "Друзья")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Вкладки
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("🌍 Глобальный") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("👥 Друзья") }
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Топ-3 подиум
                if (leaderboardEntries.size >= 3) {
                    item {
                        PodiumCard(leaderboardEntries.take(3))
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Текущий пользователь (если не в топе)
                currentUserEntry?.let { entry ->
                    if (entry.rank > 3) {
                        item {
                            Text(
                                text = "Ваша позиция",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        item {
                            LeaderboardItemCard(entry, true)
                        }
                        item {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }

                // Остальной список (начиная с 4-го места)
                val remainingEntries = if (leaderboardEntries.size > 3) {
                    leaderboardEntries.drop(3)
                } else {
                    emptyList()
                }

                if (remainingEntries.isNotEmpty()) {
                    item {
                        Text(
                            text = "Остальные участники",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                itemsIndexed(remainingEntries) { _, entry ->
                    LeaderboardItemCard(entry, entry.isCurrentUser)
                }

                // Пустое состояние
                if (leaderboardEntries.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (selectedTab == 0) "🌟" else "👥",
                                    style = MaterialTheme.typography.displayLarge
                                )
                                Text(
                                    text = if (selectedTab == 0) "Пока никого нет" else "Добавьте друзей!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                if (selectedTab == 1) {
                                    Button(onClick = onNavigateToFriends) {
                                        Text("Найти друзей")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumCard(topThree: List<LeaderboardEntry>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFD700).copy(alpha = 0.15f),
                            Color(0xFFFFA500).copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // 2 место
                if (topThree.size >= 2) {
                    PodiumPosition(topThree[1], 2)
                }

                // 1 место (выше остальных)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset(y = (-16).dp)
                ) {
                    PodiumPosition(topThree[0], 1)
                }

                // 3 место
                if (topThree.size >= 3) {
                    PodiumPosition(topThree[2], 3)
                }
            }
        }
    }
}

@Composable
private fun PodiumPosition(entry: LeaderboardEntry, position: Int) {
    val (medal, color) = when (position) {
        1 -> "🥇" to Color(0xFFFFD700)
        2 -> "🥈" to Color(0xFFC0C0C0)
        3 -> "🥉" to Color(0xFFCD7F32)
        else -> "🏅" to MaterialTheme.colorScheme.primary
    }

    val size = when (position) {
        1 -> 100.dp
        else -> 80.dp
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Медаль
        Text(
            text = medal,
            style = MaterialTheme.typography.displayMedium
        )

        // Аватар
        Box(
            modifier = Modifier
                .size(size)
                .border(
                    width = 3.dp,
                    color = color,
                    shape = CircleShape
                )
                .padding(4.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getAvatarEmoji(entry.avatar),
                style = MaterialTheme.typography.displayLarge
            )
        }

        // Имя
        Text(
            text = entry.username,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.widthIn(max = 100.dp),
            textAlign = TextAlign.Center
        )

        // Уровень
        Text(
            text = "LVL ${entry.level}",
            style = MaterialTheme.typography.bodySmall,
            color = color,
            fontWeight = FontWeight.Bold
        )

        // XP
        Text(
            text = "${entry.totalXP} XP",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun LeaderboardItemCard(entry: LeaderboardEntry, highlight: Boolean) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = if (highlight) 6.dp else 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (highlight) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                GradientStart.copy(alpha = 0.1f),
                                GradientMiddle.copy(alpha = 0.15f),
                                GradientEnd.copy(alpha = 0.1f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Ранг
            Text(
                text = "#${entry.rank}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) GradientMiddle else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.width(50.dp)
            )

            // Аватар
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (highlight) GradientMiddle.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getAvatarEmoji(entry.avatar),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Имя и уровень
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.username,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (entry.isFriend) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Друг",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (entry.isCurrentUser) {
                        Text(
                            text = "Вы",
                            style = MaterialTheme.typography.bodySmall,
                            color = GradientMiddle,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GradientMiddle.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Уровень ${entry.level}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // XP
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.totalXP}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Warning
                )
                Text(
                    text = "XP",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

private fun getAvatarEmoji(avatarId: String): String {
    return when (avatarId) {
        "cat" -> "🐱"
        "dog" -> "🐶"
        "fox" -> "🦊"
        "panda" -> "🐼"
        "koala" -> "🐨"
        "lion" -> "🦁"
        "tiger" -> "🐯"
        "bear" -> "🐻"
        "rabbit" -> "🐰"
        "monkey" -> "🐵"
        else -> "😊"
    }
}

