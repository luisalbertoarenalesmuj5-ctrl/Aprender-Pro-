package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.AprendeRepository
import com.example.firebase.signOutUser
import com.example.ui.screens.AcademiesScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.ChristianMusicScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InstrumentsScreen
import com.example.ui.screens.MusicSchoolScreen
import com.example.ui.screens.MusicStudioScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SingingScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.theme.AprendeProTheme
import com.example.ui.theme.NightSurface
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.DataUiState
import com.example.viewmodel.MainAcademyViewModel
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    currentUserId: String,
    displayName: String?,
    email: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val academyViewModel: MainAcademyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainAcademyViewModel(
                    repository = AprendeRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val aiViewModel: AiTutorViewModel = viewModel(key = "ai_$currentUserId")

    val profileState by academyViewModel.profileState.collectAsStateWithLifecycle()
    val progressState by academyViewModel.progressState.collectAsStateWithLifecycle()
    val certificatesState by academyViewModel.certificatesState.collectAsStateWithLifecycle()
    val projectsState by academyViewModel.studioProjectsState.collectAsStateWithLifecycle()
    val challengesState by academyViewModel.challengesState.collectAsStateWithLifecycle()
    val selectedInstrumentId by academyViewModel.selectedInstrumentId.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
    val progressList = (progressState as? DataUiState.Success)?.data.orEmpty()
    val certificates = (certificatesState as? DataUiState.Success)?.data.orEmpty()
    val projects = (projectsState as? DataUiState.Success)?.data.orEmpty()
    val challenges = (challengesState as? DataUiState.Success)?.data.orEmpty()

    val darkTheme = profile?.darkTheme ?: true
    val isPremiumUser = profile?.planTier == "Premium"
    val studentLevel = profile?.skillLevel ?: "Principiante"
    val autoVoice = profile?.voiceTutorEnabled ?: false

    var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        academyViewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    val bottomItems = listOf(
        NavDestinationItem("home", "Inicio", Icons.Default.Home),
        NavDestinationItem("instruments", "Instrumentos", Icons.Default.Piano),
        NavDestinationItem("christian_music", "Para Dios", Icons.Default.Favorite),
        NavDestinationItem("music_studio", "Estudio", Icons.Default.GraphicEq),
        NavDestinationItem("ai_tutor", "Profesor IA", Icons.Default.AutoAwesome)
    )

    val railItems = bottomItems + listOf(
        NavDestinationItem("academies", "Academias", Icons.Default.School),
        NavDestinationItem("profile", "Perfil", Icons.Default.Person)
    )

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun askAiAndNavigate(prompt: String) {
        pendingAiPrompt = prompt
        navigateTop("ai_tutor")
    }

    val topLevelRoutes = setOf("home", "instruments", "christian_music", "music_studio", "ai_tutor")
    val showBackArrow = currentRoute !in topLevelRoutes

    val screenTitle = when {
        currentRoute == "academies" -> "Explorar Academias"
        currentRoute == "singing" -> "Aprender a Cantar"
        currentRoute == "music_school" -> "Escuela de Música"
        currentRoute == "courses" -> "Cursos"
        currentRoute == "progress" -> "Mi Progreso"
        currentRoute == "certificates" -> "Certificados"
        currentRoute == "profile" -> "Mi Perfil"
        currentRoute == "settings" -> "Configuración"
        currentRoute.startsWith("course_detail") -> "Detalle del Curso"
        else -> null
    }

    AprendeProTheme(darkTheme = darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (showBackArrow && screenTitle != null) {
                        TopAppBar(
                            title = { Text(screenTitle) },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = NightSurface
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = NightSurface) {
                            bottomItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTop(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = NightSurface) {
                            railItems.forEach { item ->
                                NavigationRailItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTop(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 960.dp)
                            .align(Alignment.Top)
                    ) {
                        composable("home") {
                            HomeScreen(
                                profile = profile,
                                challenges = challenges,
                                certificatesCount = certificates.size,
                                onNavigate = { route -> navigateTop(route) },
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") },
                                onCompleteChallenge = { cid, title, xp ->
                                    academyViewModel.completeDailyChallenge(cid, title, xp)
                                }
                            )
                        }

                        composable("academies") {
                            AcademiesScreen(
                                isPremiumUser = isPremiumUser,
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") },
                                onOpenMusicSchool = { navController.navigate("music_school") },
                                onAskAiTutor = { prompt -> askAiAndNavigate(prompt) }
                            )
                        }

                        composable("instruments") {
                            InstrumentsScreen(
                                selectedInstrumentId = selectedInstrumentId,
                                onSelectInstrument = { academyViewModel.selectInstrument(it) },
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") },
                                onAskAiTutor = { prompt -> askAiAndNavigate(prompt) }
                            )
                        }

                        composable("christian_music") {
                            ChristianMusicScreen(
                                progressList = progressList,
                                isPremiumUser = isPremiumUser,
                                onCompleteSongPractice = { song ->
                                    academyViewModel.completeLesson(
                                        courseId = "musica_cristiana",
                                        lessonId = song.id,
                                        title = song.title,
                                        category = song.category,
                                        score = 100L,
                                        xpEarned = 80L,
                                        minutesPracticed = 10L
                                    )
                                },
                                onToggleFavorite = { song ->
                                    academyViewModel.toggleFavorite(
                                        courseId = "musica_cristiana",
                                        itemId = song.id,
                                        title = song.title,
                                        category = song.category
                                    )
                                },
                                onAskAiTutor = { prompt -> askAiAndNavigate(prompt) }
                            )
                        }

                        composable("singing") {
                            SingingScreen(
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") }
                            )
                        }

                        composable("music_school") {
                            MusicSchoolScreen(
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") }
                            )
                        }

                        composable("courses") {
                            CoursesScreen(
                                progressList = progressList,
                                isPremiumUser = isPremiumUser,
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") },
                                onToggleFavorite = { course ->
                                    academyViewModel.toggleFavorite(
                                        courseId = course.id,
                                        itemId = course.id,
                                        title = course.title,
                                        category = course.academyName
                                    )
                                }
                            )
                        }

                        composable(
                            route = "course_detail/{courseId}",
                            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                        ) { entry ->
                            val courseId = entry.arguments?.getString("courseId") ?: ""
                            CourseDetailScreen(
                                courseId = courseId,
                                isPremiumUser = isPremiumUser,
                                recipientName = profile?.displayName ?: displayName ?: "Estudiante Pro",
                                onBack = { navController.popBackStack() },
                                onUpgradeToPremium = { navController.navigate("profile") },
                                onCompleteLesson = { course, lessonId, lessonTitle ->
                                    academyViewModel.completeLesson(
                                        courseId = course.id,
                                        lessonId = lessonId,
                                        title = lessonTitle,
                                        category = course.academyName,
                                        score = 100L,
                                        xpEarned = 60L,
                                        minutesPracticed = 10L
                                    )
                                },
                                onSubmitQuiz = { course, score, name ->
                                    academyViewModel.completeCourseAndIssueCertificate(course.id, score, name)
                                },
                                onAskAiTutor = { prompt -> askAiAndNavigate(prompt) }
                            )
                        }

                        composable("ai_tutor") {
                            AiTutorScreen(
                                aiViewModel = aiViewModel,
                                studentLevel = studentLevel,
                                autoSpeakReplies = autoVoice,
                                initialPrompt = pendingAiPrompt,
                                onClearInitialPrompt = { pendingAiPrompt = null }
                            )
                        }

                        composable("music_studio") {
                            MusicStudioScreen(
                                projects = projects,
                                onSaveProject = { id, title, bpm, keySig, preset, json, hasRec, recName, dur ->
                                    academyViewModel.saveStudioProject(id, title, bpm, keySig, preset, json, hasRec, recName, dur)
                                },
                                onDeleteProject = { id -> academyViewModel.deleteStudioProject(id) }
                            )
                        }

                        composable("progress") {
                            ProgressScreen(
                                profile = profile,
                                progressList = progressList,
                                certificatesCount = certificates.size,
                                onOpenCourse = { cid -> navController.navigate("course_detail/$cid") }
                            )
                        }

                        composable("certificates") {
                            CertificatesScreen(
                                certificates = certificates,
                                onExploreCourses = { navigateTop("courses") }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                profile = profile,
                                onSelectLevel = { lvl -> academyViewModel.updateProfilePreferences(skillLevel = lvl) },
                                onSelectPlan = { tier -> academyViewModel.updateProfilePreferences(planTier = tier) },
                                onNavigate = { route -> navigateTop(route) },
                                onSignOut = {
                                    signOutUser(credentialManager, scope, onSignedOut)
                                }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                profile = profile,
                                onUpdateTheme = { dark -> academyViewModel.updateProfilePreferences(darkTheme = dark) },
                                onUpdateSoundEffects = { enabled -> academyViewModel.updateProfilePreferences(soundEffectsEnabled = enabled) },
                                onUpdateVoiceTutor = { enabled -> academyViewModel.updateProfilePreferences(voiceTutorEnabled = enabled) },
                                onUpdateDailyGoal = { mins -> academyViewModel.updateProfilePreferences(dailyGoalMinutes = mins) },
                                onSignOut = {
                                    signOutUser(credentialManager, scope, onSignedOut)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
