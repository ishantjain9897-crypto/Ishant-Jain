package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val priority: String, // "High", "Medium", "Low"
    val subject: String,
    val estimatedSlices: Int = 1,
    val completedSlices: Int = 0,
    val isCompleted: Boolean = false,
    val dueDate: Long = System.currentTimeMillis(),
    val points: Int = 20,
    val completedAt: Long? = null,
    val isSyncedCalendar: Boolean = false
) : Serializable

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val focusScore: Int = 5, // Rating 1 to 5
    val notes: String = ""
) : Serializable

@Entity(tableName = "study_groups")
data class StudyGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val memberCount: Int,
    val isJoined: Boolean = false,
    val pinnedNotes: String = "",
    val recentActivity: String = "Welcome to the group chat!",
    val isSyncedCloud: Boolean = false
) : Serializable

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1, // Singleton row
    val email: String = "guest@inprep.com",
    val displayName: String = "Guest Scholar",
    val profileImageIndex: Int = 1, // index for local drawable avatar
    val totalPoints: Int = 0,
    val streakDays: Int = 0,
    val level: Int = 1,
    val lastActiveDate: Long = System.currentTimeMillis(),
    val coins: Int = 120 // Starting coins (reward/currency)
) : Serializable

@Entity(tableName = "media_resources")
data class MediaResource(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val type: String, // "Video", "Image", "PDF"
    val url: String = "",
    val isDownloaded: Boolean = false,
    val fileSizeMb: Double = 0.0,
    val localFilePath: String? = null,
    val isSyncedDrive: Boolean = false,
    val sharedByGroupId: Int? = null
) : Serializable

@Entity(tableName = "study_reminders")
data class StudyReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val hour: Int,
    val minute: Int,
    val isActive: Boolean = true,
    val daysOfWeek: String = "Mon,Tue,Wed,Thu,Fri",
    val isSyncedCalendar: Boolean = false
) : Serializable

@Entity(tableName = "group_tasks")
data class GroupTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val title: String,
    val description: String,
    val pointsReward: Int = 40,
    val isCompleted: Boolean = false,
    val assignedTo: String = "Everyone",
    val isSyncedCloud: Boolean = false
) : Serializable
