package com.example.hopestep

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(private val repository: AppRepository, application: Application) : ViewModel() {

    private val sharedPreferences = application.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val ttsManager: TextToSpeechManager = TextToSpeechManager(application)

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _lessonResult = MutableStateFlow<LessonCompletionResult?>(null)
    val lessonResult = _lessonResult.asStateFlow()

    // StateFlows initialized with default values
    private val _totalXP = MutableStateFlow(0)
    val totalXP: StateFlow<Int> = _totalXP.asStateFlow()

    private val _streakCount = MutableStateFlow(0)
    val streakCount: StateFlow<Int> = _streakCount.asStateFlow()

    private val _isGoalCompletedToday = MutableStateFlow(false)
    val isGoalCompletedToday: StateFlow<Boolean> = _isGoalCompletedToday.asStateFlow()

    private val _unlockedAchievements = MutableStateFlow<Set<String>>(emptySet())
    val unlockedAchievements: StateFlow<Set<String>> = _unlockedAchievements.asStateFlow()

    private val _themeSetting = MutableStateFlow(ThemeSetting.SYSTEM)
    val themeSetting: StateFlow<ThemeSetting> = _themeSetting.asStateFlow()

    private val _crystals = MutableStateFlow(0)
    val crystals: StateFlow<Int> = _crystals.asStateFlow()

    private val _hasStreakFreeze = MutableStateFlow(false)
    val hasStreakFreeze: StateFlow<Boolean> = _hasStreakFreeze.asStateFlow()

    private val _isXpDoublerActive = MutableStateFlow(false)
    val isXpDoublerActive: StateFlow<Boolean> = _isXpDoublerActive.asStateFlow()

    val levelProgress: StateFlow<LevelProgress> = _totalXP.map { xp ->
        LevelManager.calculateLevelProgress(xp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LevelManager.calculateLevelProgress(_totalXP.value))

    // --- AUTH STATE ---
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username.asStateFlow()

    private val _userId = MutableStateFlow<Int?>(null)
    val userId: StateFlow<Int?> = _userId.asStateFlow()

    // Daily Quests
    private val dailyQuestManager = DailyQuestManager(application)
    val dailyQuests: StateFlow<List<DailyQuest>> = _userId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else repository.getDailyQuestsForUser(uid, dailyQuestManager.getTodayDate())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Statistics
    private val _aggregatedStatistics = MutableStateFlow<AggregatedStatistics?>(null)
    val aggregatedStatistics: StateFlow<AggregatedStatistics?> = _aggregatedStatistics.asStateFlow()

    private val _weeklyGoal = MutableStateFlow<WeeklyGoal?>(null)
    val weeklyGoal: StateFlow<WeeklyGoal?> = _weeklyGoal.asStateFlow()

    // --- Repository Flows ---
    val completedLessonsCount: StateFlow<Int> = repository.getCompletedLessonsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val languageStatistics: StateFlow<List<LanguageStatistics>> = repository.getLanguagesStatistics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wordsForReview: StateFlow<List<ReviewWord>> = repository.getWordsForReview(ReviewManager.getToday())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Selection States ---
    private val _selectedLanguageId = MutableStateFlow<Int?>(null)
    private val _selectedLessonId = MutableStateFlow<Int?>(null)

    // NEW FLOW: Last visited lesson
    private val _lastVisitedLessonId = MutableStateFlow<Int?>(null)
    val lastVisitedLesson: StateFlow<Lesson?> = _lastVisitedLessonId.flatMapLatest { lessonId ->
        if (lessonId == null) flowOf(null) else repository.getLessonById(lessonId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allLanguages: StateFlow<List<Language>> = repository.getAllLanguages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonsForSelectedLanguage: StateFlow<List<Lesson>> = _selectedLanguageId.flatMapLatest { langId ->
        if (langId == null) flowOf(emptyList()) else repository.getLessonsForLanguage(langId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLesson: StateFlow<Lesson?> = _selectedLessonId.flatMapLatest { lessonId ->
        if (lessonId == null) flowOf(null) else repository.getLessonById(lessonId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val wordsForSelectedLesson: StateFlow<List<Word>> = _selectedLessonId.flatMapLatest { lessonId ->
        if (lessonId == null) flowOf(emptyList()) else repository.getWordsForLesson(lessonId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadInitialData()
    }

    private fun showSnackbar(message: String) {
        viewModelScope.launch {
            _snackbarMessage.emit(message)
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _totalXP.value = XPManager.getXP(sharedPreferences)
            _streakCount.value = StreakManager.getStreak(sharedPreferences)
            _isGoalCompletedToday.value = DailyGoalManager.isGoalCompletedToday(sharedPreferences)
            _unlockedAchievements.value = AchievementManager.getUnlockedAchievements(sharedPreferences)
            _themeSetting.value = ThemeManager.getThemeSetting(sharedPreferences)
            _crystals.value = ShopManager.getCrystals(sharedPreferences)
            _hasStreakFreeze.value = ShopManager.hasStreakFreeze(sharedPreferences)
            _isXpDoublerActive.value = ShopManager.isXpDoublerActive(sharedPreferences)
            _isLoggedIn.value = sharedPreferences.getBoolean("isLoggedIn", false)
            _username.value = sharedPreferences.getString("username", null)
            _userId.value = sharedPreferences.getInt("userId", 0).takeIf { it != 0 }
            _lastVisitedLessonId.value = LastLessonManager.getLastLessonId(sharedPreferences)
        }
    }

    private fun checkForNewAchievements(): Achievement? {
        val oldAchievements = _unlockedAchievements.value
        AchievementManager.checkAndUnlockAchievements(sharedPreferences, completedLessonsCount.value, streakCount.value, levelProgress.value.level)
        val newAchievements = AchievementManager.getUnlockedAchievements(sharedPreferences)
        if (newAchievements.size > oldAchievements.size) {
            val newId = (newAchievements - oldAchievements).first()
            _unlockedAchievements.value = newAchievements
            return AchievementManager.allAchievements.find { it.id == newId }
        }
        return null
    }

    fun markLessonAsCompleted(lessonId: Int, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            val lesson = repository.getLessonById(lessonId).firstOrNull() ?: return@launch
            if (lesson.isCompleted) {
                onComplete?.invoke()
                return@launch
            }

            repository.markLessonAsCompleted(lessonId)

            val words = repository.getWordsForLesson(lessonId).firstOrNull() ?: emptyList()
            val reviewWords = ReviewManager.createReviewWords(words)
            if (reviewWords.isNotEmpty()) {
                repository.addWordsToReview(reviewWords)
            }

            var xpGained = 10
            var crystalsGained = 1

            if (!_isGoalCompletedToday.value) {
                DailyGoalManager.markGoalAsCompleted(sharedPreferences)
                _isGoalCompletedToday.value = true
                xpGained += 5
                crystalsGained += 2
            }

            val oldStreak = _streakCount.value
            StreakManager.updateStreak(sharedPreferences)
            val newStreak = StreakManager.getStreak(sharedPreferences)
            _streakCount.value = newStreak
            if (newStreak > oldStreak) {
                xpGained += 20
                crystalsGained += 5
            }

            addXP(xpGained)
            addCrystals(crystalsGained)

            val newAchievement = checkForNewAchievements()
            if (newAchievement != null) {
                xpGained += 50 // Bonus for achievement
                addXP(50)
            }

            _lessonResult.value = LessonCompletionResult(xpGained, crystalsGained, newAchievement)
            onComplete?.invoke()
        }
    }

    fun clearLessonResult() {
        _lessonResult.value = null
    }

    fun processWordReview(word: ReviewWord, quality: ReviewQuality) {
        viewModelScope.launch {
            val updatedWord = SpacedRepetitionManager.calculateNextReview(word, quality)
            repository.updateReviewWord(updatedWord)

            when (quality) {
                ReviewQuality.GOOD -> addXP(3)
                ReviewQuality.HARD -> addXP(1)
                ReviewQuality.AGAIN -> addXP(0)
            }
        }
    }

    fun purchaseItem(item: ShopItem) {
        if (item.id == "streak_freeze" && hasStreakFreeze.value) {
            showSnackbar("У вас уже есть заморозка серии")
            return
        }
        if (item.id == "xp_doubler" && isXpDoublerActive.value) {
            showSnackbar("Двойной опыт уже активен")
            return
        }

        val success = ShopManager.spendCrystals(sharedPreferences, item.price)
        if (success) {
            _crystals.value = ShopManager.getCrystals(sharedPreferences)
            when (item.id) {
                "streak_freeze" -> {
                    ShopManager.activateStreakFreeze(sharedPreferences)
                    _hasStreakFreeze.value = true
                    showSnackbar("Заморозка серии куплена!")
                }
                "xp_doubler" -> {
                    ShopManager.activateXpDoubler(sharedPreferences)
                    _isXpDoublerActive.value = true
                    showSnackbar("Двойной опыт активирован!")
                }
            }
        } else {
            showSnackbar("Недостаточно кристаллов")
        }
    }

    fun setTheme(theme: ThemeSetting) {
        ThemeManager.setThemeSetting(sharedPreferences, theme)
        _themeSetting.value = theme
    }

    fun selectLanguage(languageId: Int) { _selectedLanguageId.value = languageId }

    fun selectLesson(lessonId: Int) {
        _selectedLessonId.value = lessonId
        LastLessonManager.setLastLessonId(sharedPreferences, lessonId)
        _lastVisitedLessonId.value = lessonId
    }

    private fun addXP(points: Int) {
        if (points <= 0) return
        XPManager.addXP(sharedPreferences, points)
        _totalXP.value = XPManager.getXP(sharedPreferences)
    }

    private fun addCrystals(amount: Int) {
        ShopManager.addCrystals(sharedPreferences, amount)
        _crystals.value = ShopManager.getCrystals(sharedPreferences)
    }

    fun speak(text: String) {
        viewModelScope.launch {
            val langId = selectedLesson.value?.languageId ?: _selectedLanguageId.value ?: return@launch
            val language = allLanguages.value.find { it.id == langId } ?: return@launch
            val locale = Locale.forLanguageTag(language.localeCode)
            ttsManager.speak(text, locale)
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user != null && user.passwordHash == hashPassword(pass)) {
                with(sharedPreferences.edit()) {
                    putBoolean("isLoggedIn", true)
                    putString("username", user.username)
                    putInt("userId", user.id)
                    apply()
                }
                _isLoggedIn.value = true
                _loginError.value = null
                _username.value = user.username
                _userId.value = user.id
            } else {
                _loginError.value = "Неверный email или пароль"
            }
        }
    }

    fun register(username: String, email: String, pass: String) {
        viewModelScope.launch {
            if (repository.getUserByEmail(email) != null) {
                _loginError.value = "Пользователь с таким email уже существует"
                return@launch
            }
            val user = User(username = username, email = email, passwordHash = hashPassword(pass))
            repository.insertUser(user)
            val insertedUser = repository.getUserByEmail(email)
            with(sharedPreferences.edit()) {
                putBoolean("isLoggedIn", true)
                putString("username", username)
                putInt("userId", insertedUser?.id ?: 0)
                apply()
            }
            _isLoggedIn.value = true
            _loginError.value = null
            _username.value = username
            _userId.value = insertedUser?.id
        }
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun logout() {
        with(sharedPreferences.edit()) {
            putBoolean("isLoggedIn", false)
            remove("username")
            remove("userId")
            apply()
        }
        _isLoggedIn.value = false
        _username.value = null
        _userId.value = null
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    // --- FRIENDS ---
    fun getFriends(): Flow<List<Friend>> {
        val uid = _userId.value ?: return flowOf(emptyList())
        return repository.getFriendsForUser(uid)
    }

    fun getPendingRequests(): Flow<List<Friend>> {
        val uid = _userId.value ?: return flowOf(emptyList())
        return repository.getPendingFriendRequests(uid)
    }

    fun addFriend(username: String) {
        viewModelScope.launch {
            val uid = _userId.value ?: return@launch
            // For now, just show a snackbar. In real app, would search for user by username
            showSnackbar("Запрос на добавление в друзья отправлен: $username")
        }
    }

    fun removeFriend(friend: Friend) {
        viewModelScope.launch {
            repository.deleteFriend(friend.id)
            showSnackbar("Друг удален")
        }
    }

    // --- LEADERBOARD ---
    suspend fun loadLeaderboard(isGlobal: Boolean, currentUserId: Int?): List<LeaderboardEntry> {
        val uid = currentUserId ?: return emptyList()

        val leaderboardData = if (isGlobal) {
            repository.getTopUsers(50)
        } else {
            repository.getFriendsLeaderboard(uid)
        }

        return leaderboardData.mapIndexed { index, userData ->
            LeaderboardEntry(
                userId = userData.userId,
                username = userData.username,
                level = LevelManager.getLevelFromXP(userData.totalXP),
                totalXP = userData.totalXP,
                avatar = userData.avatar,
                rank = index + 1,
                isFriend = !isGlobal,
                isCurrentUser = userData.userId == uid
            )
        }
    }

    suspend fun getCurrentUserLeaderboardEntry(currentUserId: Int?): LeaderboardEntry? {
        val uid = currentUserId ?: return null
        val userData = repository.getUserLeaderboardData(uid) ?: return null

        return LeaderboardEntry(
            userId = userData.userId,
            username = userData.username,
            level = LevelManager.getLevelFromXP(userData.totalXP),
            totalXP = userData.totalXP,
            avatar = userData.avatar,
            rank = 0, // Will be calculated based on position
            isFriend = false,
            isCurrentUser = true
        )
    }

    // --- STATISTICS ---
    fun loadStatistics() {
        viewModelScope.launch {
            val uid = _userId.value ?: return@launch
            // Load statistics if needed
        }
    }

    // --- DAILY QUESTS ---
    fun generateDailyQuests() {
        viewModelScope.launch {
            val uid = _userId.value ?: return@launch
            if (dailyQuestManager.shouldGenerateNewQuests()) {
                val quests = dailyQuestManager.generateDailyQuests(uid)
                repository.insertDailyQuests(quests)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[APPLICATION_KEY]) as HopeStepApplication
                return AppViewModel(application.repository, application) as T
            }
        }
    }
}
