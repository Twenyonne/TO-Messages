package com.example.data.local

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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "thread_meta")
data class ThreadMetaEntity(
    @PrimaryKey val threadId: Long,
    val address: String = "",
    val isPinned: Boolean = false,
    val pinOrder: Long = 0L,
    val isMuted: Boolean = false,
    val bubbleStyleOverride: String? = null, // null | "blue" | "green"
    val draftText: String = "",
    val preferredSubId: Int = -1,
    val customName: String? = null,
    val customAvatarUri: String? = null,
    val chatBackgroundKey: String? = null,
    val incomingBubbleStyleOverride: String? = null,
)

@Entity(tableName = "message_meta")
data class MessageMetaEntity(
    @PrimaryKey val messageId: Long,
    val threadId: Long,
    val reactionEmoji: String? = null,
    val replyToMessageId: Long? = null,
    val replyToPreview: String? = null,
    val sendEffect: String? = null, // null | "slam" | "gentle" | "confetti" | "hearts"
)

@Entity(tableName = "cached_conversations")
data class CachedConversationEntity(
    @PrimaryKey val threadId: Long,
    val address: String,
    val displayName: String,
    val photoUri: String?,
    val snippet: String,
    val timestamp: Long,
    val unreadCount: Int,
    val lastMessageOutgoing: Boolean,
    val colorIndex: Int,
    val isKnownContact: Boolean,
)

@Entity(tableName = "scheduled_messages")
data class ScheduledMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val threadId: Long,
    val address: String,
    val displayName: String,
    val body: String,
    val subId: Int,
    val scheduledAtMillis: Long,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface MessagesMetaDao {
    @Query("SELECT * FROM thread_meta")
    fun observeAllThreadMeta(): Flow<List<ThreadMetaEntity>>

    @Query("SELECT * FROM thread_meta WHERE threadId = :threadId LIMIT 1")
    suspend fun getThreadMeta(threadId: Long): ThreadMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThreadMeta(meta: ThreadMetaEntity)

    @Query("DELETE FROM thread_meta WHERE threadId = :threadId")
    suspend fun deleteThreadMeta(threadId: Long)

    @Query("UPDATE thread_meta SET chatBackgroundKey = NULL WHERE chatBackgroundKey IS NOT NULL")
    suspend fun clearAllChatBackgroundOverrides()

    @Query("SELECT * FROM message_meta WHERE threadId = :threadId")
    fun observeMessageMetaForThread(threadId: Long): Flow<List<MessageMetaEntity>>

    @Query("SELECT * FROM message_meta WHERE threadId = :threadId")
    suspend fun observeMessageMetaForThreadOnce(threadId: Long): List<MessageMetaEntity>

    @Query("SELECT * FROM message_meta WHERE messageId = :messageId LIMIT 1")
    suspend fun getMessageMeta(messageId: Long): MessageMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessageMeta(meta: MessageMetaEntity)

    @Query("DELETE FROM message_meta WHERE messageId = :messageId")
    suspend fun deleteMessageMeta(messageId: Long)

    @Query("DELETE FROM message_meta WHERE threadId = :threadId")
    suspend fun deleteMessageMetaForThread(threadId: Long)

    // Fast startup conversation cache
    @Query("SELECT * FROM cached_conversations ORDER BY timestamp DESC")
    suspend fun getCachedConversations(): List<CachedConversationEntity>

    @Query("DELETE FROM cached_conversations")
    suspend fun clearCachedConversations()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedConversations(items: List<CachedConversationEntity>)

    // Scheduled SMS queue
    @Query("SELECT * FROM scheduled_messages WHERE threadId = :threadId ORDER BY scheduledAtMillis ASC")
    fun observeScheduledForThread(threadId: Long): Flow<List<ScheduledMessageEntity>>

    @Query("SELECT * FROM scheduled_messages ORDER BY scheduledAtMillis ASC")
    suspend fun getAllScheduled(): List<ScheduledMessageEntity>

    @Query("SELECT * FROM scheduled_messages WHERE id = :id LIMIT 1")
    suspend fun getScheduledById(id: Long): ScheduledMessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduled(item: ScheduledMessageEntity): Long

    @Query("DELETE FROM scheduled_messages WHERE id = :id")
    suspend fun deleteScheduled(id: Long)
}

@Database(
    entities = [
        ThreadMetaEntity::class,
        MessageMetaEntity::class,
        CachedConversationEntity::class,
        ScheduledMessageEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messagesMetaDao(): MessagesMetaDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE thread_meta ADD COLUMN customName TEXT")
                db.execSQL("ALTER TABLE thread_meta ADD COLUMN customAvatarUri TEXT")
                db.execSQL("ALTER TABLE thread_meta ADD COLUMN chatBackgroundKey TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_conversations (
                        threadId INTEGER NOT NULL PRIMARY KEY,
                        address TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        photoUri TEXT,
                        snippet TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        unreadCount INTEGER NOT NULL,
                        lastMessageOutgoing INTEGER NOT NULL,
                        colorIndex INTEGER NOT NULL,
                        isKnownContact INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS scheduled_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        threadId INTEGER NOT NULL,
                        address TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        body TEXT NOT NULL,
                        subId INTEGER NOT NULL,
                        scheduledAtMillis INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE thread_meta ADD COLUMN incomingBubbleStyleOverride TEXT")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "to_messages_meta.db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
