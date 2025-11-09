package com.example.hopestep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hopestep.ui.theme.HopeStepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)
            val themeSetting by appViewModel.themeSetting.collectAsState()

            HopeStepTheme(themeSetting = themeSetting) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HopeStepApp(appViewModel)
                }
            }
        }
    }
}

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Главная", Icons.Default.Home)
    object Learn : BottomNavItem("learn", "Учить", Icons.Default.Book)
    object Shop : BottomNavItem("shop", "Магазин", Icons.Default.Store)
    object Achievements : BottomNavItem("achievements", "Достижения", Icons.Default.EmojiEvents)
    object Profile : BottomNavItem("profile", "Профиль", Icons.Default.Person)
}

@Composable
fun HopeStepApp(appViewModel: AppViewModel) {
    val navController = rememberNavController()
    val isLoggedIn by appViewModel.isLoggedIn.collectAsState()
    val loginError by appViewModel.loginError.collectAsState()

    NavHost(navController = navController, startDestination = if (isLoggedIn) "main_content" else "login") {
        composable("login") {
            LoginScreen(
                onLogin = { email, password ->
                    appViewModel.login(email, password)
                },
                onNavigateToRegistration = { navController.navigate("registration") },
                error = loginError,
                onValueChange = { appViewModel.clearLoginError() }
            )
        }
        composable("registration") {
            RegistrationScreen(
                onRegistration = { username, email, password ->
                    appViewModel.register(username, email, password)
                },
                onNavigateToLogin = { navController.navigate("login") { popUpTo("registration") { inclusive = true } } }
            )
        }
        composable("main_content") {
            MainContent(appViewModel) { 
                appViewModel.logout()
                navController.navigate("login") { popUpTo("main_content") { inclusive = true } }
            }
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn && navController.currentDestination?.route != "main_content") {
            navController.navigate("main_content") { 
                popUpTo("login") { inclusive = true }
                popUpTo("registration") { inclusive = true }
            }
        }
    }
}

@Composable
fun MainContent(appViewModel: AppViewModel, onLogout: () -> Unit) {
    val nestedNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(navController = nestedNavController) }
    ) { innerPadding ->
        NavHost(nestedNavController, startDestination = BottomNavItem.Home.route, Modifier.padding(innerPadding)) {
            composable(BottomNavItem.Home.route) { 
                HomeScreen(
                    appViewModel = appViewModel, 
                    onNavigateToReview = { nestedNavController.navigate("review") },
                    onNavigateToLesson = { lessonId -> 
                        appViewModel.selectLesson(lessonId)
                        nestedNavController.navigate("lesson_detail")
                    },
                    onNavigateToQuests = { nestedNavController.navigate("daily_quests") },
                    onNavigateToLeaderboard = { nestedNavController.navigate("leaderboard") }
                )
            }
            composable(BottomNavItem.Learn.route) { 
                LearnScreen(appViewModel, nestedNavController) 
            }
            composable(BottomNavItem.Shop.route) { ShopScreen(appViewModel) }
            composable(BottomNavItem.Achievements.route) { AchievementsScreen(appViewModel) }
            composable(BottomNavItem.Profile.route) { 
                ProfileScreen(
                    appViewModel = appViewModel, 
                    onLogout = onLogout,
                    onNavigateToStatistics = { nestedNavController.navigate("statistics") },
                    onNavigateToThemes = { nestedNavController.navigate("themes") }
                ) 
            }
            
            composable("lessons") { 
                LessonsScreen(appViewModel, nestedNavController)
            }
             composable("lesson_detail") { 
                LessonDetailScreen(appViewModel, nestedNavController)
            }
            
            composable("flashcards") {
                FlashcardsScreen(appViewModel, nestedNavController)
            }
            composable("quiz") {
                QuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("writing_quiz") {
                WritingQuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("listening_quiz") {
                ListeningQuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("speaking_quiz") {
                SpeakingQuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("sentence_builder_quiz") {
                SentenceBuilderQuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("dialogue_quiz") {
                DialogueQuizScreen(appViewModel) {
                    nestedNavController.navigate("lesson_results") {
                        popUpTo("lesson_detail") { inclusive = true }
                    }
                }
            }
            composable("review") {
                ReviewScreen(appViewModel) {
                    nestedNavController.navigateUp()
                }
            }
            composable("lesson_results") {
                LessonResultsScreen(nestedNavController, appViewModel)
            }
            composable("daily_quests") {
                val dailyQuests by appViewModel.dailyQuests.collectAsState()
                DailyQuestsScreen(
                    quests = dailyQuests,
                    onBack = { nestedNavController.navigateUp() }
                )
            }
            composable("statistics") {
                val aggregatedStatistics by appViewModel.aggregatedStatistics.collectAsState()
                val weeklyGoal by appViewModel.weeklyGoal.collectAsState()
                
                LaunchedEffect(Unit) {
                    appViewModel.loadStatistics()
                }
                
                DetailedStatisticsScreen(
                    aggregatedStatistics = aggregatedStatistics,
                    weeklyGoal = weeklyGoal,
                    onBack = { nestedNavController.navigateUp() }
                )
            }
            composable("leaderboard") {
                LeaderboardScreen(
                    appViewModel = appViewModel,
                    onBack = { nestedNavController.navigateUp() },
                    onNavigateToFriends = { nestedNavController.navigate("friends") }
                )
            }
            composable("friends") {
                FriendsScreen(
                    appViewModel = appViewModel,
                    onBack = { nestedNavController.navigateUp() }
                )
            }
            composable("themes") {
                ThemeSelectionScreen(
                    appViewModel = appViewModel,
                    onBack = { nestedNavController.navigateUp() }
                )
            }
        }
    }
    
    // Генерируем ежедневные задания при запуске
    val isUserLoggedIn by appViewModel.isLoggedIn.collectAsState()
    LaunchedEffect(isUserLoggedIn) {
        if (isUserLoggedIn) {
            appViewModel.generateDailyQuests()
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Learn,
        BottomNavItem.Shop,
        BottomNavItem.Achievements,
        BottomNavItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = null) },
                label = { Text(screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
