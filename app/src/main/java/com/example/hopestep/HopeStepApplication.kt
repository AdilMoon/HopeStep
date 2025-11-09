package com.example.hopestep

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class HopeStepApplication : Application() {
    // Создаем CoroutineScope, который будет жить столько же, сколько и приложение
    private val applicationScope = CoroutineScope(SupervisorJob())

    // Ленивая инициализация: база данных будет создана только при первом обращении к ней
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this, applicationScope) }
    
    // Репозиторий для доступа к данным
    val repository: AppRepository by lazy { AppRepository(database.appDao()) }
}
