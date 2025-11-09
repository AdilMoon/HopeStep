@echo off
echo ========================================
echo Очистка проекта HopeStep
echo ========================================
echo.

echo Шаг 1: Остановка процессов Java/Gradle...
taskkill /F /IM java.exe 2>nul
taskkill /F /IM javaw.exe 2>nul

echo Шаг 2: Ожидание 3 секунды...
timeout /t 3 /nobreak >nul

echo Шаг 3: Удаление директории build...
if exist "app\build" (
    rd /s /q "app\build" 2>nul
    echo Build директория удалена!
) else (
    echo Build директория не найдена
)

if exist ".gradle" (
    rd /s /q ".gradle" 2>nul
    echo .gradle директория удалена!
)

echo.
echo ========================================
echo Готово! Теперь откройте проект в Android Studio
echo и нажмите Build → Rebuild Project
echo ========================================
pause

