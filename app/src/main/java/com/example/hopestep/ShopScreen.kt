package com.example.hopestep

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class ShopItem(val id: String, val name: String, val description: String, val price: Int)

val shopItems = listOf(
    ShopItem("streak_freeze", "Заморозка серии", "Сохраните ударный режим, если пропустите день.", 50),
    ShopItem("xp_doubler", "Удвоение опыта", "Получайте в два раза больше опыта в течение 20 минут.", 100)
)

@Composable
fun ShopScreen(appViewModel: AppViewModel) {
    val crystals by appViewModel.crystals.collectAsState()
    val hasStreakFreeze by appViewModel.hasStreakFreeze.collectAsState()
    val isXpDoublerActive by appViewModel.isXpDoublerActive.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Магазин", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Diamond, contentDescription = "Кристаллы")
            Text("$crystals", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(shopItems) {
                val isAffordable = crystals >= it.price
                val isAlreadyOwned = when (it.id) {
                    "streak_freeze" -> hasStreakFreeze
                    "xp_doubler" -> isXpDoublerActive
                    else -> false
                }
                ShopItemCard(item = it, isEnabled = isAffordable && !isAlreadyOwned, onBuyClick = {
                    appViewModel.purchaseItem(it)
                })
            }
        }
    }
}

@Composable
fun ShopItemCard(item: ShopItem, isEnabled: Boolean, onBuyClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Цена: ${item.price}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                Button(onClick = onBuyClick, enabled = isEnabled) {
                    Text(if (isEnabled) "Купить" else "Куплено")
                }
            }
        }
    }
}
