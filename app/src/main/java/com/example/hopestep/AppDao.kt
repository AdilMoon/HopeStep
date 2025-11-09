package com.example.hopestep

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface AppDao {

    // --- Пользователи ---
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    // --- Языки ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLanguages(languages: List<Language>)

    @Query("SELECT * FROM languages ORDER BY name")
    fun getAllLanguages(): Flow<List<Language>>

    @Query("SELECT COUNT(*) FROM languages")
    suspend fun getLanguageCount(): Int

    @Query("DELETE FROM languages")
    suspend fun deleteAllLanguages()

    // --- Уроки ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<Lesson>)

    @Query("SELECT * FROM lessons WHERE languageId = :languageId ORDER BY id")
    fun getLessonsForLanguage(languageId: Int): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    fun getLessonById(lessonId: Int): Flow<Lesson?>

    @Query("UPDATE lessons SET isCompleted = 1 WHERE id = :lessonId")
    suspend fun markLessonAsCompleted(lessonId: Int)

    @Query("SELECT COUNT(*) FROM lessons")
    fun getTotalLessonsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM lessons WHERE isCompleted = 1")
    fun getCompletedLessonsCount(): Flow<Int>

    @Query("DELETE FROM lessons")
    suspend fun deleteAllLessons()

    // --- Слова ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Query("SELECT * FROM words WHERE lessonId = :lessonId")
    fun getWordsForLesson(lessonId: Int): Flow<List<Word>>

    // --- Статистика ---
    @Query("""
        SELECT 
            l.id as languageId, 
            l.name AS languageName, 
            l.flag AS flag, 
            COUNT(CASE WHEN s.isCompleted = 1 THEN 1 END) AS completedLessons, 
            COUNT(s.id) AS totalLessons 
        FROM languages AS l 
        LEFT JOIN lessons AS s ON l.id = s.languageId 
        GROUP BY l.id
    """)
    fun getLanguagesStatistics(): Flow<List<LanguageStatistics>>

    // --- Методы для повторения ---

    @Insert(onConflict = OnConflictStrategy.IGNORE) // Игнорируем, если слово уже есть
    suspend fun addWordsToReview(reviewWords: List<ReviewWord>)

    @Query("SELECT * FROM review_words WHERE nextReviewDate <= :today")
    fun getWordsForReview(today: Date): Flow<List<ReviewWord>>

    @Update
    suspend fun updateReviewWord(word: ReviewWord)

    // --- Ежедневные задания ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyQuests(quests: List<DailyQuest>)

    @Query("SELECT * FROM daily_quests WHERE userId = :userId AND date = :date ORDER BY isCompleted ASC, id ASC")
    fun getDailyQuestsForUser(userId: Int, date: String): Flow<List<DailyQuest>>

    @Query("SELECT * FROM daily_quests WHERE userId = :userId AND date = :date AND isCompleted = 0")
    fun getIncompleteDailyQuests(userId: Int, date: String): Flow<List<DailyQuest>>

    @Update
    suspend fun updateDailyQuest(quest: DailyQuest)

    @Query("DELETE FROM daily_quests WHERE date < :date")
    suspend fun deleteOldQuests(date: String)

    @Query("SELECT COUNT(*) FROM daily_quests WHERE userId = :userId AND date = :date AND isCompleted = 1")
    suspend fun getCompletedQuestsCount(userId: Int, date: String): Int

    @Query("SELECT COUNT(*) FROM daily_quests WHERE userId = :userId AND date = :date")
    suspend fun getTotalQuestsCount(userId: Int, date: String): Int

    // --- Статистика пользователя ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStatistics(statistics: UserStatistics)

    @Query("SELECT * FROM user_statistics WHERE userId = :userId AND date = :date")
    suspend fun getStatisticsForDate(userId: Int, date: String): UserStatistics?

    @Query("SELECT * FROM user_statistics WHERE userId = :userId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentStatistics(userId: Int, limit: Int): List<UserStatistics>

    @Query("SELECT * FROM user_statistics WHERE userId = :userId AND date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getStatisticsInRange(userId: Int, startDate: String, endDate: String): List<UserStatistics>

    @Query("SELECT SUM(xpEarned) FROM user_statistics WHERE userId = :userId")
    suspend fun getTotalXPFromStats(userId: Int): Int?

    @Query("SELECT SUM(lessonsCompleted) FROM user_statistics WHERE userId = :userId")
    suspend fun getTotalLessonsFromStats(userId: Int): Int?

    @Query("SELECT SUM(wordsLearned) FROM user_statistics WHERE userId = :userId")
    suspend fun getTotalWordsLearnedFromStats(userId: Int): Int?

    @Query("SELECT AVG(quizAccuracy) FROM user_statistics WHERE userId = :userId AND quizzesCompleted > 0")
    suspend fun getAverageQuizAccuracy(userId: Int): Float?

    @Query("SELECT SUM(studyTimeMinutes) FROM user_statistics WHERE userId = :userId")
    suspend fun getTotalStudyTime(userId: Int): Int?

    @Query("SELECT COUNT(DISTINCT date) FROM user_statistics WHERE userId = :userId AND (lessonsCompleted > 0 OR wordsLearned > 0)")
    suspend fun getTotalActiveDays(userId: Int): Int

    // --- ДРУЗЬЯ ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)

    @Query("SELECT * FROM friends WHERE userId = :userId AND status = 'ACCEPTED' ORDER BY friendUsername ASC")
    fun getFriendsForUser(userId: Int): Flow<List<Friend>>

    @Query("SELECT * FROM friends WHERE userId = :userId AND status = 'PENDING' ORDER BY addedDate DESC")
    fun getPendingFriendRequests(userId: Int): Flow<List<Friend>>

    @Update
    suspend fun updateFriend(friend: Friend)

    @Query("DELETE FROM friends WHERE id = :friendId")
    suspend fun deleteFriend(friendId: Int)

    @Query("SELECT * FROM friends WHERE userId = :userId AND friendUserId = :friendUserId")
    suspend fun getFriendship(userId: Int, friendUserId: Int): Friend?

    @Query("SELECT COUNT(*) FROM friends WHERE userId = :userId AND status = 'ACCEPTED'")
    fun getFriendsCount(userId: Int): Flow<Int>

    // --- ЛИДЕРБОРД (используем данные из users и статистики) ---

    @Query("""
        SELECT u.id as userId, u.username, u.avatar,
        COALESCE(SUM(s.xpEarned), 0) as totalXP
        FROM users u
        LEFT JOIN user_statistics s ON u.id = s.userId
        GROUP BY u.id
        ORDER BY totalXP DESC
        LIMIT :limit
    """)
    suspend fun getTopUsers(limit: Int): List<LeaderboardUserData>

    @Query("""
        SELECT u.id as userId, u.username, u.avatar,
        COALESCE(SUM(s.xpEarned), 0) as totalXP
        FROM users u
        LEFT JOIN user_statistics s ON u.id = s.userId
        WHERE u.id IN (
            SELECT friendUserId FROM friends 
            WHERE userId = :currentUserId AND status = 'ACCEPTED'
        )
        GROUP BY u.id
        ORDER BY totalXP DESC
    """)
    suspend fun getFriendsLeaderboard(currentUserId: Int): List<LeaderboardUserData>

    @Query("""
        SELECT u.id as userId, u.username, u.avatar,
        COALESCE(SUM(s.xpEarned), 0) as totalXP
        FROM users u
        LEFT JOIN user_statistics s ON u.id = s.userId
        WHERE u.id = :userId
        GROUP BY u.id
    """)
    suspend fun getUserLeaderboardData(userId: Int): LeaderboardUserData?
}

// Data class для лидерборда из запроса
data class LeaderboardUserData(
    val userId: Int,
    val username: String,
    val avatar: String,
    val totalXP: Int
)
