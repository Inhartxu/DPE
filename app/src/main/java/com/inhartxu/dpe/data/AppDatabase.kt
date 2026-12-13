package com.inhartxu.dpe.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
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
}

// Base de datos local. Las actualizaciones de la app no la borran; las migraciones
// de esquema se añadirán aquí cuando cambie la estructura.
@Database(entities = [Subject::class, Topic::class], version = 1, exportSchema = true)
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
                ).build().also { instance = it }
            }
    }
}
