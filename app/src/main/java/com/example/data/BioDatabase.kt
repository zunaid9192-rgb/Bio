package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val email: String,
    val userId: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bio_notes")
data class BioNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val chapterId: Int,
    val title: String,
    val content: String,
    val highlightText: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_books")
data class VaultBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val title: String,
    val fileType: String,
    val localPath: String,
    val sizeBytes: Long,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "concept_debt")
data class ConceptDebtEntity(
    @PrimaryKey val questionId: String,
    val ownerId: String,
    val chapterId: Int,
    val questionText: String,
    val correctAnswerText: String,
    val wrongCount: Int = 1,
    val reviewStage: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastMissedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "srs_cards")
data class SrsCardEntity(
    @PrimaryKey val cardId: String,
    val ownerId: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val nextReviewAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_routine")
data class StudyRoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val dayOfWeek: Int, // 0=Sat .. 6=Fri
    val timeSlot: String,
    val chapterId: Int,
    val topic: String,
    val teacherName: String = "", // কার পড়া (teacher / tutor / coaching name)
    val isDone: Boolean = false
)

@Entity(tableName = "weak_topics")
data class WeakTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val chapterId: Int,
    val topic: String,
    val severity: String = "HIGH", // HIGH, MEDIUM, LOW
    val note: String = "",
    val isResolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerId: String,
    val chapterId: Int,
    val score: Float,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val durationSec: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface BioDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: UserAccountEntity)

    @Query("SELECT * FROM bio_notes WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeNotes(ownerId: String): Flow<List<BioNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: BioNoteEntity)

    @Query("DELETE FROM bio_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    @Query("UPDATE bio_notes SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateNotes(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM vault_books WHERE ownerId = :ownerId ORDER BY addedAt DESC")
    fun observeVaultBooks(ownerId: String): Flow<List<VaultBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultBook(book: VaultBookEntity)

    @Query("DELETE FROM vault_books WHERE id = :id")
    suspend fun deleteVaultBook(id: Int)

    @Query("UPDATE vault_books SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateVaultBooks(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM concept_debt WHERE ownerId = :ownerId AND reviewStage < 3 ORDER BY nextReviewAt ASC")
    fun observeDebt(ownerId: String): Flow<List<ConceptDebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDebt(item: ConceptDebtEntity)

    @Query("DELETE FROM concept_debt WHERE questionId = :questionId AND ownerId = :ownerId")
    suspend fun deleteDebt(questionId: String, ownerId: String)

    @Query("UPDATE concept_debt SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateDebt(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM srs_cards WHERE ownerId = :ownerId")
    fun observeSrsCards(ownerId: String): Flow<List<SrsCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSrsCard(card: SrsCardEntity)

    @Query("UPDATE srs_cards SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateSrs(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM study_routine WHERE ownerId = :ownerId ORDER BY dayOfWeek ASC, timeSlot ASC")
    fun observeRoutine(ownerId: String): Flow<List<StudyRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(item: StudyRoutineEntity)

    @Query("UPDATE study_routine SET isDone = :isDone WHERE id = :id")
    suspend fun setRoutineDone(id: Int, isDone: Boolean)

    @Query("DELETE FROM study_routine WHERE id = :id")
    suspend fun deleteRoutine(id: Int)

    @Query("UPDATE study_routine SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateRoutine(oldOwnerId: String, newOwnerId: String)

    // Weak / Problem topics
    @Query("SELECT * FROM weak_topics WHERE ownerId = :ownerId ORDER BY isResolved ASC, createdAt DESC")
    fun observeWeakTopics(ownerId: String): Flow<List<WeakTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeakTopic(item: WeakTopicEntity)

    @Query("UPDATE weak_topics SET isResolved = :resolved WHERE id = :id")
    suspend fun setWeakTopicResolved(id: Int, resolved: Boolean)

    @Query("DELETE FROM weak_topics WHERE id = :id")
    suspend fun deleteWeakTopic(id: Int)

    @Query("UPDATE weak_topics SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateWeakTopics(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM quiz_attempts WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeAttempts(ownerId: String): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("UPDATE quiz_attempts SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun migrateAttempts(oldOwnerId: String, newOwnerId: String)

    @Query("SELECT * FROM bio_notes WHERE ownerId = :ownerId")
    suspend fun getAllNotes(ownerId: String): List<BioNoteEntity>

    @Query("SELECT * FROM concept_debt WHERE ownerId = :ownerId")
    suspend fun getAllDebt(ownerId: String): List<ConceptDebtEntity>

    @Query("SELECT * FROM study_routine WHERE ownerId = :ownerId")
    suspend fun getAllRoutine(ownerId: String): List<StudyRoutineEntity>

    @Query("SELECT * FROM weak_topics WHERE ownerId = :ownerId")
    suspend fun getAllWeakTopics(ownerId: String): List<WeakTopicEntity>

    @Query("SELECT * FROM quiz_attempts WHERE ownerId = :ownerId")
    suspend fun getAllAttempts(ownerId: String): List<QuizAttemptEntity>
}

@Database(
    entities = [
        UserAccountEntity::class,
        BioNoteEntity::class,
        VaultBookEntity::class,
        ConceptDebtEntity::class,
        SrsCardEntity::class,
        StudyRoutineEntity::class,
        WeakTopicEntity::class,
        QuizAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BioDatabase : RoomDatabase() {
    abstract fun bioDao(): BioDao

    companion object {
        @Volatile
        private var INSTANCE: BioDatabase? = null

        fun getInstance(context: Context): BioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BioDatabase::class.java,
                    "biobeans_offline_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
