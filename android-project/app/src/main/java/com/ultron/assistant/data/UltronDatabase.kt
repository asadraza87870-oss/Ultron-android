package com.ultron.assistant.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val isDaily: Boolean = false,
    val triggerAtMs: Long,
    val enabled: Boolean = true
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val triggerAtMs: Long,
    val category: String = "general",
    val repeatRule: String = "none",
    val triggerPackage: String? = null
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val completed: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "macros")
data class MacroEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val stepsJson: String
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val packageName: String,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "expense_ledger")
data class ExpenseLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val amountInr: Double,
    val isSaving: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "command_aliases")
data class CommandAliasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val triggerPhrase: String,
    val chainedActionsJson: String
)

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey val habitName: String,
    val currentDays: Int,
    val lastCheckInEpochDay: Long
)

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey val word: String,
    val hindiMeaning: String,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "warranty_vault")
data class WarrantyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val expiryEpochMs: Long
)

@Entity(tableName = "voice_diary")
data class VoiceDiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val summary: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun observeAll(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    suspend fun getAllSync(): List<AlarmEntity>

    @Query("SELECT * FROM alarms WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): AlarmEntity?

    @Insert
    suspend fun insert(entity: AlarmEntity): Long

    @Update
    suspend fun update(entity: AlarmEntity)

    @Delete
    suspend fun delete(entity: AlarmEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY triggerAtMs ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Insert
    suspend fun insert(entity: ReminderEntity): Long

    @Delete
    suspend fun delete(entity: ReminderEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY createdAtMs DESC")
    suspend fun getAllSync(): List<NoteEntity>

    @Insert
    suspend fun insert(entity: NoteEntity): Long

    @Delete
    suspend fun delete(entity: NoteEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE completed = 0 ORDER BY createdAtMs DESC")
    suspend fun getPending(): List<TaskEntity>

    @Insert
    suspend fun insert(entity: TaskEntity): Long
}

@Dao
interface MacroDao {
    @Query("SELECT * FROM macros ORDER BY name")
    suspend fun getAllSync(): List<MacroEntity>

    @Query("SELECT * FROM macros WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): MacroEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MacroEntity): Long
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAtMs DESC")
    suspend fun getAllSync(): List<BookmarkEntity>

    @Query("SELECT * FROM bookmarks WHERE LOWER(label) LIKE '%' || LOWER(:label) || '%' LIMIT 1")
    suspend fun findByLabel(label: String): BookmarkEntity?

    @Insert
    suspend fun insert(entity: BookmarkEntity): Long
}

@Dao
interface ExpenseLedgerDao {
    @Query("SELECT COALESCE(SUM(amountInr), 0) FROM expense_ledger WHERE isSaving = 0")
    fun observeTotalExpenses(): Flow<Double>

    @Insert
    suspend fun insert(entity: ExpenseLedgerEntity): Long
}

@Dao
interface CommandAliasDao {
    @Query("SELECT * FROM command_aliases")
    suspend fun getAll(): List<CommandAliasEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CommandAliasEntity)
}

@Dao
interface StreakDao {
    @Query("SELECT MAX(currentDays) FROM streaks")
    suspend fun getMaxStreak(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StreakEntity)
}

@Dao
interface VocabularyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VocabularyEntity)
}

@Dao
interface WarrantyVaultDao {
    @Insert
    suspend fun insert(entity: WarrantyEntity)
}

@Dao
interface VoiceDiaryDao {
    @Insert
    suspend fun insert(entity: VoiceDiaryEntity)
}

@Database(
    entities = [
        AlarmEntity::class,
        ReminderEntity::class,
        NoteEntity::class,
        TaskEntity::class,
        MacroEntity::class,
        BookmarkEntity::class,
        ExpenseLedgerEntity::class,
        CommandAliasEntity::class,
        StreakEntity::class,
        VocabularyEntity::class,
        WarrantyEntity::class,
        VoiceDiaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UltronDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun reminderDao(): ReminderDao
    abstract fun noteDao(): NoteDao
    abstract fun taskDao(): TaskDao
    abstract fun macroDao(): MacroDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun expenseLedgerDao(): ExpenseLedgerDao
    abstract fun commandAliasDao(): CommandAliasDao
    abstract fun streakDao(): StreakDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun warrantyVaultDao(): WarrantyVaultDao
    abstract fun voiceDiaryDao(): VoiceDiaryDao

    companion object {
        @Volatile
        private var INSTANCE: UltronDatabase? = null

        fun getInstance(context: Context): UltronDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UltronDatabase::class.java,
                    "ultron_v3.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
