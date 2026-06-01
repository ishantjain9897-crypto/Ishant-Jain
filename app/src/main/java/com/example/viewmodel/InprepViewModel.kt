package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.api.GeminiApiClient
import com.example.data.entities.*
import com.example.data.repository.InprepRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlin.random.Random

class InprepViewModel(private val repository: InprepRepository) : ViewModel() {

    // Main DB flows mapped to StateFlows with standard timeout behavior
    val tasksState: StateFlow<List<Task>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTasksState: StateFlow<List<Task>> = repository.activeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessionsState: StateFlow<List<StudySession>> = repository.studySessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupsState: StateFlow<List<StudyGroup>> = repository.studyGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progressState: StateFlow<UserProgress?> = repository.userProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val mediaState: StateFlow<List<MediaResource>> = repository.mediaResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val remindersState: StateFlow<List<StudyReminder>> = repository.studyReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGroupId = MutableStateFlow(1)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val groupTasksState: StateFlow<List<GroupTask>> = activeGroupId
        .flatMapLatest { repository.getGroupTasks(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI/Interaction States
    val geminiRecommendation = MutableStateFlow("")
    val recommendationLoading = MutableStateFlow(false)
    val aiDoubtAnswer = MutableStateFlow("")
    val aiDoubtLoading = MutableStateFlow(false)
    val appThemeDarkMode = MutableStateFlow(true) // Default to elegant dark theme
    val activeDownloadingId = MutableStateFlow<Int?>(null)
    val downloadProgress = MutableStateFlow(0)
    val alarmActiveNotification = MutableStateFlow<String?>(null)

    // Google Services and Offline sync states
    val isNetworkAvailable = MutableStateFlow(true)
    val isSyncingCloud = MutableStateFlow(false)
    val cachedOfflineActionsCount = MutableStateFlow(0)

    // Interactive Core study timer variables
    val timerSubject = MutableStateFlow("General")
    val timerTotalSeconds = MutableStateFlow(25 * 60)
    val timerSecondsLeft = MutableStateFlow(25 * 60)
    val isTimerRunning = MutableStateFlow(false)
    val sessionFinishedPendingSave = MutableStateFlow<Int?>(null) // contains minutes studied if finished
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
        startRandomAlarmSimulator()
    }

    fun toggleDarkMode() {
        appThemeDarkMode.value = !appThemeDarkMode.value
    }

    // --- Task actions & Sync states ---
    private fun checkAndIncrementOfflineCache() {
        if (!isNetworkAvailable.value) {
            cachedOfflineActionsCount.value = cachedOfflineActionsCount.value + 1
        }
    }

    fun toggleOfflineSimulation() {
        val nextMode = !isNetworkAvailable.value
        isNetworkAvailable.value = nextMode
        if (nextMode) {
            // Simulated connection restored! Execute cloud synchronization.
            syncCloudAutomatically()
        }
    }

    fun syncCloudAutomatically() {
        viewModelScope.launch {
            isSyncingCloud.value = true
            delay(1500)
            cachedOfflineActionsCount.value = 0
            isSyncingCloud.value = false
            alarmActiveNotification.value = "☁️ GOOGLE CLOUD AUTOSYNC: Successfully synchronized all local study sessions, reminders, tasks, and study circle progress to Google Calendar & Google Drive!"
        }
    }

    fun triggerManualCloudSync() {
        if (!isNetworkAvailable.value) {
            alarmActiveNotification.value = "⚠️ OFFLINE: Please toggle connection back online to sync with Google Calendar & Google Drive."
            return
        }
        viewModelScope.launch {
            isSyncingCloud.value = true
            delay(1200)
            isSyncingCloud.value = false
            alarmActiveNotification.value = "📅 SCHEDULER & VAULT BACKUP: Google Calendar & Google Drive are fully up to date."
        }
    }

    // --- Task actions ---
    fun addNewTask(title: String, description: String, priority: String, subject: String, slices: Int) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                priority = priority,
                subject = subject,
                estimatedSlices = slices,
                points = slices * 15,
                dueDate = System.currentTimeMillis() + (24 * 3600 * 1000 * Random.nextInt(1, 4))
            )
            repository.insertTask(task)
            checkAndIncrementOfflineCache()
        }
    }

    fun completeTask(task: Task) {
        viewModelScope.launch {
            repository.completeTask(task)
            checkAndIncrementOfflineCache()
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTaskById(id)
            checkAndIncrementOfflineCache()
        }
    }

    // --- Media downloading ---
    fun downloadMediaResource(media: MediaResource) {
        if (activeDownloadingId.value != null) return // Only allow one download at a time
        viewModelScope.launch {
            activeDownloadingId.value = media.id
            downloadProgress.value = 0
            repository.simulateMediaDownload(media) { progress ->
                downloadProgress.value = progress
            }
            activeDownloadingId.value = null
            checkAndIncrementOfflineCache()
        }
    }

    fun removeMediaDownload(media: MediaResource) {
        viewModelScope.launch {
            repository.clearDeviceDownload(media)
            checkAndIncrementOfflineCache()
        }
    }

    // --- Collaborative Study groups & sharing materials ---
    fun joinOrLeaveGroup(group: StudyGroup) {
        viewModelScope.launch {
            repository.toggleGroupJoin(group)
            checkAndIncrementOfflineCache()
        }
    }

    fun postGroupNote(group: StudyGroup, content: String) {
        viewModelScope.launch {
            repository.postGroupNote(group, content)
            checkAndIncrementOfflineCache()
        }
    }

    fun createStudyGroup(name: String, description: String) {
        viewModelScope.launch {
            repository.insertGroup(
                StudyGroup(
                    name = name,
                    description = description,
                    memberCount = 1,
                    isJoined = true,
                    recentActivity = "Study Circle created by you! Invite your academic partners."
                )
            )
            checkAndIncrementOfflineCache()
        }
    }

    fun invitePeerToGroup(group: StudyGroup, peerName: String) {
         viewModelScope.launch {
             repository.updateGroup(
                 group.copy(
                     memberCount = group.memberCount + 1,
                     recentActivity = "$peerName accepted invitation and joined the group!"
                 )
             )
             checkAndIncrementOfflineCache()
         }
    }

    fun shareMaterialWithGroup(media: MediaResource, groupId: Int) {
         viewModelScope.launch {
             repository.updateMedia(media.copy(sharedByGroupId = groupId))
             checkAndIncrementOfflineCache()
             // Post activity message to study group
             val groups = groupsState.value
             val currentGroup = groups.firstOrNull { it.id == groupId }
             val username = progressState.value?.displayName ?: "Guest"
             if (currentGroup != null) {
                 val act = "$username shared a resource: \"${media.title}\" (${media.type}) with the group!"
                 repository.updateGroup(currentGroup.copy(recentActivity = act))
             }
         }
    }

    fun uploadResourceToGoogleDrive(media: MediaResource) {
         if (!isNetworkAvailable.value) {
             alarmActiveNotification.value = "⚠️ OFFLINE: Reconnect to upload files to Google Drive."
             return
         }
         viewModelScope.launch {
             isSyncingCloud.value = true
             delay(1000)
             repository.updateMedia(media.copy(isSyncedDrive = true))
             isSyncingCloud.value = false
             alarmActiveNotification.value = "☁️ GOOGLE DRIVE: Successfully uploaded and synced \"${media.title}\" into your private Google Drive!"
         }
    }

    // --- Collaborative Group Tasks ---
    fun addNewGroupTask(groupId: Int, title: String, description: String, assignedTo: String) {
        viewModelScope.launch {
            repository.insertGroupTask(
                GroupTask(
                    groupId = groupId,
                    title = title,
                    description = description,
                    assignedTo = assignedTo
                )
            )
            checkAndIncrementOfflineCache()
        }
    }

    fun completeGroupTask(groupTask: GroupTask) {
        viewModelScope.launch {
            repository.updateGroupTask(groupTask.copy(isCompleted = true))
            checkAndIncrementOfflineCache()
            
            // post alert to feed
            val groups = groupsState.value
            val currentGroup = groups.firstOrNull { it.id == groupTask.groupId }
            val username = progressState.value?.displayName ?: "Guest"
            if (currentGroup != null) {
                val act = "$username completed group task: \"${groupTask.title}\"! (+${groupTask.pointsReward} XP for group)"
                repository.updateGroup(currentGroup.copy(recentActivity = act))
            }
        }
    }

    fun deleteGroupTask(groupTask: GroupTask) {
        viewModelScope.launch {
            repository.deleteGroupTask(groupTask)
            checkAndIncrementOfflineCache()
        }
    }

    // --- Alarms / reminders ---
    fun addReminder(title: String, subject: String, hour: Int, minute: Int, days: String) {
        viewModelScope.launch {
            val r = StudyReminder(title = title, subject = subject, hour = hour, minute = minute, daysOfWeek = days)
            repository.insertReminder(r)
            checkAndIncrementOfflineCache()
        }
    }

    fun deleteReminder(reminder: StudyReminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            checkAndIncrementOfflineCache()
        }
    }

    fun toggleReminderActive(reminder: StudyReminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(isActive = !reminder.isActive))
            checkAndIncrementOfflineCache()
        }
    }

    // --- Simulated Alarms Triggering ---
    private fun startRandomAlarmSimulator() {
        // Automatically simulates periodic reminder alarms trigger on schedule so user can dismiss them
        viewModelScope.launch {
            while (true) {
                delay(90_000) // Simulates every 90 seconds in background
                val activeReminders = remindersState.value.filter { it.isActive }
                if (activeReminders.isNotEmpty() && alarmActiveNotification.value == null && !isTimerRunning.value) {
                    val alert = activeReminders.random()
                    alarmActiveNotification.value = "🔔 STUDY ALARM: Time for ${alert.title}! [Subject: ${alert.subject}]"
                }
            }
        }
    }

    fun dismissAlarm() {
        alarmActiveNotification.value = null
    }

    // --- Google Account Simulated Sign-in ---
    fun connectGoogleAccount(email: String, displayName: String) {
        viewModelScope.launch {
            repository.triggerGoogleSignIn(email, displayName)
            // also post an update message to the group
            val groups = groupsState.value
            val joinedGroup = groups.firstOrNull { it.isJoined }
            if (joinedGroup != null) {
                val act = "${displayName} connected Google Account and synchronised academic cloud stats!"
                repository.updateGroup(joinedGroup.copy(recentActivity = act))
            }
            syncCloudAutomatically()
        }
    }

    fun awardPoints(points: Int, description: String? = null) {
        viewModelScope.launch {
            repository.awardPoints(points, description)
            checkAndIncrementOfflineCache()
        }
    }

    fun spendCoins(amount: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val isSuccess = repository.spendCoins(amount)
            onResult(isSuccess)
            checkAndIncrementOfflineCache()
        }
    }

    fun addCoins(amount: Int) {
        viewModelScope.launch {
            repository.addCoins(amount)
            checkAndIncrementOfflineCache()
        }
    }

    // --- Active Study Timer Engine ---
    fun configureTimer(subject: String, minutes: Int) {
        if (isTimerRunning.value) return
        timerSubject.value = subject
        timerTotalSeconds.value = minutes * 60
        timerSecondsLeft.value = minutes * 60
        sessionFinishedPendingSave.value = null
    }

    fun startTimer() {
        if (isTimerRunning.value) return
        isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (timerSecondsLeft.value > 0) {
                delay(1000)
                timerSecondsLeft.value -= 1
            }
            // Timer Finished successfully!
            isTimerRunning.value = false
            val studiedMins = timerTotalSeconds.value / 60
            sessionFinishedPendingSave.value = studiedMins
            alarmActiveNotification.value = "🎉 SESSION COMPLETED! Outstanding work! You finished your $studiedMins minute ${timerSubject.value} study session. Set focus rating to save."
        }
    }

    fun pauseTimer() {
        isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        isTimerRunning.value = false
        timerJob?.cancel()
        timerSecondsLeft.value = timerTotalSeconds.value
    }

    fun saveStudySessionWithRating(score: Int, notes: String) {
        val mins = sessionFinishedPendingSave.value ?: return
        viewModelScope.launch {
            val session = StudySession(
                subject = timerSubject.value,
                durationMinutes = mins,
                focusScore = score,
                notes = notes
            )
            repository.saveStudySession(session)
            sessionFinishedPendingSave.value = null
        }
    }

    // --- Gemini Recommendations Generator ---
    fun fetchAiStudyRecommendations() {
        viewModelScope.launch {
            recommendationLoading.value = true
            geminiRecommendation.value = "Inprep AI is analyzing your statistics, levels, progress speed, and due exam prep items..."
            delay(800)

            if (!isNetworkAvailable.value) {
                geminiRecommendation.value = "⚡ OFFLINE fallback recommendations:\n\n1. Priorities Checklist: Tackle 'Math - Review Calculus limits' problem sheets. It is your oldest active task.\n2. Strategy: Complete 1 slice of pomodoro duration in Physics, then log notes locally.\n3. Dynamic Energy Booster: Drink a clean glass of water and rest the eyes for 4 minutes."
                recommendationLoading.value = false
                return@launch
            }

            val activeTasks = activeTasksState.value
            val recentSessions = sessionsState.value.take(5)
            val totalPts = progressState.value?.totalPoints ?: 0
            val lvl = progressState.value?.level ?: 1

            val prompt = StringBuilder()
            prompt.append("Perform a personalized academic schedule audit for the student. \n\n")
            prompt.append("Student Current Metrics: Level: $lvl, Total Points XP: $totalPts. \n")
            prompt.append("Outstanding Prep Tasks:\n")
            if (activeTasks.isEmpty()) {
                prompt.append("- No immediate tasks. Student can explore extra syllabus topics.\n")
            } else {
                activeTasks.take(4).forEach {
                    prompt.append("- [${it.priority} Priority] ${it.title} in Subject: ${it.subject} (${it.estimatedSlices} Pomodoro blocks required)\n")
                }
            }
            prompt.append("\nRecent Study Logs:\n")
            if (recentSessions.isEmpty()) {
                prompt.append("- No recent study logs. Brand new semester tracking.\n")
            } else {
                recentSessions.forEach {
                    prompt.append("- Studied ${it.subject} for ${it.durationMinutes} minutes with focus score ${it.focusScore}/5.\n")
                }
            }
            prompt.append("\nOutput 3 concise study strategy recommendations: include session lengths, subject order prioritization, and a tailored energy booster tip.")

            val result = GeminiApiClient.generatePersonalizedRecommendation(prompt.toString())
            geminiRecommendation.value = result
            recommendationLoading.value = false
        }
    }

    fun solveStudentDoubt(question: String, subject: String, classLevel: String) {
        viewModelScope.launch {
            aiDoubtLoading.value = true
            aiDoubtAnswer.value = "Inprep AI is parsing your question, referencing NCERT syllabus, BYJUS solutions, and learninsta keys... Formulating step-by-step resolution..."
            delay(800)
            val answer = GeminiApiClient.solveDoubtWithAi(question, subject, classLevel)
            aiDoubtAnswer.value = answer
            aiDoubtLoading.value = false
        }
    }

    fun joinGroupByCode(code: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val formatted = code.trim().uppercase()
            if (formatted.isBlank()) {
                onResult("Please enter a valid invite code!")
                return@launch
            }
            
            val joinedGroup = groupsState.value.firstOrNull { it.isJoined }
            if (joinedGroup != null) {
                onResult("You are already a member of '${joinedGroup.name}'! Please leave it under Study Rooms to join a new one.")
                return@launch
            }
            
            val matchingGroup = groupsState.value.firstOrNull { 
                it.name.contains(code, ignoreCase = true) || "INPREP-GP-${it.id}" == formatted 
            }
            
            if (matchingGroup != null) {
                repository.updateGroup(matchingGroup.copy(
                    isJoined = true,
                    memberCount = matchingGroup.memberCount + 1,
                    recentActivity = "A scholar joined using direct invite code $formatted! Welcome!"
                ))
                addCoins(50)
                onResult(null)
            } else {
                val newGroupName = if (formatted.startsWith("INPREP")) "Exam Prep Circle ($formatted)" else "$formatted Study Group"
                repository.insertGroup(
                    StudyGroup(
                        name = newGroupName,
                        description = "Cooperative syllabus study room joined via invite code.",
                        memberCount = 2,
                        isJoined = true,
                        recentActivity = "Study group successfully created and entered via invite code $formatted! (+50 Coins bonus)"
                    )
                )
                addCoins(50)
                onResult(null)
            }
        }
    }

    fun redeemReferralCode(code: String, onResult: (String?, Int) -> Unit) {
        viewModelScope.launch {
            val formatted = code.trim().uppercase()
            if (formatted.length < 3) {
                onResult("Referral code is too short! Enter at least 3 characters.", 0)
                return@launch
            }
            addCoins(100)
            
            val currentGroup = groupsState.value.firstOrNull { it.isJoined }
            val username = progressState.value?.displayName ?: "Scholar"
            if (currentGroup != null) {
                repository.updateGroup(currentGroup.copy(
                    recentActivity = "$username redeemed referral code $formatted and earned 🪙 100 Coins!"
                ))
            }
            onResult(null, 100)
        }
    }
}

class InprepViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = AppDatabase.getDatabase(context)
        val repo = InprepRepository(database.inprepDao())
        return InprepViewModel(repo) as T
    }
}
