package com.example.data.dao

import androidx.room.*
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InprepDao {

    // --- Tasks Queries ---
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasksFlow(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, dueDate ASC")
    fun getActiveTasksFlow(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)


    // --- Study Sessions Queries ---
    @Query("SELECT * FROM study_sessions ORDER BY timestamp DESC")
    fun getAllSessionsFlow(): Flow<List<StudySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySession)

    @Delete
    suspend fun deleteSession(session: StudySession)


    // --- Study Groups Queries ---
    @Query("SELECT * FROM study_groups ORDER BY memberCount DESC")
    fun getAllGroupsFlow(): Flow<List<StudyGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: StudyGroup)

    @Update
    suspend fun updateGroup(group: StudyGroup)

    @Delete
    suspend fun deleteGroup(group: StudyGroup)


    // --- User Progress Queries ---
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getUserProgressFlow(): Flow<UserProgress?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgressOnce(): UserProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProgress(progress: UserProgress)

    @Update
    suspend fun updateUserProgress(progress: UserProgress)


    // --- Media Resources Queries ---
    @Query("SELECT * FROM media_resources ORDER BY title ASC")
    fun getAllMediaFlow(): Flow<List<MediaResource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaResource)

    @Update
    suspend fun updateMedia(media: MediaResource)

    @Delete
    suspend fun deleteMedia(media: MediaResource)


    // --- Study Reminders Queries ---
    @Query("SELECT * FROM study_reminders ORDER BY hour ASC, minute ASC")
    fun getAllRemindersFlow(): Flow<List<StudyReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: StudyReminder)

    @Update
    suspend fun updateReminder(reminder: StudyReminder)

    @Delete
    suspend fun deleteReminder(reminder: StudyReminder)


    // --- Group Tasks Queries ---
    @Query("SELECT * FROM group_tasks WHERE groupId = :groupId ORDER BY id ASC")
    fun getGroupTasksFlow(groupId: Int): Flow<List<GroupTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupTask(groupTask: GroupTask)

    @Update
    suspend fun updateGroupTask(groupTask: GroupTask)

    @Delete
    suspend fun deleteGroupTask(groupTask: GroupTask)
}
