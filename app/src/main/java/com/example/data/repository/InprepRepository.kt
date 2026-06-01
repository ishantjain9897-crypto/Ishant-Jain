package com.example.data.repository

import com.example.data.dao.InprepDao
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.random.Random

class InprepRepository(private val dao: InprepDao) {

    val tasks: Flow<List<Task>> = dao.getAllTasksFlow()
    val activeTasks: Flow<List<Task>> = dao.getActiveTasksFlow()
    val studySessions: Flow<List<StudySession>> = dao.getAllSessionsFlow()
    val studyGroups: Flow<List<StudyGroup>> = dao.getAllGroupsFlow()
    val userProgress: Flow<UserProgress?> = dao.getUserProgressFlow()
    val mediaResources: Flow<List<MediaResource>> = dao.getAllMediaFlow()
    val studyReminders: Flow<List<StudyReminder>> = dao.getAllRemindersFlow()

    suspend fun insertTask(task: Task) = dao.insertTask(task)
    suspend fun updateTask(task: Task) = dao.updateTask(task)
    suspend fun deleteTaskById(id: Int) = dao.deleteTaskById(id)

    suspend fun completeTask(task: Task) {
        val completedTask = task.copy(
            isCompleted = true,
            completedAt = System.currentTimeMillis()
        )
        dao.updateTask(completedTask)

        // Award points & coins
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val extraPoints = when(task.priority) {
            "High" -> 50
            "Medium" -> 30
            else -> 15
        }
        val coinsAwarded = when(task.priority) {
            "High" -> 60
            "Medium" -> 35
            else -> 15
        }
        val pointsGained = task.points + extraPoints
        val newPoints = currentProgress.totalPoints + pointsGained
        val newLevel = (newPoints / 150) + 1 // Level up every 150 pts
        val newCoins = currentProgress.coins + coinsAwarded

        val updatedProgress = currentProgress.copy(
            totalPoints = newPoints,
            level = newLevel,
            lastActiveDate = System.currentTimeMillis(),
            coins = newCoins
        )
        dao.insertUserProgress(updatedProgress)

        // Update group activity
        val groups = dao.getAllGroupsFlow().firstOrNull() ?: emptyList()
        val joinedGroup = groups.firstOrNull { it.isJoined }
        if (joinedGroup != null) {
            val activityText = "${currentProgress.displayName} completed priority (${task.priority}) task: \"${task.title}\"! (+${pointsGained} XP, +${coinsAwarded} Coins)"
            dao.updateGroup(joinedGroup.copy(recentActivity = activityText))
        }
    }

    suspend fun saveStudySession(session: StudySession) {
        dao.insertSession(session)

        // Award points based on study duration
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val pointsGained = session.durationMinutes + (session.focusScore * 5)
        val newPoints = currentProgress.totalPoints + pointsGained
        val newLevel = (newPoints / 150) + 1

        val hasStudiedToday = (System.currentTimeMillis() - currentProgress.lastActiveDate) < 24 * 60 * 60 * 1000
        val newStreak = if (hasStudiedToday) {
            currentProgress.streakDays
        } else {
            currentProgress.streakDays + 1
        }

        val updatedProgress = currentProgress.copy(
            totalPoints = newPoints,
            level = newLevel,
            streakDays = if (newStreak == 0) 1 else newStreak,
            lastActiveDate = System.currentTimeMillis()
        )
        dao.insertUserProgress(updatedProgress)

        // Update group activity to notify peers
        val groups = dao.getAllGroupsFlow().firstOrNull() ?: emptyList()
        val joinedGroup = groups.firstOrNull { it.isJoined }
        if (joinedGroup != null) {
            val activityText = "${currentProgress.displayName} studied \"${session.subject}\" for ${session.durationMinutes} mins! Focus rating: ${session.focusScore}/5."
            dao.updateGroup(joinedGroup.copy(recentActivity = activityText))
        }
    }

    suspend fun triggerGoogleSignIn(email: String, displayName: String) {
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val updatedProgress = currentProgress.copy(
            email = email,
            displayName = displayName,
            profileImageIndex = Random.nextInt(1, 5)
        )
        dao.insertUserProgress(updatedProgress)
    }

    suspend fun toggleGroupJoin(group: StudyGroup) {
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val isNowJoined = !group.isJoined
        val updatedGroup = group.copy(
            isJoined = isNowJoined,
            memberCount = if (isNowJoined) group.memberCount + 1 else group.memberCount - 1,
            recentActivity = if (isNowJoined) "${currentProgress.displayName} joined the study group!" else "Keep practicing together!"
        )
        dao.updateGroup(updatedGroup)
    }

    suspend fun postGroupNote(group: StudyGroup, newNote: String) {
        val updatedGroup = group.copy(
            pinnedNotes = newNote,
            recentActivity = "Group note updated!"
        )
        dao.updateGroup(updatedGroup)
    }

    fun getGroupTasks(groupId: Int): Flow<List<GroupTask>> = dao.getGroupTasksFlow(groupId)
    suspend fun insertGroupTask(groupTask: GroupTask) = dao.insertGroupTask(groupTask)
    suspend fun updateGroupTask(groupTask: GroupTask) = dao.updateGroupTask(groupTask)
    suspend fun deleteGroupTask(groupTask: GroupTask) = dao.deleteGroupTask(groupTask)

    suspend fun insertGroup(group: StudyGroup) = dao.insertGroup(group)
    suspend fun updateGroup(group: StudyGroup) = dao.updateGroup(group)
    suspend fun updateMedia(media: MediaResource) = dao.updateMedia(media)

    suspend fun awardPoints(points: Int, activityText: String? = null) {
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val newPoints = currentProgress.totalPoints + points
        val newLevel = (newPoints / 150) + 1
        val newCoins = currentProgress.coins + points // Earn coins equal to XP scored!
        val updatedProgress = currentProgress.copy(
            totalPoints = newPoints,
            level = newLevel,
            lastActiveDate = System.currentTimeMillis(),
            coins = newCoins
        )
        dao.insertUserProgress(updatedProgress)

        if (activityText != null) {
            val groups = dao.getAllGroupsFlow().firstOrNull() ?: emptyList()
            val joinedGroup = groups.firstOrNull { it.isJoined }
            if (joinedGroup != null) {
                dao.updateGroup(joinedGroup.copy(recentActivity = activityText))
            }
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        if (currentProgress.coins >= amount) {
            val updatedProgress = currentProgress.copy(
                coins = currentProgress.coins - amount
            )
            dao.insertUserProgress(updatedProgress)
            return true
        }
        return false
    }

    suspend fun addCoins(amount: Int) {
        val currentProgress = dao.getUserProgressOnce() ?: UserProgress()
        val updatedProgress = currentProgress.copy(
            coins = currentProgress.coins + amount
        )
        dao.insertUserProgress(updatedProgress)
    }

    suspend fun insertReminder(reminder: StudyReminder) = dao.insertReminder(reminder)
    suspend fun deleteReminder(reminder: StudyReminder) = dao.deleteReminder(reminder)
    suspend fun updateReminder(reminder: StudyReminder) = dao.updateReminder(reminder)

    suspend fun simulateMediaDownload(media: MediaResource, onProgress: suspend (Int) -> Unit) {
        // Run a simulation update
        for (p in 10..100 step 15) {
            onProgress(p)
            kotlinx.coroutines.delay(200)
        }
        onProgress(100)
        val path = "/sdcard/downloads/inprep_${media.id}.mp4"
        val updated = media.copy(
            isDownloaded = true,
            localFilePath = path
        )
        dao.updateMedia(updated)
    }

    suspend fun clearDeviceDownload(media: MediaResource) {
        val updated = media.copy(
            isDownloaded = false,
            localFilePath = null
        )
        dao.updateMedia(updated)
    }

    suspend fun seedDatabaseIfEmpty() {
        // Initialize single user progress row if empty
        val progress = dao.getUserProgressOnce()
        if (progress == null) {
            dao.insertUserProgress(
                UserProgress(
                    id = 1,
                    email = "scholar.inprep@gmail.com",
                    displayName = "Ishant Jain",
                    profileImageIndex = 2,
                    totalPoints = 85,
                    streakDays = 3,
                    level = 1,
                    lastActiveDate = System.currentTimeMillis() - 4 * 3600 * 1000,
                    coins = 150
                )
            )

            // Seed default Tasks
            val initialTasks = listOf(
                Task(
                    title = "Review Calculus Limits & Continuity",
                    description = "Watch interactive video module and complete review problem sheets.",
                    priority = "High",
                    subject = "Math",
                    estimatedSlices = 3,
                    completedSlices = 1,
                    points = 30,
                    dueDate = System.currentTimeMillis() + 8 * 3600 * 1000
                ),
                Task(
                    title = "Draft Physics Lab Report - Electromagnetism",
                    description = "Write raw calculations, add standard deviations and summarize experimental conclusions.",
                    priority = "Medium",
                    subject = "Physics",
                    estimatedSlices = 4,
                    completedSlices = 0,
                    points = 45,
                    dueDate = System.currentTimeMillis() + 24 * 3600 * 1000
                ),
                Task(
                    title = "Read Chapter 4 of organic chemistry",
                    description = "Analyze hydrocarbons mechanism, reaction diagrams and functional structure.",
                    priority = "High",
                    subject = "Chemistry",
                    estimatedSlices = 2,
                    completedSlices = 2,
                    isCompleted = true,
                    points = 25,
                    dueDate = System.currentTimeMillis() - 12 * 3600 * 1000,
                    completedAt = System.currentTimeMillis() - 2 * 3600 * 1000
                ),
                Task(
                    title = "Submit Historical Revolutions Essay draft",
                    description = "Proofread introduction paragraphs, finalize annotations, and re-arrange body timeline.",
                    priority = "Low",
                    subject = "History",
                    estimatedSlices = 2,
                    completedSlices = 0,
                    points = 20,
                    dueDate = System.currentTimeMillis() + 48 * 3600 * 1000
                )
            )
            for (t in initialTasks) {
                dao.insertTask(t)
            }

            // Seed default remiders
            val initialReminders = listOf(
                StudyReminder(title = "Morning Math Sprint", subject = "Math", hour = 9, minute = 0, daysOfWeek = "Mon,Wed,Fri"),
                StudyReminder(title = "Chemistry Prep Desk", subject = "Chemistry", hour = 15, minute = 30, daysOfWeek = "Tue,Thu"),
                StudyReminder(title = "Physics Interactive Canvas", subject = "Physics", hour = 20, minute = 0, daysOfWeek = "Mon,Tue,Wed")
            )
            for (r in initialReminders) {
                dao.insertReminder(r)
            }

            // Seed default Study Groups
            val initialGroups = listOf(
                StudyGroup(
                    name = "Medical Entrance Scholars",
                    description = "Collaborative discussions on bio-chemistry, anatomy, and previous years' chemistry metrics.",
                    memberCount = 142,
                    isJoined = true,
                    pinnedNotes = "Focus on Organic Synthesis diagrams this evening! Dr. Watson is dropping guidelines.",
                    recentActivity = "Tina completed biology flashcards! (+30 points)"
                ),
                StudyGroup(
                    name = "Physics & Space Theory Club",
                    description = "Tackling quantum mechanics worksheets, mechanics exam preparative models.",
                    memberCount = 89,
                    isJoined = false,
                    pinnedNotes = "Midterm equations cheat sheet is in the shared resources.",
                    recentActivity = "Lucas added standard formula vectors sheet."
                ),
                StudyGroup(
                    name = "Calculus Wizards",
                    description = "Problem solver group focusing on derivatives, integration layers and vector calculus.",
                    memberCount = 206,
                    isJoined = false,
                    pinnedNotes = "Practice limits test happening tomorrow 5 PM.",
                    recentActivity = "Aria completed 4 Math slices! Awesome!"
                )
            )
            for (g in initialGroups) {
                dao.insertGroup(g)
            }

            // Seed default Media resources for downloading
            val initialMedia = listOf(
                MediaResource(
                    title = "Organic Chem reactions CrashCourse",
                    subject = "Chemistry",
                    type = "Video",
                    fileSizeMb = 48.5,
                    url = "local_cache://organic-crash"
                ),
                MediaResource(
                    title = "Newtonian Mechanics Formula Board PNG",
                    subject = "Physics",
                    type = "Image",
                    fileSizeMb = 3.2,
                    url = "local_cache://physics-formulas"
                ),
                MediaResource(
                    title = "Integration & Chain Rule Solved Examples PDF",
                    subject = "Math",
                    type = "PDF",
                    fileSizeMb = 12.4,
                    url = "local_cache://solved-calculus-integration"
                )
            )
            for (m in initialMedia) {
                dao.insertMedia(m)
            }

            // Seed historical Study Sessions
            val initialSessions = listOf(
                StudySession(subject = "Math", durationMinutes = 50, focusScore = 5, notes = "Fully solved all integrations limits worksheet! Feeling super prepared."),
                StudySession(subject = "Chemistry", durationMinutes = 25, focusScore = 4, notes = "Analyzed reaction steps for alkanes. Got stuck on nomenclature for a bit."),
                StudySession(subject = "History", durationMinutes = 35, focusScore = 3, notes = "Tried reading about Russian revolution. Feit a little sleepy but progressed through 3 sections.")
            )
            for (s in initialSessions) {
                dao.insertSession(s)
            }

            // Seed initial Group Tasks (Medical Entrance Scholars = id 1)
            val initialGroupTasks = listOf(
                GroupTask(groupId = 1, title = "Complete organic chemistry formula sheet", description = "Add standard hydrocarbons reaction curves.", assignedTo = "Everyone", pointsReward = 40, isCompleted = false),
                GroupTask(groupId = 1, title = "Review anatomy circulatory diagrams", description = "Annotate aortic arches and chambers.", assignedTo = "Tina Patel", pointsReward = 30, isCompleted = true),
                GroupTask(groupId = 1, title = "Mock Bio-Chem MCQ diagnostic", description = "Submit online Google Form result.", assignedTo = "Everyone", pointsReward = 50, isCompleted = false)
            )
            for (gt in initialGroupTasks) {
                dao.insertGroupTask(gt)
            }
        }
    }
}
