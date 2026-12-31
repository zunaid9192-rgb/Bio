package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

class BioRepository(
    private val context: Context,
    private val dao: BioDao,
    val prefs: PreferencesStore
) {
    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun signUp(name: String, email: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
                return@withContext Result.failure(IllegalArgumentException("Please enter a valid email."))
            }
            if (password.length < 4) {
                return@withContext Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
            }
            if (dao.getAccountByEmail(cleanEmail) != null) {
                return@withContext Result.failure(IllegalStateException("Account already exists for this email."))
            }
            val userId = "USR-${UUID.randomUUID().toString().take(8).uppercase()}"
            val salt = generateSalt()
            val hash = hashPassword(password, salt)
            val displayName = name.trim().ifBlank { cleanEmail.substringBefore("@") }
            dao.insertAccount(UserAccountEntity(cleanEmail, userId, displayName, salt, hash))
            prefs.saveSession(userId, displayName, cleanEmail, isGuest = false)
            seedInitialRoutineIfEmpty(userId)
            Result.success(UserSession(true, userId, displayName, cleanEmail, false))
        }

    suspend fun signIn(email: String, password: String): Result<UserSession> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase()
            val account = dao.getAccountByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalArgumentException("No account found for this email."))
            val expected = hashPassword(password, account.passwordSalt)
            if (expected != account.passwordHash) {
                return@withContext Result.failure(IllegalArgumentException("Incorrect password."))
            }
            prefs.saveSession(account.userId, account.displayName, account.email, isGuest = false)
            Result.success(UserSession(true, account.userId, account.displayName, account.email, false))
        }

    suspend fun continueAsGuest(existingGuestId: String? = null): UserSession =
        withContext(Dispatchers.IO) {
            val guestId = if (!existingGuestId.isNullOrBlank() && existingGuestId.startsWith("GUEST-")) {
                existingGuestId
            } else {
                "GUEST-BIO-${(1000..9999).random()}"
            }
            prefs.saveSession(guestId, "Guest Explorer", "", isGuest = true)
            seedInitialRoutineIfEmpty(guestId)
            UserSession(true, guestId, "Guest Explorer", "", true)
        }

    suspend fun upgradeGuestAccount(
        guestUserId: String,
        name: String,
        email: String,
        password: String
    ): Result<UserSession> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }
        if (dao.getAccountByEmail(cleanEmail) != null) {
            return@withContext Result.failure(IllegalStateException("Email is already registered."))
        }
        val newUserId = "USR-${UUID.randomUUID().toString().take(8).uppercase()}"
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val displayName = name.trim().ifBlank { cleanEmail.substringBefore("@") }
        dao.insertAccount(UserAccountEntity(cleanEmail, newUserId, displayName, salt, hash))
        dao.migrateNotes(guestUserId, newUserId)
        dao.migrateVaultBooks(guestUserId, newUserId)
        dao.migrateDebt(guestUserId, newUserId)
        dao.migrateSrs(guestUserId, newUserId)
        dao.migrateRoutine(guestUserId, newUserId)
        dao.migrateWeakTopics(guestUserId, newUserId)
        dao.migrateAttempts(guestUserId, newUserId)
        prefs.saveSession(newUserId, displayName, cleanEmail, isGuest = false)
        Result.success(UserSession(true, newUserId, displayName, cleanEmail, false))
    }

    suspend fun saveProfilePhoto(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "profile").apply { mkdirs() }
            val dest = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext Result.failure(IllegalStateException("Cannot read selected image."))
            prefs.setProfilePhotoPath(dest.absolutePath)
            Result.success(dest.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedInitialRoutineIfEmpty(ownerId: String) {
        val existing = dao.getAllRoutine(ownerId)
        if (existing.isEmpty()) {
            val defaults = listOf(
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 0, timeSlot = "07:00 PM", chapterId = 2, topic = "কোষ ও মাইটোকন্ড্রিয়া", teacherName = "Biology Batch / নিজে"),
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 1, timeSlot = "07:30 PM", chapterId = 4, topic = "সালোকসংশ্লেষণ ল্যাব", teacherName = "Science Tutor"),
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 2, timeSlot = "08:00 PM", chapterId = 6, topic = "হৃৎপিণ্ড ও রক্ত গ্রুপ", teacherName = "Biology Sir"),
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 3, timeSlot = "07:00 PM", chapterId = 8, topic = "নেফ্রন ডায়াগ্রাম", teacherName = "নিজে অনুশীলন"),
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 4, timeSlot = "08:00 PM", chapterId = 12, topic = "DNA ও মেন্ডেল সূত্র", teacherName = "Biology Sir"),
                StudyRoutineEntity(ownerId = ownerId, dayOfWeek = 5, timeSlot = "04:00 PM", chapterId = 14, topic = "সাপ্তাহিক MCQ এক্সাম", teacherName = "BioBeans Exam")
            )
            defaults.forEach { dao.insertRoutine(it) }
        }
    }

    fun observeNotes(ownerId: String): Flow<List<BioNoteEntity>> = dao.observeNotes(ownerId)
    fun observeVaultBooks(ownerId: String): Flow<List<VaultBookEntity>> = dao.observeVaultBooks(ownerId)
    fun observeDebt(ownerId: String): Flow<List<ConceptDebtEntity>> = dao.observeDebt(ownerId)
    fun observeSrsCards(ownerId: String): Flow<List<SrsCardEntity>> = dao.observeSrsCards(ownerId)
    fun observeRoutine(ownerId: String): Flow<List<StudyRoutineEntity>> = dao.observeRoutine(ownerId)
    fun observeWeakTopics(ownerId: String): Flow<List<WeakTopicEntity>> = dao.observeWeakTopics(ownerId)
    fun observeAttempts(ownerId: String): Flow<List<QuizAttemptEntity>> = dao.observeAttempts(ownerId)

    suspend fun saveNote(ownerId: String, chapterId: Int, title: String, content: String, highlight: String = "") {
        dao.insertNote(BioNoteEntity(ownerId = ownerId, chapterId = chapterId, title = title, content = content, highlightText = highlight))
        prefs.addXp(10)
    }

    suspend fun deleteNote(id: Int) = dao.deleteNote(id)

    suspend fun importBookToVault(ownerId: String, uri: Uri, displayTitle: String): Result<VaultBookEntity> =
        withContext(Dispatchers.IO) {
            try {
                val ext = if (displayTitle.lowercase().endsWith(".epub")) "EPUB" else "PDF"
                val vaultDir = File(context.filesDir, "book_vault").apply { mkdirs() }
                val dest = File(vaultDir, "book_${System.currentTimeMillis()}.${ext.lowercase()}")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file."))
                val entity = VaultBookEntity(
                    ownerId = ownerId,
                    title = displayTitle.ifBlank { "BioBeans Book.$ext" },
                    fileType = ext,
                    localPath = dest.absolutePath,
                    sizeBytes = dest.length()
                )
                dao.insertVaultBook(entity)
                prefs.addXp(25)
                Result.success(entity)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteVaultBook(book: VaultBookEntity) = withContext(Dispatchers.IO) {
        runCatching { File(book.localPath).delete() }
        dao.deleteVaultBook(book.id)
    }

    suspend fun recordDebt(ownerId: String, question: McqQuestion, lang: AppLang) {
        val oneDayMs = 86_400_000L
        dao.upsertDebt(
            ConceptDebtEntity(
                questionId = "${ownerId}_${question.id}",
                ownerId = ownerId,
                chapterId = question.chapterId,
                questionText = question.question.get(lang),
                correctAnswerText = question.options[question.correctIndex].get(lang),
                nextReviewAt = System.currentTimeMillis() + oneDayMs
            )
        )
    }

    suspend fun resolveDebtRecall(item: ConceptDebtEntity, remembered: Boolean) {
        val oneDayMs = 86_400_000L
        if (!remembered) {
            dao.upsertDebt(item.copy(wrongCount = item.wrongCount + 1, reviewStage = 0, nextReviewAt = System.currentTimeMillis() + oneDayMs))
        } else {
            val nextStage = item.reviewStage + 1
            if (nextStage >= 3) {
                dao.deleteDebt(item.questionId, item.ownerId)
                prefs.addXp(30)
            } else {
                val intervalDays = if (nextStage == 1) 3L else 7L
                dao.upsertDebt(item.copy(reviewStage = nextStage, nextReviewAt = System.currentTimeMillis() + intervalDays * oneDayMs))
                prefs.addXp(15)
            }
        }
    }

    suspend fun rateSrsCard(ownerId: String, cardId: String, existing: SrsCardEntity?, quality: Int) {
        val oneDayMs = 86_400_000L
        val reps = existing?.repetitions ?: 0
        val prevInterval = existing?.intervalDays ?: 1
        val prevEase = existing?.easeFactor ?: 2.5f
        val (newReps, newInterval, newEase) = when (quality) {
            1 -> Triple(0, 1, (prevEase - 0.2f).coerceAtLeast(1.3f))
            2 -> Triple(reps + 1, (prevInterval * 1.2f).toInt().coerceAtLeast(1), (prevEase - 0.1f).coerceAtLeast(1.3f))
            3 -> Triple(reps + 1, if (reps == 0) 1 else if (reps == 1) 3 else (prevInterval * prevEase).toInt(), prevEase)
            else -> Triple(reps + 1, if (reps == 0) 4 else (prevInterval * prevEase * 1.3f).toInt(), prevEase + 0.15f)
        }
        dao.upsertSrsCard(
            SrsCardEntity(
                cardId = cardId,
                ownerId = ownerId,
                repetitions = newReps,
                intervalDays = newInterval,
                easeFactor = newEase,
                nextReviewAt = System.currentTimeMillis() + newInterval * oneDayMs
            )
        )
        prefs.addXp(8)
    }

    suspend fun addRoutine(ownerId: String, dayOfWeek: Int, timeSlot: String, chapterId: Int, topic: String, teacherName: String) {
        dao.insertRoutine(
            StudyRoutineEntity(
                ownerId = ownerId,
                dayOfWeek = dayOfWeek,
                timeSlot = timeSlot,
                chapterId = chapterId,
                topic = topic,
                teacherName = teacherName.trim()
            )
        )
    }

    suspend fun toggleRoutine(id: Int, done: Boolean) = dao.setRoutineDone(id, done)
    suspend fun deleteRoutine(id: Int) = dao.deleteRoutine(id)

    suspend fun addWeakTopic(ownerId: String, chapterId: Int, topic: String, severity: String, note: String) {
        dao.insertWeakTopic(
            WeakTopicEntity(
                ownerId = ownerId,
                chapterId = chapterId,
                topic = topic.trim(),
                severity = severity,
                note = note.trim()
            )
        )
    }

    suspend fun toggleWeakTopicResolved(id: Int, resolved: Boolean) {
        dao.setWeakTopicResolved(id, resolved)
        if (resolved) prefs.addXp(15)
    }

    suspend fun deleteWeakTopic(id: Int) = dao.deleteWeakTopic(id)

    suspend fun recordQuizFinish(ownerId: String, chapterId: Int, score: Float, total: Int, correct: Int, wrong: Int, durationSec: Int) {
        dao.insertAttempt(QuizAttemptEntity(ownerId = ownerId, chapterId = chapterId, score = score, total = total, correct = correct, wrong = wrong, durationSec = durationSec))
        prefs.addXp((correct * 12).coerceAtLeast(10))
    }

    suspend fun exportBackupJson(state: BioPrefsState): String = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("app", "BioBeans")
            put("version", 2)
            put("credit", MANDATORY_CREDIT)
            put("exportedAt", System.currentTimeMillis())
            put("studentClass", state.studentClass)
            put("school", state.schoolOrBatch)
            put("bioLine", state.bioLine)
            put("xp", state.xpPoints)
            put("streak", state.streakDays)
            put("goalHours", state.dailyGoalHours)
            put("studiedMinutes", state.studiedMinutesToday)
            put("bookmarks", JSONArray(state.bookmarkedChapters.toList()))
            put("completedChapters", JSONArray(state.completedChapters.toList()))
            val notesArr = JSONArray()
            dao.getAllNotes(state.userId).forEach { n ->
                notesArr.put(JSONObject().apply {
                    put("chapterId", n.chapterId)
                    put("title", n.title)
                    put("content", n.content)
                    put("highlight", n.highlightText)
                })
            }
            put("notes", notesArr)
            val routineArr = JSONArray()
            dao.getAllRoutine(state.userId).forEach { r ->
                routineArr.put(JSONObject().apply {
                    put("dayOfWeek", r.dayOfWeek)
                    put("timeSlot", r.timeSlot)
                    put("chapterId", r.chapterId)
                    put("topic", r.topic)
                    put("teacherName", r.teacherName)
                    put("isDone", r.isDone)
                })
            }
            put("routines", routineArr)
            val weakArr = JSONArray()
            dao.getAllWeakTopics(state.userId).forEach { w ->
                weakArr.put(JSONObject().apply {
                    put("chapterId", w.chapterId)
                    put("topic", w.topic)
                    put("severity", w.severity)
                    put("note", w.note)
                    put("isResolved", w.isResolved)
                })
            }
            put("weakTopics", weakArr)
        }
        root.toString(2)
    }

    suspend fun importBackupJson(ownerId: String, rawJson: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val root = JSONObject(rawJson)
                if (root.optString("app") != "BioBeans") {
                    return@withContext Result.failure(IllegalArgumentException("Invalid BioBeans backup file."))
                }
                val xp = root.optInt("xp", 340)
                val streak = root.optInt("streak", 1)
                val goalHours = root.optInt("goalHours", 2)
                val studied = root.optInt("studiedMinutes", 0)
                val bmArr = root.optJSONArray("bookmarks")
                val bmSet = mutableSetOf<Int>()
                if (bmArr != null) for (i in 0 until bmArr.length()) bmSet.add(bmArr.getInt(i))
                val ccArr = root.optJSONArray("completedChapters")
                val ccSet = mutableSetOf<Int>()
                if (ccArr != null) for (i in 0 until ccArr.length()) ccSet.add(ccArr.getInt(i))

                prefs.restoreStats(
                    xp = xp,
                    streak = streak,
                    goalHours = goalHours,
                    studiedMin = studied,
                    bookmarks = bmSet,
                    completedChapters = ccSet,
                    studentClass = root.optString("studentClass"),
                    school = root.optString("school"),
                    bio = root.optString("bioLine")
                )
                val notesArr = root.optJSONArray("notes")
                var noteCount = 0
                if (notesArr != null) {
                    for (i in 0 until notesArr.length()) {
                        val o = notesArr.getJSONObject(i)
                        dao.insertNote(BioNoteEntity(ownerId = ownerId, chapterId = o.optInt("chapterId", 1), title = o.optString("title", "Imported Note"), content = o.optString("content", ""), highlightText = o.optString("highlight", "")))
                        noteCount++
                    }
                }
                val rArr = root.optJSONArray("routines")
                if (rArr != null) {
                    for (i in 0 until rArr.length()) {
                        val o = rArr.getJSONObject(i)
                        dao.insertRoutine(StudyRoutineEntity(ownerId = ownerId, dayOfWeek = o.optInt("dayOfWeek", 0), timeSlot = o.optString("timeSlot", "07:00 PM"), chapterId = o.optInt("chapterId", 1), topic = o.optString("topic", "Biology Review"), teacherName = o.optString("teacherName", ""), isDone = o.optBoolean("isDone", false)))
                    }
                }
                val wArr = root.optJSONArray("weakTopics")
                if (wArr != null) {
                    for (i in 0 until wArr.length()) {
                        val o = wArr.getJSONObject(i)
                        dao.insertWeakTopic(WeakTopicEntity(ownerId = ownerId, chapterId = o.optInt("chapterId", 1), topic = o.optString("topic", "Topic"), severity = o.optString("severity", "HIGH"), note = o.optString("note", ""), isResolved = o.optBoolean("isResolved", false)))
                    }
                }
                Result.success("Imported $noteCount notes & ${ccSet.size} completed chapters (XP $xp).")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun generateChallengeCode(score: Int, total: Int, seconds: Int, name: String): String {
        val obj = JSONObject().apply {
            put("app", "BioBeans")
            put("name", name.ifBlank { "Student" })
            put("score", score)
            put("total", total)
            put("sec", seconds)
        }
        return Base64.encodeToString(obj.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    fun parseChallengeCode(code: String): Result<LeaderboardEntry> {
        return try {
            val decoded = String(Base64.decode(code.trim(), Base64.DEFAULT), Charsets.UTF_8)
            val obj = JSONObject(decoded)
            if (obj.optString("app") != "BioBeans") {
                return Result.failure(IllegalArgumentException("Not a BioBeans challenge code."))
            }
            val score = obj.getInt("score")
            val total = obj.getInt("total").coerceAtLeast(1)
            val pct = (score * 100) / total
            Result.success(LeaderboardEntry(obj.optString("name", "Friend"), score * 20, obj.optInt("sec", 60), pct))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
