package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.APP_NAME
import com.example.data.APP_SUBTITLE
import com.example.data.AppLang
import com.example.data.AppScreen
import com.example.data.L
import com.example.ui.BioBeansViewModel
import com.example.ui.components.BioGradientBackground
import com.example.ui.components.TopBarControls
import com.example.ui.screens.ArenaVideosScreen
import com.example.ui.screens.Atlas3DScreen
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.BeanAiScreen
import com.example.ui.screens.BookHubScreen
import com.example.ui.screens.CommandCenterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamWarRoomScreen
import com.example.ui.screens.MemoryEngineScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.WetLabScreen
import com.example.ui.theme.BioBeansTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val vm: BioBeansViewModel = viewModel()
            val prefs by vm.prefs.collectAsStateWithLifecycle()

            BioBeansTheme(
                darkTheme = prefs.darkTheme,
                liteMode = prefs.liteMode
            ) {
                if (!prefs.isLoggedIn) {
                    val authError by vm.authError.collectAsStateWithLifecycle()
                    AuthGateScreen(
                        lang = prefs.language,
                        darkTheme = prefs.darkTheme,
                        errorMessage = authError,
                        onToggleLang = vm::toggleLanguage,
                        onToggleTheme = { vm.setDarkTheme(!prefs.darkTheme) },
                        onSignIn = vm::signIn,
                        onSignUp = vm::signUp,
                        onContinueGuest = vm::continueAsGuest,
                        onClearError = vm::clearAuthError
                    )
                } else {
                    BioBeansMainShell(vm = vm)
                }
            }
        }
    }
}

private data class NavEntry(
    val screen: AppScreen,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector
)

@Composable
private fun BioBeansMainShell(vm: BioBeansViewModel) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val vaultBooks by vm.vaultBooks.collectAsStateWithLifecycle()
    val debtItems by vm.debtItems.collectAsStateWithLifecycle()
    val srsCards by vm.srsCards.collectAsStateWithLifecycle()
    val routines by vm.routines.collectAsStateWithLifecycle()
    val weakTopics by vm.weakTopics.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val isAiLoading by vm.isAiLoading.collectAsStateWithLifecycle()
    val readerAiText by vm.readerAiText.collectAsStateWithLifecycle()
    val readerAiLoading by vm.readerAiLoading.collectAsStateWithLifecycle()
    val pomodoro by vm.pomodoro.collectAsStateWithLifecycle()
    val importedFriends by vm.importedFriends.collectAsStateWithLifecycle()
    val lastChallengeCode by vm.lastChallengeCode.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val lang = prefs.language

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearStatus()
        }
    }

    if (currentScreen != AppScreen.DASHBOARD) {
        BackHandler { vm.navigate(AppScreen.DASHBOARD) }
    }

    val bottomItems = listOf(
        NavEntry(AppScreen.DASHBOARD, "হোম", "Home", Icons.Filled.Home),
        NavEntry(AppScreen.BOOK_HUB, "বই", "Book", Icons.AutoMirrored.Filled.MenuBook),
        NavEntry(AppScreen.ATLAS_3D, "3D", "3D", Icons.Filled.ViewInAr),
        NavEntry(AppScreen.WET_LAB, "ল্যাব", "Lab", Icons.Filled.Science),
        NavEntry(AppScreen.BEAN_AI, "BeanAI", "BeanAI", Icons.Filled.AutoAwesome)
    )

    val railItems = listOf(
        NavEntry(AppScreen.DASHBOARD, "হোম", "Home", Icons.Filled.Home),
        NavEntry(AppScreen.BOOK_HUB, "বই হাব", "Books", Icons.AutoMirrored.Filled.MenuBook),
        NavEntry(AppScreen.ATLAS_3D, "3D অ্যাটলাস", "3D Atlas", Icons.Filled.ViewInAr),
        NavEntry(AppScreen.WET_LAB, "ওয়েট-ল্যাব", "Wet-Lab", Icons.Filled.Science),
        NavEntry(AppScreen.MEMORY, "স্মৃতি", "Memory", Icons.Filled.Psychology),
        NavEntry(AppScreen.BEAN_AI, "BeanAI", "BeanAI", Icons.Filled.AutoAwesome),
        NavEntry(AppScreen.EXAM_WAR_ROOM, "পরীক্ষা", "Exams", Icons.Filled.Quiz),
        NavEntry(AppScreen.COMMAND_CENTER, "কমান্ড", "Focus", Icons.Filled.Schedule),
        NavEntry(AppScreen.ARENA_VIDEOS, "এরিনা", "Arena", Icons.Filled.SmartDisplay),
        NavEntry(AppScreen.SETTINGS_PROFILE, "সেটিংস", "Settings", Icons.Filled.Settings)
    )

    fun screenTitle(): Pair<String, String> = when (currentScreen) {
        AppScreen.DASHBOARD -> APP_NAME to APP_SUBTITLE
        AppScreen.BOOK_HUB -> L(lang, "স্মার্ট বুক হাব", "Smart Book Hub") to L(lang, "১৪ অধ্যায় • PDF ভল্ট • AI রিডার", "14 Chapters • Vault • AI Reader")
        AppScreen.ATLAS_3D -> L(lang, "3D অ্যাটলাস স্টুডিও", "3D Atlas Studio") to L(lang, "৯টি ইন্টারঅ্যাক্টিভ মডেল", "9 Interactive Models")
        AppScreen.WET_LAB -> L(lang, "ভার্চুয়াল ওয়েট-ল্যাব", "Virtual Wet-Lab") to L(lang, "৫টি লাইভ সিমুলেটর", "5 Live Simulators")
        AppScreen.MEMORY -> L(lang, "মেন্টাল ম্যাটার", "Memory Engine") to L(lang, "SRS • ড্রিল • Concept Debt", "SRS • Drills • Debt Vault")
        AppScreen.BEAN_AI -> "BeanAI" to L(lang, "AI বায়ো-টিউটর ও ছবি সলভার", "AI Bio-Tutor & Photo Solver")
        AppScreen.EXAM_WAR_ROOM -> L(lang, "এক্সাম ওয়ার-রুম", "Exam War-Room") to L(lang, "MCQ • সৃজনশীল • ভাইভা", "MCQ • CQ • Viva")
        AppScreen.COMMAND_CENTER -> L(lang, "স্টাডি কমান্ড", "Command Center") to L(lang, "রুটিন • পোমোডোরো • স্ট্রিক", "Routine • Pomodoro • Streak")
        AppScreen.ARENA_VIDEOS -> L(lang, "এরিনা ও স্টোরি ভল্ট", "Arena & Story Vault") to L(lang, "চ্যালেঞ্জ ও মাইক্রো-ভিডিও", "Challenges & Micro-Videos")
        AppScreen.SETTINGS_PROFILE -> L(lang, "প্রোফাইল ও ব্যাকআপ", "Profile & Backup") to L(lang, "JSON ব্যাকআপ • About", "JSON Backup • About")
    }

    val (title, subtitle) = screenTitle()

    BioGradientBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        ) {
                            bottomItems.forEach { item ->
                                val selected = currentScreen == item.screen
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.navigate(item.screen) },
                                    icon = { Icon(item.icon, contentDescription = item.labelEn) },
                                    label = { Text(L(lang, item.labelBn, item.labelEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_${item.screen.name.lowercase()}")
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
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        ) {
                            railItems.forEach { item ->
                                val selected = currentScreen == item.screen
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.navigate(item.screen) },
                                    icon = { Icon(item.icon, contentDescription = item.labelEn) },
                                    label = { Text(L(lang, item.labelBn, item.labelEn), maxLines = 1) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        TopBarControls(
                            title = title,
                            subtitle = subtitle,
                            lang = lang,
                            darkTheme = prefs.darkTheme,
                            liteMode = prefs.liteMode,
                            onToggleLang = vm::toggleLanguage,
                            onToggleTheme = { vm.setDarkTheme(!prefs.darkTheme) },
                            onToggleLite = { vm.setLiteMode(!prefs.liteMode) }
                        )

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            Crossfade(targetState = currentScreen, label = "screen_fade") { screen ->
                                when (screen) {
                                    AppScreen.DASHBOARD -> DashboardScreen(
                                        prefs = prefs,
                                        debtCount = debtItems.size,
                                        notesCount = notes.size,
                                        weakTopicsCount = weakTopics.count { !it.isResolved },
                                        onNavigate = vm::navigate
                                    )
                                    AppScreen.BOOK_HUB -> BookHubScreen(
                                        lang = lang,
                                        bookmarkedChapters = prefs.bookmarkedChapters,
                                        notes = notes,
                                        vaultBooks = vaultBooks,
                                        readerAiText = readerAiText,
                                        readerAiLoading = readerAiLoading,
                                        onToggleBookmark = vm::toggleBookmark,
                                        onSaveNote = vm::saveNote,
                                        onDeleteNote = vm::deleteNote,
                                        onImportBook = vm::importVaultBook,
                                        onDeleteVaultBook = vm::deleteVaultBook,
                                        onExplainParagraph = vm::explainParagraphWithAi,
                                        onOfflineExplain = vm::useOfflineReaderHelp
                                    )
                                    AppScreen.ATLAS_3D -> Atlas3DScreen(
                                        lang = lang,
                                        liteMode = prefs.liteMode
                                    )
                                    AppScreen.WET_LAB -> WetLabScreen(
                                        lang = lang,
                                        completedLabs = prefs.completedLabs,
                                        onMarkLabDone = vm::markLabDone
                                    )
                                    AppScreen.MEMORY -> MemoryEngineScreen(
                                        lang = lang,
                                        debtItems = debtItems,
                                        srsCards = srsCards,
                                        onRateSrs = vm::rateSrs,
                                        onResolveDebt = vm::resolveDebt
                                    )
                                    AppScreen.BEAN_AI -> BeanAiScreen(
                                        lang = lang,
                                        messages = chatMessages,
                                        isLoading = isAiLoading,
                                        onSendPrompt = vm::sendBeanAiPrompt,
                                        onOfflineHelp = vm::sendOfflineHelper,
                                        onClearChat = vm::clearChat
                                    )
                                    AppScreen.EXAM_WAR_ROOM -> ExamWarRoomScreen(
                                        lang = lang,
                                        negativeMarking = prefs.negativeMarking,
                                        lastChallengeCode = lastChallengeCode,
                                        onToggleNegative = vm::setNegativeMarking,
                                        onWrongMcq = vm::recordWrongMcq,
                                        onQuizFinished = vm::recordQuizFinish,
                                        onCopyNotice = {
                                            vm.addXpBonus(5)
                                        }
                                    )
                                    AppScreen.COMMAND_CENTER -> CommandCenterScreen(
                                        prefs = prefs,
                                        pomodoro = pomodoro,
                                        routines = routines,
                                        onSetGoalHours = vm::setDailyGoalHours,
                                        onSelectPomodoroMode = vm::selectPomodoroMode,
                                        onTogglePomodoro = vm::togglePomodoro,
                                        onResetPomodoro = vm::resetPomodoro,
                                        onAddRoutine = vm::addRoutine,
                                        onToggleRoutine = vm::toggleRoutine,
                                        onDeleteRoutine = vm::deleteRoutine
                                    )
                                    AppScreen.ARENA_VIDEOS -> ArenaVideosScreen(
                                        prefs = prefs,
                                        importedFriends = importedFriends,
                                        lastChallengeCode = lastChallengeCode,
                                        onImportChallenge = vm::importChallengeCode
                                    )
                                    AppScreen.SETTINGS_PROFILE -> ProfileSettingsScreen(
                                        prefs = prefs,
                                        routines = routines,
                                        weakTopics = weakTopics,
                                        onToggleLang = vm::toggleLanguage,
                                        onToggleDark = vm::setDarkTheme,
                                        onToggleLite = vm::setLiteMode,
                                        onUpdateProfile = vm::updateProfileInfo,
                                        onPickPhoto = vm::saveProfilePhoto,
                                        onToggleChapterDone = vm::toggleCompletedChapter,
                                        onAddRoutine = vm::addRoutine,
                                        onDeleteRoutine = vm::deleteRoutine,
                                        onAddWeakTopic = vm::addWeakTopic,
                                        onToggleWeakResolved = vm::toggleWeakTopicResolved,
                                        onDeleteWeakTopic = vm::deleteWeakTopic,
                                        onNavigate = vm::navigate,
                                        onUpgradeGuest = vm::upgradeGuest,
                                        onExportJson = vm::buildBackupJson,
                                        onImportJson = vm::importBackupJson,
                                        onLogout = vm::logout
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
