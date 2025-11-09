package com.example.hopestep

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val avatar: String = "default",
    val avatarFrame: String = "default"
)

@Database(entities = [User::class, Language::class, Lesson::class, Word::class, ReviewWord::class, DailyQuest::class, UserStatistics::class, Friend::class], version = 9, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let {
                scope.launch(Dispatchers.IO) {
                    populateDatabase(it.appDao())
                }
            }
        }

        suspend fun populateDatabase(appDao: AppDao) {
            if (appDao.getLanguageCount() > 0) {
                return // База данных уже заполнена
            }

            val languages = listOf(
                Language(id = 1, name = "Английский", flag = "🇬🇧", localeCode = "en-US"),
                Language(id = 2, name = "Испанский", flag = "🇪🇸", localeCode = "es-ES"),
                Language(id = 3, name = "Немецкий", flag = "🇩🇪", localeCode = "de-DE"),
                Language(id = 4, name = "Французский", flag = "🇫🇷", localeCode = "fr-FR"),
                Language(id = 5, name = "Итальянский", flag = "🇮🇹", localeCode = "it-IT"),
                Language(id = 6, name = "Португальский", flag = "🇵🇹", localeCode = "pt-PT"),
                Language(id = 7, name = "Китайский", flag = "🇨🇳", localeCode = "zh-CN"),
                Language(id = 8, name = "Японский", flag = "🇯🇵", localeCode = "ja-JP"),
                Language(id = 9, name = "Корейский", flag = "🇰🇷", localeCode = "ko-KR"),
                Language(id = 10, name = "Турецкий", flag = "🇹🇷", localeCode = "tr-TR")
            )
            appDao.insertLanguages(languages)

            val lessons = listOf(
                // Английский
                Lesson(id = 1, languageId = 1, title = "Урок 1: Приветствия", description = "Базовые приветствия и прощания", content = "..."),
                Lesson(id = 2, languageId = 1, title = "Урок 2: Числа", description = "Цифры от 1 до 10", content = "..."),
                Lesson(id = 3, languageId = 1, title = "Урок 3: Еда", description = "Названия продуктов", content = "..."),
                Lesson(id = 4, languageId = 1, title = "Урок 4: Семья", description = "Члены семьи", content = "..."),
                Lesson(id = 5, languageId = 1, title = "Урок 5: Цвета", description = "Основные цвета", content = "..."),
                Lesson(id = 6, languageId = 1, title = "Урок 6: Правописание", description = "Напиши перевод", content = "...", isWriting = true),
                
                // Испанский
                Lesson(id = 7, languageId = 2, title = "Lección 1: Saludos", description = "Приветствия на испанском", content = "..."),
                Lesson(id = 8, languageId = 2, title = "Lección 2: Números", description = "Числа на испанском", content = "..."),
                Lesson(id = 9, languageId = 2, title = "Lección 3: Comida", description = "Еда на испанском", content = "..."),
                Lesson(id = 10, languageId = 2, title = "Lección 4: Familia", description = "Семья на испанском", content = "..."),
                Lesson(id = 11, languageId = 2, title = "Lección 5: Colores", description = "Цвета на испанском", content = "..."),

                // Немецкий
                Lesson(id = 12, languageId = 3, title = "Lektion 1: Grüße", description = "Приветствия на немецком", content = "..."),
                Lesson(id = 13, languageId = 3, title = "Lektion 2: Zahlen", description = "Числа на немецком", content = "..."),
                Lesson(id = 14, languageId = 3, title = "Lektion 3: Essen", description = "Еда на немецком", content = "..."),
                Lesson(id = 15, languageId = 3, title = "Lektion 4: Familie", description = "Семья на немецком", content = "..."),

                // Французский
                Lesson(id = 16, languageId = 4, title = "Leçon 1: Salutations", description = "Приветствия на французском", content = "..."),
                Lesson(id = 17, languageId = 4, title = "Leçon 2: Nombres", description = "Числа на французском", content = "..."),
                Lesson(id = 18, languageId = 4, title = "Leçon 3: Nourriture", description = "Еда на французском", content = "..."),
                Lesson(id = 19, languageId = 4, title = "Leçon 4: Famille", description = "Семья на французском", content = "..."),

                // Итальянский
                Lesson(id = 20, languageId = 5, title = "Lezione 1: Saluti", description = "Приветствия на итальянском", content = "..."),
                Lesson(id = 21, languageId = 5, title = "Lezione 2: Numeri", description = "Числа на итальянском", content = "..."),
                Lesson(id = 22, languageId = 5, title = "Lezione 3: Cibo", description = "Еда на итальянском", content = "..."),

                // Португальский
                Lesson(id = 23, languageId = 6, title = "Lição 1: Cumprimentos", description = "Приветствия на португальском", content = "..."),
                Lesson(id = 24, languageId = 6, title = "Lição 2: Números", description = "Числа на португальском", content = "..."),
                Lesson(id = 25, languageId = 6, title = "Lição 3: Comida", description = "Еда на португальском", content = "..."),

                // Китайский
                Lesson(id = 26, languageId = 7, title = "第1课：问候语", description = "Приветствия на китайском", content = "..."),
                Lesson(id = 27, languageId = 7, title = "第2课：数字", description = "Числа на китайском", content = "..."),
                Lesson(id = 28, languageId = 7, title = "第3课：食物", description = "Еда на китайском", content = "..."),

                // Японский
                Lesson(id = 29, languageId = 8, title = "レッスン1：あいさつ", description = "Приветствия на японском", content = "..."),
                Lesson(id = 30, languageId = 8, title = "レッスン2：数字", description = "Числа на японском", content = "..."),
                Lesson(id = 31, languageId = 8, title = "レッスン3：食べ物", description = "Еда на японском", content = "..."),

                // Корейский
                Lesson(id = 32, languageId = 9, title = "레슨 1: 인사", description = "Приветствия на корейском", content = "..."),
                Lesson(id = 33, languageId = 9, title = "레슨 2: 숫자", description = "Числа на корейском", content = "..."),
                Lesson(id = 34, languageId = 9, title = "레슨 3: 음식", description = "Еда на корейском", content = "..."),

                // Турецкий
                Lesson(id = 35, languageId = 10, title = "Ders 1: Selamlaşma", description = "Приветствия на турецком", content = "..."),
                Lesson(id = 36, languageId = 10, title = "Ders 2: Sayılar", description = "Числа на турецком", content = "..."),
                Lesson(id = 37, languageId = 10, title = "Ders 3: Yemek", description = "Еда на турецком", content = "...")
            )
            appDao.insertLessons(lessons)

            val words = listOf(
                // Английский - Приветствия
                Word(lessonId = 1, original = "Hello", translation = "Привет"),
                Word(lessonId = 1, original = "Goodbye", translation = "Пока"),
                Word(lessonId = 1, original = "Good morning", translation = "Доброе утро"),
                Word(lessonId = 1, original = "Good evening", translation = "Добрый вечер"),
                Word(lessonId = 1, original = "Thank you", translation = "Спасибо"),
                
                // Английский - Числа
                Word(lessonId = 2, original = "One", translation = "Один"),
                Word(lessonId = 2, original = "Two", translation = "Два"),
                Word(lessonId = 2, original = "Three", translation = "Три"),
                Word(lessonId = 2, original = "Four", translation = "Четыре"),
                Word(lessonId = 2, original = "Five", translation = "Пять"),
                Word(lessonId = 2, original = "Six", translation = "Шесть"),
                Word(lessonId = 2, original = "Seven", translation = "Семь"),
                Word(lessonId = 2, original = "Eight", translation = "Восемь"),
                Word(lessonId = 2, original = "Nine", translation = "Девять"),
                Word(lessonId = 2, original = "Ten", translation = "Десять"),
                
                // Английский - Еда
                Word(lessonId = 3, original = "Apple", translation = "Яблоко"),
                Word(lessonId = 3, original = "Bread", translation = "Хлеб"),
                Word(lessonId = 3, original = "Cheese", translation = "Сыр"),
                Word(lessonId = 3, original = "Milk", translation = "Молоко"),
                Word(lessonId = 3, original = "Water", translation = "Вода"),
                Word(lessonId = 3, original = "Coffee", translation = "Кофе"),
                Word(lessonId = 3, original = "Tea", translation = "Чай"),
                
                // Английский - Семья
                Word(lessonId = 4, original = "Mother", translation = "Мама"),
                Word(lessonId = 4, original = "Father", translation = "Папа"),
                Word(lessonId = 4, original = "Sister", translation = "Сестра"),
                Word(lessonId = 4, original = "Brother", translation = "Брат"),
                Word(lessonId = 4, original = "Family", translation = "Семья"),
                
                // Английский - Цвета
                Word(lessonId = 5, original = "Red", translation = "Красный"),
                Word(lessonId = 5, original = "Blue", translation = "Синий"),
                Word(lessonId = 5, original = "Green", translation = "Зелёный"),
                Word(lessonId = 5, original = "Yellow", translation = "Жёлтый"),
                Word(lessonId = 5, original = "White", translation = "Белый"),
                Word(lessonId = 5, original = "Black", translation = "Чёрный"),
                
                // Английский - Правописание
                Word(lessonId = 6, original = "Book", translation = "Книга"),
                Word(lessonId = 6, original = "House", translation = "Дом"),
                Word(lessonId = 6, original = "Car", translation = "Машина"),
                
                // Испанский - Приветствия
                Word(lessonId = 7, original = "Hola", translation = "Привет"),
                Word(lessonId = 7, original = "Adiós", translation = "Пока"),
                Word(lessonId = 7, original = "Buenos días", translation = "Доброе утро"),
                Word(lessonId = 7, original = "Buenas tardes", translation = "Добрый день"),
                Word(lessonId = 7, original = "Gracias", translation = "Спасибо"),
                
                // Испанский - Числа
                Word(lessonId = 8, original = "Uno", translation = "Один"),
                Word(lessonId = 8, original = "Dos", translation = "Два"),
                Word(lessonId = 8, original = "Tres", translation = "Три"),
                Word(lessonId = 8, original = "Cuatro", translation = "Четыре"),
                Word(lessonId = 8, original = "Cinco", translation = "Пять"),
                Word(lessonId = 8, original = "Seis", translation = "Шесть"),
                Word(lessonId = 8, original = "Siete", translation = "Семь"),
                Word(lessonId = 8, original = "Ocho", translation = "Восемь"),
                Word(lessonId = 8, original = "Nueve", translation = "Девять"),
                Word(lessonId = 8, original = "Diez", translation = "Десять"),
                
                // Испанский - Еда
                Word(lessonId = 9, original = "Manzana", translation = "Яблоко"),
                Word(lessonId = 9, original = "Pan", translation = "Хлеб"),
                Word(lessonId = 9, original = "Queso", translation = "Сыр"),
                Word(lessonId = 9, original = "Leche", translation = "Молоко"),
                Word(lessonId = 9, original = "Agua", translation = "Вода"),
                
                // Испанский - Семья
                Word(lessonId = 10, original = "Madre", translation = "Мама"),
                Word(lessonId = 10, original = "Padre", translation = "Папа"),
                Word(lessonId = 10, original = "Hermana", translation = "Сестра"),
                Word(lessonId = 10, original = "Hermano", translation = "Брат"),
                Word(lessonId = 10, original = "Familia", translation = "Семья"),
                
                // Испанский - Цвета
                Word(lessonId = 11, original = "Rojo", translation = "Красный"),
                Word(lessonId = 11, original = "Azul", translation = "Синий"),
                Word(lessonId = 11, original = "Verde", translation = "Зелёный"),
                Word(lessonId = 11, original = "Amarillo", translation = "Жёлтый"),
                
                // Немецкий - Приветствия
                Word(lessonId = 12, original = "Hallo", translation = "Привет"),
                Word(lessonId = 12, original = "Tschüss", translation = "Пока"),
                Word(lessonId = 12, original = "Guten Morgen", translation = "Доброе утро"),
                Word(lessonId = 12, original = "Guten Abend", translation = "Добрый вечер"),
                Word(lessonId = 12, original = "Danke", translation = "Спасибо"),
                
                // Немецкий - Числа
                Word(lessonId = 13, original = "Eins", translation = "Один"),
                Word(lessonId = 13, original = "Zwei", translation = "Два"),
                Word(lessonId = 13, original = "Drei", translation = "Три"),
                Word(lessonId = 13, original = "Vier", translation = "Четыре"),
                Word(lessonId = 13, original = "Fünf", translation = "Пять"),
                Word(lessonId = 13, original = "Sechs", translation = "Шесть"),
                Word(lessonId = 13, original = "Sieben", translation = "Семь"),
                Word(lessonId = 13, original = "Acht", translation = "Восемь"),
                Word(lessonId = 13, original = "Neun", translation = "Девять"),
                Word(lessonId = 13, original = "Zehn", translation = "Десять"),
                
                // Немецкий - Еда
                Word(lessonId = 14, original = "Apfel", translation = "Яблоко"),
                Word(lessonId = 14, original = "Brot", translation = "Хлеб"),
                Word(lessonId = 14, original = "Käse", translation = "Сыр"),
                Word(lessonId = 14, original = "Milch", translation = "Молоко"),
                Word(lessonId = 14, original = "Wasser", translation = "Вода"),
                
                // Немецкий - Семья
                Word(lessonId = 15, original = "Mutter", translation = "Мама"),
                Word(lessonId = 15, original = "Vater", translation = "Папа"),
                Word(lessonId = 15, original = "Schwester", translation = "Сестра"),
                Word(lessonId = 15, original = "Bruder", translation = "Брат"),
                Word(lessonId = 15, original = "Familie", translation = "Семья"),
                
                // Французский - Приветствия
                Word(lessonId = 16, original = "Bonjour", translation = "Привет"),
                Word(lessonId = 16, original = "Au revoir", translation = "Пока"),
                Word(lessonId = 16, original = "Bonsoir", translation = "Добрый вечер"),
                Word(lessonId = 16, original = "Merci", translation = "Спасибо"),
                Word(lessonId = 16, original = "S'il vous plaît", translation = "Пожалуйста"),
                
                // Французский - Числа
                Word(lessonId = 17, original = "Un", translation = "Один"),
                Word(lessonId = 17, original = "Deux", translation = "Два"),
                Word(lessonId = 17, original = "Trois", translation = "Три"),
                Word(lessonId = 17, original = "Quatre", translation = "Четыре"),
                Word(lessonId = 17, original = "Cinq", translation = "Пять"),
                Word(lessonId = 17, original = "Six", translation = "Шесть"),
                Word(lessonId = 17, original = "Sept", translation = "Семь"),
                Word(lessonId = 17, original = "Huit", translation = "Восемь"),
                Word(lessonId = 17, original = "Neuf", translation = "Девять"),
                Word(lessonId = 17, original = "Dix", translation = "Десять"),
                
                // Французский - Еда
                Word(lessonId = 18, original = "Pomme", translation = "Яблоко"),
                Word(lessonId = 18, original = "Pain", translation = "Хлеб"),
                Word(lessonId = 18, original = "Fromage", translation = "Сыр"),
                Word(lessonId = 18, original = "Lait", translation = "Молоко"),
                Word(lessonId = 18, original = "Eau", translation = "Вода"),
                
                // Французский - Семья
                Word(lessonId = 19, original = "Mère", translation = "Мама"),
                Word(lessonId = 19, original = "Père", translation = "Папа"),
                Word(lessonId = 19, original = "Sœur", translation = "Сестра"),
                Word(lessonId = 19, original = "Frère", translation = "Брат"),
                Word(lessonId = 19, original = "Famille", translation = "Семья"),
                
                // Итальянский - Приветствия
                Word(lessonId = 20, original = "Ciao", translation = "Привет"),
                Word(lessonId = 20, original = "Arrivederci", translation = "Пока"),
                Word(lessonId = 20, original = "Buongiorno", translation = "Доброе утро"),
                Word(lessonId = 20, original = "Grazie", translation = "Спасибо"),
                Word(lessonId = 20, original = "Per favore", translation = "Пожалуйста"),
                
                // Итальянский - Числа
                Word(lessonId = 21, original = "Uno", translation = "Один"),
                Word(lessonId = 21, original = "Due", translation = "Два"),
                Word(lessonId = 21, original = "Tre", translation = "Три"),
                Word(lessonId = 21, original = "Quattro", translation = "Четыре"),
                Word(lessonId = 21, original = "Cinque", translation = "Пять"),
                
                // Итальянский - Еда
                Word(lessonId = 22, original = "Mela", translation = "Яблоко"),
                Word(lessonId = 22, original = "Pane", translation = "Хлеб"),
                Word(lessonId = 22, original = "Formaggio", translation = "Сыр"),
                Word(lessonId = 22, original = "Latte", translation = "Молоко"),
                Word(lessonId = 22, original = "Acqua", translation = "Вода"),
                
                // Португальский - Приветствия
                Word(lessonId = 23, original = "Olá", translation = "Привет"),
                Word(lessonId = 23, original = "Adeus", translation = "Пока"),
                Word(lessonId = 23, original = "Bom dia", translation = "Доброе утро"),
                Word(lessonId = 23, original = "Obrigado", translation = "Спасибо"),
                
                // Португальский - Числа
                Word(lessonId = 24, original = "Um", translation = "Один"),
                Word(lessonId = 24, original = "Dois", translation = "Два"),
                Word(lessonId = 24, original = "Três", translation = "Три"),
                Word(lessonId = 24, original = "Quatro", translation = "Четыре"),
                Word(lessonId = 24, original = "Cinco", translation = "Пять"),
                
                // Португальский - Еда
                Word(lessonId = 25, original = "Maçã", translation = "Яблоко"),
                Word(lessonId = 25, original = "Pão", translation = "Хлеб"),
                Word(lessonId = 25, original = "Queijo", translation = "Сыр"),
                Word(lessonId = 25, original = "Leite", translation = "Молоко"),
                
                // Китайский - Приветствия
                Word(lessonId = 26, original = "你好", translation = "Привет"),
                Word(lessonId = 26, original = "再见", translation = "Пока"),
                Word(lessonId = 26, original = "谢谢", translation = "Спасибо"),
                Word(lessonId = 26, original = "早上好", translation = "Доброе утро"),
                
                // Китайский - Числа
                Word(lessonId = 27, original = "一", translation = "Один"),
                Word(lessonId = 27, original = "二", translation = "Два"),
                Word(lessonId = 27, original = "三", translation = "Три"),
                Word(lessonId = 27, original = "四", translation = "Четыре"),
                Word(lessonId = 27, original = "五", translation = "Пять"),
                
                // Китайский - Еда
                Word(lessonId = 28, original = "苹果", translation = "Яблоко"),
                Word(lessonId = 28, original = "面包", translation = "Хлеб"),
                Word(lessonId = 28, original = "奶酪", translation = "Сыр"),
                Word(lessonId = 28, original = "牛奶", translation = "Молоко"),
                Word(lessonId = 28, original = "水", translation = "Вода"),
                
                // Японский - Приветствия
                Word(lessonId = 29, original = "こんにちは", translation = "Привет"),
                Word(lessonId = 29, original = "さようなら", translation = "Пока"),
                Word(lessonId = 29, original = "ありがとう", translation = "Спасибо"),
                Word(lessonId = 29, original = "おはよう", translation = "Доброе утро"),
                
                // Японский - Числа
                Word(lessonId = 30, original = "一", translation = "Один"),
                Word(lessonId = 30, original = "二", translation = "Два"),
                Word(lessonId = 30, original = "三", translation = "Три"),
                Word(lessonId = 30, original = "四", translation = "Четыре"),
                Word(lessonId = 30, original = "五", translation = "Пять"),
                
                // Японский - Еда
                Word(lessonId = 31, original = "りんご", translation = "Яблоко"),
                Word(lessonId = 31, original = "パン", translation = "Хлеб"),
                Word(lessonId = 31, original = "チーズ", translation = "Сыр"),
                Word(lessonId = 31, original = "牛乳", translation = "Молоко"),
                
                // Корейский - Приветствия
                Word(lessonId = 32, original = "안녕하세요", translation = "Привет"),
                Word(lessonId = 32, original = "안녕히 가세요", translation = "Пока"),
                Word(lessonId = 32, original = "감사합니다", translation = "Спасибо"),
                Word(lessonId = 32, original = "좋은 아침", translation = "Доброе утро"),
                
                // Корейский - Числа
                Word(lessonId = 33, original = "일", translation = "Один"),
                Word(lessonId = 33, original = "이", translation = "Два"),
                Word(lessonId = 33, original = "삼", translation = "Три"),
                Word(lessonId = 33, original = "사", translation = "Четыре"),
                Word(lessonId = 33, original = "오", translation = "Пять"),
                
                // Корейский - Еда
                Word(lessonId = 34, original = "사과", translation = "Яблоко"),
                Word(lessonId = 34, original = "빵", translation = "Хлеб"),
                Word(lessonId = 34, original = "치즈", translation = "Сыр"),
                Word(lessonId = 34, original = "우유", translation = "Молоко"),
                
                // Турецкий - Приветствия
                Word(lessonId = 35, original = "Merhaba", translation = "Привет"),
                Word(lessonId = 35, original = "Güle güle", translation = "Пока"),
                Word(lessonId = 35, original = "Teşekkürler", translation = "Спасибо"),
                Word(lessonId = 35, original = "Günaydın", translation = "Доброе утро"),
                
                // Турецкий - Числа
                Word(lessonId = 36, original = "Bir", translation = "Один"),
                Word(lessonId = 36, original = "İki", translation = "Два"),
                Word(lessonId = 36, original = "Üç", translation = "Три"),
                Word(lessonId = 36, original = "Dört", translation = "Четыре"),
                Word(lessonId = 36, original = "Beş", translation = "Пять"),
                
                // Турецкий - Еда
                Word(lessonId = 37, original = "Elma", translation = "Яблоко"),
                Word(lessonId = 37, original = "Ekmek", translation = "Хлеб"),
                Word(lessonId = 37, original = "Peynir", translation = "Сыр"),
                Word(lessonId = 37, original = "Süt", translation = "Молоко")
            )
            appDao.insertWords(words)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hopestep_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
