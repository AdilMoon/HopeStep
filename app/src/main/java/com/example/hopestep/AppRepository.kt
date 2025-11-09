package com.example.hopestep

import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * Репозиторий. Единственный источник данных для ViewModel.
 */
class AppRepository(private val appDao: AppDao) {

    // --- Пользователи ---
    suspend fun insertUser(user: User) {
        appDao.insertUser(user)
    }

    suspend fun getUserByEmail(email: String): User? {
        return appDao.getUserByEmail(email)
    }

    // --- Языки ---
    fun getAllLanguages(): Flow<List<Language>> {
        return appDao.getAllLanguages()
    }

    fun getLessonsForLanguage(languageId: Int): Flow<List<Lesson>> {
        return appDao.getLessonsForLanguage(languageId)
    }

    fun getLessonById(lessonId: Int): Flow<Lesson?> {
        return appDao.getLessonById(lessonId)
    }

    suspend fun markLessonAsCompleted(lessonId: Int) {
        appDao.markLessonAsCompleted(lessonId)
    }

    fun getTotalLessonsCount(): Flow<Int> {
        return appDao.getTotalLessonsCount()
    }

    fun getCompletedLessonsCount(): Flow<Int> {
        return appDao.getCompletedLessonsCount()
    }

    fun getLanguagesStatistics(): Flow<List<LanguageStatistics>> {
        return appDao.getLanguagesStatistics()
    }

    fun getWordsForLesson(lessonId: Int): Flow<List<Word>> {
        return appDao.getWordsForLesson(lessonId)
    }

    // --- НОВЫЕ МЕТОДЫ ДЛЯ ПОВТОРЕНИЯ ---

    fun getWordsForReview(today: Date): Flow<List<ReviewWord>> {
        return appDao.getWordsForReview(today)
    }

    suspend fun addWordsToReview(reviewWords: List<ReviewWord>) {
        appDao.addWordsToReview(reviewWords)
    }

    suspend fun updateReviewWord(word: ReviewWord) {
        appDao.updateReviewWord(word)
    }

    // --- ЕЖЕДНЕВНЫЕ ЗАДАНИЯ ---

    suspend fun insertDailyQuests(quests: List<DailyQuest>) {
        appDao.insertDailyQuests(quests)
    }

    fun getDailyQuestsForUser(userId: Int, date: String): Flow<List<DailyQuest>> {
        return appDao.getDailyQuestsForUser(userId, date)
    }

    fun getIncompleteDailyQuests(userId: Int, date: String): Flow<List<DailyQuest>> {
        return appDao.getIncompleteDailyQuests(userId, date)
    }

    suspend fun updateDailyQuest(quest: DailyQuest) {
        appDao.updateDailyQuest(quest)
    }

    suspend fun deleteOldQuests(date: String) {
        appDao.deleteOldQuests(date)
    }

    // --- СТАТИСТИКА ---

    suspend fun insertOrUpdateStatistics(statistics: UserStatistics) {
        appDao.insertOrUpdateStatistics(statistics)
    }

    suspend fun getStatisticsForDate(userId: Int, date: String): UserStatistics? {
        return appDao.getStatisticsForDate(userId, date)
    }

    suspend fun getRecentStatistics(userId: Int, limit: Int): List<UserStatistics> {
        return appDao.getRecentStatistics(userId, limit)
    }

    suspend fun getStatisticsInRange(userId: Int, startDate: String, endDate: String): List<UserStatistics> {
        return appDao.getStatisticsInRange(userId, startDate, endDate)
    }

    suspend fun getTotalXPFromStats(userId: Int): Int {
        return appDao.getTotalXPFromStats(userId) ?: 0
    }

    suspend fun getTotalLessonsFromStats(userId: Int): Int {
        return appDao.getTotalLessonsFromStats(userId) ?: 0
    }

    suspend fun getTotalWordsLearnedFromStats(userId: Int): Int {
        return appDao.getTotalWordsLearnedFromStats(userId) ?: 0
    }

    suspend fun getAverageQuizAccuracy(userId: Int): Float {
        return appDao.getAverageQuizAccuracy(userId) ?: 0f
    }

    suspend fun getTotalStudyTime(userId: Int): Int {
        return appDao.getTotalStudyTime(userId) ?: 0
    }

    suspend fun getTotalActiveDays(userId: Int): Int {
        return appDao.getTotalActiveDays(userId)
    }

    // --- ДРУЗЬЯ ---

    suspend fun insertFriend(friend: Friend) {
        appDao.insertFriend(friend)
    }

    fun getFriendsForUser(userId: Int): Flow<List<Friend>> {
        return appDao.getFriendsForUser(userId)
    }

    fun getPendingFriendRequests(userId: Int): Flow<List<Friend>> {
        return appDao.getPendingFriendRequests(userId)
    }

    suspend fun updateFriend(friend: Friend) {
        appDao.updateFriend(friend)
    }

    suspend fun deleteFriend(friendId: Int) {
        appDao.deleteFriend(friendId)
    }

    suspend fun getFriendship(userId: Int, friendUserId: Int): Friend? {
        return appDao.getFriendship(userId, friendUserId)
    }

    fun getFriendsCount(userId: Int): Flow<Int> {
        return appDao.getFriendsCount(userId)
    }

    // --- ЛИДЕРБОРД ---

    suspend fun getTopUsers(limit: Int): List<LeaderboardUserData> {
        return appDao.getTopUsers(limit)
    }

    suspend fun getFriendsLeaderboard(currentUserId: Int): List<LeaderboardUserData> {
        return appDao.getFriendsLeaderboard(currentUserId)
    }

    suspend fun getUserLeaderboardData(userId: Int): LeaderboardUserData? {
        return appDao.getUserLeaderboardData(userId)
    }
}
