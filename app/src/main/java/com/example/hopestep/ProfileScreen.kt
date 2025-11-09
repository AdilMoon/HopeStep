package com.example.hopestep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen(
    appViewModel: AppViewModel,
    onLogout: () -> Unit,
    onNavigateToStatistics: () -> Unit = {},
    onNavigateToThemes: () -> Unit = {}
) {
    val totalXP by appViewModel.totalXP.collectAsState()
    val streakCount by appViewModel.streakCount.collectAsState()
    val levelProgress by appViewModel.levelProgress.collectAsState()
    val themeSetting by appViewModel.themeSetting.collectAsState()
    val username by appViewModel.username.collectAsState()
    val crystals by appViewModel.crystals.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Профиль", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Text(username ?: "Гость", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatCard(icon = Icons.Default.Star, title = "Уровень", value = levelProgress.level.toString())
            StatCard(icon = Icons.Default.BarChart, title = "Опыт", value = totalXP.toString())
            StatCard(icon = Icons.Default.LocalFireDepartment, title = "Ударный режим", value = "$streakCount дней")
        }

        Spacer(modifier = Modifier.height(16.dp))
        StatCard(icon = Icons.Default.Diamond, title = "Кристаллы", value = crystals.toString())
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Темная тема")
            Switch(
                checked = themeSetting == ThemeSetting.DARK,
                onCheckedChange = { isChecked ->
                    appViewModel.setTheme(if (isChecked) ThemeSetting.DARK else ThemeSetting.LIGHT)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToStatistics,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Детальная статистика")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNavigateToThemes,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Темы оформления")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Выйти")
        }
    }
}

@Composable
fun StatCard(icon: ImageVector, title: String, value: String) {
    Card(
        modifier = Modifier.padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
