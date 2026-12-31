package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BeanAiService
import com.example.data.AppLang
import com.example.data.AppScreen
import com.example.data.BioDatabase
import com.example.data.BioNoteEntity
import com.example.data.BioPrefsState
import com.example.data.BioRepository
import com.example.data.ChatMessage
import com.example.data.ConceptDebtEntity
import com.example.data.LeaderboardEntry
import com.example.data.McqQuestion
import com.example.data.PreferencesStore
import com.example.data.QuizAttemptEntity
import com.example.data.SrsCardEntity
import com.example.data.StudyRoutineEntity
import com.example.data.VaultBookEntity
import com.example.data.WeakTopicEntity
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "BioBeansViewModel"

data class PomodoroState(
    val modeMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class BioBeansViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = BioDatabase.getInstance(application).bioDao()
    private val prefsStore = PreferencesStore(application)
    val repo = BioRepository(application, dao, prefsStore)
    private val aiService = BeanAiService()

    val prefs: StateFlow<BioPrefsState> = prefsStore.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = BioPrefsState()
    )

    private val activeOwnerId = prefs.map { it.userId }.distinctUntilChanged()

    val notes: StateFlow<List<BioNoteEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeNotes(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultBooks: StateFlow<List<VaultBookEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeVaultBooks(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debtItems: StateFlow<List<ConceptDebtEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeDebt(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val srsCards: StateFlow<List<SrsCardEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeSrsCards(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<StudyRoutineEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeRoutine(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weakTopics: StateFlow<List<WeakTopicEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeWeakTopics(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = activeOwnerId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(emptyList()) else repo.observeAttempts(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // BeanAI state
    private val aiHistory = mutableListOf<Content>()
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Side-by-side Reader AI explanation
    private val _readerAiText = MutableStateFlow("")
    val readerAiText: StateFlow<String> = _readerAiText.asStateFlow()
    private val _readerAiLoading = MutableStateFlow(false)
    val readerAiLoading: StateFlow<Boolean> = _readerAiLoading.asStateFlow()

    // Pomodoro timer
    private val _pomodoro = MutableStateFlow(PomodoroState())
    val pomodoro: StateFlow<PomodoroState> = _pomodoro.asStateFlow()
    private var timerJob: Job? = null

    // Friend leaderboard additions from imported challenge codes
    private val _importedFriends = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val importedFriends: StateFlow<List<LeaderboardEntry>> = _importedFriends.asStateFlow()

    // Last quiz challenge code
    private val _lastChallengeCode = MutableStateFlow("")
    val lastChallengeCode: StateFlow<String> = _lastChallengeCode.asStateFlow()

    fun navigate(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            val res = repo.signIn(email, password)
            if (res.isFailure) {
                _authError.value = res.exceptionOrNull()?.message ?: "Sign in failed."
            } else {
                _currentScreen.value = AppScreen.DASHBOARD
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            val res = repo.signUp(name, email, password)
            if (res.isFailure) {
                _authError.value = res.exceptionOrNull()?.message ?: "Sign up failed."
            } else {
                _currentScreen.value = AppScreen.DASHBOARD
            }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _authError.value = null
            val existing = prefs.value.userId.takeIf { it.startsWith("GUEST-") }
            repo.continueAsGuest(existing)
            _currentScreen.value = AppScreen.DASHBOARD
        }
    }

    fun upgradeGuest(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repo.upgradeGuestAccount(prefs.value.userId, name, email, password)
            if (res.isSuccess) {
                _statusMessage.value = if (prefs.value.language == AppLang.BN) {
                    "গেস্ট প্রোফাইল সফলভাবে ফুল অ্যাকাউন্টে আপগ্রেড হয়েছে!"
                } else {
                    "Guest profile upgraded to full account with all progress saved!"
                }
                onSuccess()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.message ?: "Upgrade failed."
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            timerJob?.cancel()
            prefsStore.logout()
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (prefs.value.language == AppLang.BN) AppLang.EN else AppLang.BN
            prefsStore.setLanguage(next)
        }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefsStore.setDarkTheme(dark) }
    }

    fun setLiteMode(lite: Boolean) {
        viewModelScope.launch { prefsStore.setLiteMode(lite) }
    }

    fun setDailyGoalHours(hours: Int) {
        viewModelScope.launch { prefsStore.setDailyGoalHours(hours) }
    }

    fun setNegativeMarking(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setNegativeMarking(enabled) }
    }

    fun toggleBookmark(chapterId: Int) {
        viewModelScope.launch { prefsStore.toggleBookmark(chapterId) }
    }

    fun markLabDone(labId: String) {
        viewModelScope.launch {
            if (!prefs.value.completedLabs.contains(labId)) {
                prefsStore.markLabCompleted(labId)
                prefsStore.addXp(25)
            }
        }
    }

    fun saveNote(chapterId: Int, title: String, content: String, highlight: String = "") {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank() && (title.isNotBlank() || content.isNotBlank())) {
                repo.saveNote(owner, chapterId, title.ifBlank { "Note" }, content, highlight)
                _statusMessage.value = if (prefs.value.language == AppLang.BN) "নোট সংরক্ষিত হয়েছে (+10 XP)" else "Note saved offline (+10 XP)"
            }
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch { repo.deleteNote(id) }
    }

    fun importVaultBook(uri: Uri, title: String) {
        viewModelScope.launch {
            val owner = prefs.value.userId
            val res = repo.importBookToVault(owner, uri, title)
            _statusMessage.value = if (res.isSuccess) {
                if (prefs.value.language == AppLang.BN) "বই লোকাল ভল্টে যুক্ত হয়েছে (+25 XP)!" else "Book added to offline vault (+25 XP)!"
            } else {
                res.exceptionOrNull()?.message ?: "Failed to import file."
            }
        }
    }

    fun deleteVaultBook(book: VaultBookEntity) {
        viewModelScope.launch { repo.deleteVaultBook(book) }
    }

    fun recordWrongMcq(q: McqQuestion) {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank()) repo.recordDebt(owner, q, prefs.value.language)
        }
    }

    fun resolveDebt(item: ConceptDebtEntity, remembered: Boolean) {
        viewModelScope.launch { repo.resolveDebtRecall(item, remembered) }
    }

    fun rateSrs(cardId: String, existing: SrsCardEntity?, quality: Int) {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank()) repo.rateSrsCard(owner, cardId, existing, quality)
        }
    }

    fun updateProfileInfo(name: String, studentClass: String, school: String, bio: String) {
        viewModelScope.launch {
            prefsStore.updateProfile(name, studentClass, school, bio)
            _statusMessage.value = if (prefs.value.language == AppLang.BN) {
                "প্রোফাইল সফলভাবে আপডেট হয়েছে!"
            } else {
                "Profile updated successfully!"
            }
        }
    }

    fun saveProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val res = repo.saveProfilePhoto(uri)
            _statusMessage.value = if (res.isSuccess) {
                if (prefs.value.language == AppLang.BN) "প্রোফাইল ছবি সেভ হয়েছে!" else "Profile photo updated!"
            } else {
                res.exceptionOrNull()?.message ?: "Could not save photo."
            }
        }
    }

    fun toggleCompletedChapter(chapterId: Int) {
        viewModelScope.launch {
            prefsStore.toggleCompletedChapter(chapterId)
        }
    }

    fun addWeakTopic(chapterId: Int, topic: String, severity: String, note: String) {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank() && topic.isNotBlank()) {
                repo.addWeakTopic(owner, chapterId, topic, severity, note)
                _statusMessage.value = if (prefs.value.language == AppLang.BN) "সমস্যাযুক্ত টপিক তালিকায় যুক্ত হয়েছে।" else "Weak topic added to tracker."
            }
        }
    }

    fun toggleWeakTopicResolved(id: Int, resolved: Boolean) {
        viewModelScope.launch {
            repo.toggleWeakTopicResolved(id, resolved)
        }
    }

    fun deleteWeakTopic(id: Int) {
        viewModelScope.launch { repo.deleteWeakTopic(id) }
    }

    fun addRoutine(dayOfWeek: Int, timeSlot: String, chapterId: Int, topic: String, teacherName: String = "") {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank() && topic.isNotBlank()) {
                repo.addRoutine(owner, dayOfWeek, timeSlot, chapterId, topic, teacherName)
                _statusMessage.value = if (prefs.value.language == AppLang.BN) "শিডিউল সেভ হয়েছে!" else "Schedule saved!"
            }
        }
    }

    fun toggleRoutine(id: Int, done: Boolean) {
        viewModelScope.launch {
            repo.toggleRoutine(id, done)
            if (done) prefsStore.addXp(5)
        }
    }

    fun deleteRoutine(id: Int) {
        viewModelScope.launch { repo.deleteRoutine(id) }
    }

    fun recordQuizFinish(chapterId: Int, score: Float, total: Int, correct: Int, wrong: Int, durationSec: Int) {
        viewModelScope.launch {
            val owner = prefs.value.userId
            if (owner.isNotBlank()) {
                repo.recordQuizFinish(owner, chapterId, score, total, correct, wrong, durationSec)
                _lastChallengeCode.value = repo.generateChallengeCode(correct, total, durationSec, prefs.value.displayName)
            }
        }
    }

    fun importChallengeCode(code: String) {
        val res = repo.parseChallengeCode(code)
        if (res.isSuccess) {
            val entry = res.getOrThrow()
            _importedFriends.value = _importedFriends.value + entry
            _statusMessage.value = if (prefs.value.language == AppLang.BN) {
                "${entry.name}-এর চ্যালেঞ্জ যুক্ত হয়েছে (${entry.accuracy}%)!"
            } else {
                "Added ${entry.name}'s challenge (${entry.accuracy}%)!"
            }
        } else {
            _statusMessage.value = res.exceptionOrNull()?.message ?: "Invalid challenge code."
        }
    }

    fun addXpBonus(amount: Int) {
        viewModelScope.launch { prefsStore.addXp(amount) }
    }

    // Pomodoro Controls
    fun selectPomodoroMode(minutes: Int) {
        timerJob?.cancel()
        _pomodoro.value = _pomodoro.value.copy(
            modeMinutes = minutes,
            remainingSeconds = minutes * 60,
            isRunning = false
        )
    }

    fun togglePomodoro() {
        val cur = _pomodoro.value
        if (cur.isRunning) {
            timerJob?.cancel()
            _pomodoro.value = cur.copy(isRunning = false)
        } else {
            _pomodoro.value = cur.copy(isRunning = true)
            timerJob = viewModelScope.launch {
                while (_pomodoro.value.remainingSeconds > 0 && _pomodoro.value.isRunning) {
                    delay(1000L)
                    _pomodoro.value = _pomodoro.value.copy(
                        remainingSeconds = (_pomodoro.value.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }
                if (_pomodoro.value.remainingSeconds == 0) {
                    val finishedMinutes = _pomodoro.value.modeMinutes
                    prefsStore.addStudiedMinutes(finishedMinutes)
                    prefsStore.addXp(35)
                    _pomodoro.value = _pomodoro.value.copy(
                        isRunning = false,
                        completedSessions = _pomodoro.value.completedSessions + 1,
                        remainingSeconds = finishedMinutes * 60
                    )
                    _statusMessage.value = if (prefs.value.language == AppLang.BN) {
                        "ফোকাস সেশন সম্পন্ন! +$finishedMinutes মিনিট ও +35 XP যুক্ত হয়েছে।"
                    } else {
                        "Focus session complete! +$finishedMinutes min & +35 XP logged."
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        val m = _pomodoro.value.modeMinutes
        _pomodoro.value = _pomodoro.value.copy(remainingSeconds = m * 60, isRunning = false)
    }

    // Backup Export / Import
    suspend fun buildBackupJson(): String = repo.exportBackupJson(prefs.value)

    fun importBackupJson(raw: String) {
        viewModelScope.launch {
            val res = repo.importBackupJson(prefs.value.userId, raw)
            _statusMessage.value = res.getOrElse { it.message ?: "Import failed." }
        }
    }

    // BeanAI Chat
    fun sendBeanAiPrompt(prompt: String, attachedImage: Bitmap? = null) {
        val clean = prompt.trim()
        if (clean.isEmpty() && attachedImage == null) return
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = "user",
            text = clean.ifBlank { if (prefs.value.language == AppLang.BN) "এই ছবিটি সমাধান করো" else "Solve this biology image" },
            hasImage = attachedImage != null
        )
        val modelMsgId = UUID.randomUUID().toString()
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiLoading.value = true

        viewModelScope.launch {
            val lang = prefs.value.language
            var addedPlaceholder = false
            try {
                val reply = if (attachedImage != null) {
                    aiService.streamImageDoubt(userMsg.text, attachedImage, lang) { partial ->
                        if (!addedPlaceholder) {
                            addedPlaceholder = true
                            _chatMessages.value = _chatMessages.value + ChatMessage(modelMsgId, "model", partial)
                        } else {
                            _chatMessages.value = _chatMessages.value.map {
                                if (it.id == modelMsgId) it.copy(text = partial) else it
                            }
                        }
                    }
                } else {
                    aiService.streamReply(userMsg.text, aiHistory.toList(), lang) { partial ->
                        if (!addedPlaceholder) {
                            addedPlaceholder = true
                            _chatMessages.value = _chatMessages.value + ChatMessage(modelMsgId, "model", partial)
                        } else {
                            _chatMessages.value = _chatMessages.value.map {
                                if (it.id == modelMsgId) it.copy(text = partial) else it
                            }
                        }
                    }
                }
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(userMsg.text) })
                    aiHistory.add(content("model") { text(reply) })
                    prefsStore.addXp(5)
                } else if (!addedPlaceholder) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        modelMsgId, "model",
                        "Model returned an empty response.",
                        isError = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "BeanAI timed out", e)
                val msg = if (lang == AppLang.BN) "সময় শেষ হয়েছে (timeout)। আবার চেষ্টা করো অথবা Offline Helper ব্যবহার করো।" else "BeanAI timed out. Please retry or tap Offline Helper."
                appendOrUpdateAiError(modelMsgId, addedPlaceholder, msg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "BeanAI error", e)
                val msg = e.localizedMessage ?: "AI connection failed."
                appendOrUpdateAiError(modelMsgId, addedPlaceholder, msg)
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    private fun appendOrUpdateAiError(id: String, existed: Boolean, message: String) {
        if (existed) {
            _chatMessages.value = _chatMessages.value.map {
                if (it.id == id) it.copy(text = message, isError = true) else it
            }
        } else {
            _chatMessages.value = _chatMessages.value + ChatMessage(id, "model", message, isError = true)
        }
    }

    fun sendOfflineHelper(query: String) {
        val clean = query.trim().ifBlank { "মাইটোকন্ড্রিয়া" }
        val userMsg = ChatMessage(UUID.randomUUID().toString(), "user", clean)
        val reply = aiService.buildOfflineStudyHelp(clean, prefs.value.language)
        val botMsg = ChatMessage(UUID.randomUUID().toString(), "model", reply, isOfflineFallback = true)
        _chatMessages.value = _chatMessages.value + userMsg + botMsg
    }

    fun explainParagraphWithAi(paragraph: String, chapterTitle: String) {
        _readerAiLoading.value = true
        _readerAiText.value = ""
        viewModelScope.launch {
            try {
                aiService.explainParagraph(paragraph, chapterTitle, prefs.value.language) { partial ->
                    _readerAiText.value = partial
                }
                prefsStore.addXp(5)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Reader AI error", e)
                _readerAiText.value = "Error: ${e.localizedMessage ?: "Could not reach BeanAI."}"
            } finally {
                _readerAiLoading.value = false
            }
        }
    }

    fun useOfflineReaderHelp(paragraph: String) {
        _readerAiText.value = aiService.buildOfflineStudyHelp(paragraph.take(30), prefs.value.language)
    }

    fun clearChat() {
        aiHistory.clear()
        _chatMessages.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
