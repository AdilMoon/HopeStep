package com.example.hopestep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ReviewScreen(appViewModel: AppViewModel, onReviewComplete: () -> Unit) {
    val wordsForReview by appViewModel.wordsForReview.collectAsState()
    var currentIndex by remember { mutableStateOf(0) }
    var showTranslation by remember { mutableStateOf(false) }

    if (wordsForReview.isEmpty() || currentIndex >= wordsForReview.size) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Слова для повторения закончились!", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onReviewComplete) {
                    Text("Отлично!")
                }
            }
        }
        return
    }

    val currentWord = wordsForReview[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Карточка со словом
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = currentWord.originalWord, style = MaterialTheme.typography.displaySmall)
                    IconButton(onClick = { appViewModel.speak(currentWord.originalWord) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Озвучить")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (showTranslation) {
                    Text(text = currentWord.translatedWord, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Button(onClick = { showTranslation = true }) {
                        Text("Показать перевод")
                    }
                }
            }
        }

        // Кнопки для оценки
        if (showTranslation) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        appViewModel.processWordReview(currentWord, ReviewQuality.AGAIN)
                        showTranslation = false
                        currentIndex++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f))
                ) {
                    Text("Не помню")
                }
                Button(
                    onClick = {
                        appViewModel.processWordReview(currentWord, ReviewQuality.HARD)
                        showTranslation = false
                        currentIndex++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue.copy(alpha = 0.7f))
                ) {
                    Text("Трудно")
                }
                Button(
                    onClick = {
                        appViewModel.processWordReview(currentWord, ReviewQuality.GOOD)
                        showTranslation = false
                        currentIndex++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                ) {
                    Text("Помню")
                }
            }
        }
    }
}
