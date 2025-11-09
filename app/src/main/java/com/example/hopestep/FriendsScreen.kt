package com.example.hopestep

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hopestep.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit
) {
    val friends by appViewModel.getFriends().collectAsState(initial = emptyList())
    val pendingRequests by appViewModel.getPendingRequests().collectAsState(initial = emptyList())
    
    var showAddDialog by remember { mutableStateOf(false) }
    var friendUsername by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Заголовок
        TopAppBar(
            title = {
                Text(
                    "Друзья",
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
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Добавить друга")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Счетчик друзей
            item {
                FriendsCountCard(friends.size)
            }

            // Ожидающие запросы
            if (pendingRequests.isNotEmpty()) {
                item {
                    Text(
                        text = "Входящие запросы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(pendingRequests, key = { it.friendUserId }) { request ->
                    PendingRequestCard(request, appViewModel)
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Список друзей
            if (friends.isNotEmpty()) {
                item {
                    Text(
                        text = "Мои друзья (${friends.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(friends, key = { it.friendUserId }) { friend ->
                    FriendCard(friend, appViewModel)
                }
            } else {
                item {
                    EmptyFriendsState { showAddDialog = true }
                }
            }
        }
    }

    // Диалог добавления друга
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить друга") },
            text = {
                Column {
                    Text("Введите имя пользователя:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = friendUsername,
                        onValueChange = { friendUsername = it },
                        placeholder = { Text("Имя пользователя") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (friendUsername.isNotBlank()) {
                            appViewModel.addFriend(friendUsername)
                            friendUsername = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Добавить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun FriendsCountCard(count: Int) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color(0xFFFF6B6B).copy(alpha = 0.15f),
                            androidx.compose.ui.graphics.Color(0xFFFF8E53).copy(alpha = 0.2f),
                            androidx.compose.ui.graphics.Color(0xFFFFD93D).copy(alpha = 0.15f)
                        )
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.People,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = GradientMiddle
                )
                Column {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GradientMiddle
                    )
                    Text(
                        text = "Друзей",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendCard(friend: Friend, appViewModel: AppViewModel) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Аватар
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GradientStart.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getAvatarEmoji(friend.friendAvatar),
                    style = MaterialTheme.typography.displaySmall
                )
            }

            // Информация
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.friendUsername,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Уровень ${friend.friendLevel} • ${friend.friendXP} XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Кнопка удаления
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить из друзей",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить из друзей?") },
            text = { Text("Вы уверены, что хотите удалить ${friend.friendUsername} из друзей?") },
            confirmButton = {
                Button(
                    onClick = {
                        appViewModel.removeFriend(friend)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun PendingRequestCard(request: Friend, appViewModel: AppViewModel) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Warning.copy(alpha = 0.1f))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Аватар
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Warning.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getAvatarEmoji(request.friendAvatar),
                    style = MaterialTheme.typography.displaySmall
                )
            }

            // Информация
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.friendUsername,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Хочет добавить вас в друзья",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Кнопки
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { /* Accept */ },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Success.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Принять", tint = Success)
                }
                IconButton(
                    onClick = { appViewModel.removeFriend(request) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Отклонить", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyFriendsState(onAddClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "👥",
                style = MaterialTheme.typography.displayLarge
            )
            Text(
                text = "У вас пока нет друзей",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Добавьте друзей, чтобы соревноваться вместе!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Button(onClick = onAddClick) {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Добавить друга")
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

