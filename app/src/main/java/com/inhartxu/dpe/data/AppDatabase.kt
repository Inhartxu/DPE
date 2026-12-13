package com.inhartxu.dpe.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    @Query("SELECT * FROM subjects ORDER BY name")
    fun subjects(): Flow<List<Subject>>

    @Insert
    suspend fun insertSubject(subject: Subject): Long

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY title")
    fun topicsOf(subjectId: Long): Flow<List<Topic>>

    @Insert
    suspend fun insertTopic(topic: Topic): Long

    @Query("SELECT * FROM topics WHERE id = :topicId")
    fun topic(topicId: Long): Flow<Topic?>

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)

    @Update
    suspend fun updateSubject(subject: Subject)

    // Al borrar una asignatura se borran también sus temas (ON DELETE CASCADE).
    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("SELECT * FROM chat_messages WHERE topicId = :topicId ORDER BY createdAt, id")
    fun chatOf(topicId: Long): Flow<List<ChatMessage>>

    @Insert
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages WHERE topicId = :topicId")
    suspend fun clearChat(topicId: Long)
}

// Versión 1 -> 2: añade la tabla del chat de dudas. Así los datos de la versión anterior se conservan.
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `chat_messages` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`topicId` INTEGER NOT NULL, " +
                "`fromUser` INTEGER NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, " +
                "FOREIGN KEY(`topicId`) REFERENCES `topics`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_topicId` ON `chat_messages` (`topicId`)")
    }
}

// Base de datos local. Las actualizaciones de la app no la borran; las migraciones
// de esquema se añadirán aquí cuando cambie la estructura.
@Database(entities = [Subject::class, Topic::class, ChatMessage::class], version = 2, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dpe.db",
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
