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

    @Query("SELECT * FROM message_meta WHERE threadId = :threadId")
    fun observeMessageMetaForThread(threadId: Long): Flow<List<MessageMetaEntity>>

    @Query("SELECT * FROM message_meta WHERE messageId = :messageId LIMIT 1")
    suspend fun getMessageMeta(messageId: Long): MessageMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessageMeta(meta: MessageMetaEntity)

    @Query("DELETE FROM message_meta WHERE messageId = :messageId")
    suspend fun deleteMessageMeta(messageId: Long)

    @Query("DELETE FROM message_meta WHERE threadId = :threadId")
    suspend fun deleteMessageMetaForThread(threadId: Long)
}

@Database(
    entities = [ThreadMetaEntity::class, MessageMetaEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messagesMetaDao(): MessagesMetaDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "to_messages_meta.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
