package com.example.hopestep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun LessonResultsScreen(
    navController: NavController,
    viewModel: AppViewModel
) {
    val result by viewModel.lessonResult.collectAsState()

    Scaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (result == null) {
                Text("Подсчет результатов...")
                Spacer(modifier = Modifier.height(16.dp))
                CircularProgressIndicator()
            } else {
                // Этот блок будет показан, как только `result` получит значение.
                Text("Урок пройден!", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(32.dp))
                Text("Ваши награды:", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text("+${result?.xpGained ?: 0} XP", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("+${result?.crystalsGained ?: 0} кристаллов", style = MaterialTheme.typography.titleMedium)

                result?.newlyUnlockedAchievement?.let {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Новое достижение!", style = MaterialTheme.typography.titleLarge)
                    Text(it.name, style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = {
                    viewModel.clearLessonResult()
                    navController.popBackStack()
                }) {
                    Text("Продолжить")
                }
            }
        }
    }
}