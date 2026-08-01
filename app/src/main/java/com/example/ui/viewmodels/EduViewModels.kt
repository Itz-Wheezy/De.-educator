package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.EduDatabase
import com.example.data.models.ChatMessage
import com.example.data.models.EducationLevel
import com.example.data.models.MessageSender
import com.example.data.models.QuizQuestion
import com.example.data.models.QuizResultEntity
import com.example.data.models.SavedNoteEntity
import com.example.data.models.StudyTaskEntity
import com.example.data.models.SubjectInfo
import com.example.data.models.UserProfileEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.GeminiAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Auth ViewModel ---
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepo = AuthRepository(application)

    private val _userProfile = MutableStateFlow<UserProfileEntity?>(null)
    val userProfile: StateFlow<UserProfileEntity?> = _userProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            authRepo.userProfileFlow.collectLatest { profile ->
                _userProfile.value = profile
                if (profile != null) {
                    _isLoggedIn.value = true
                }
            }
        }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            _authError.value = "Please enter both email and password."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            val result = authRepo.login(email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                _isLoggedIn.value = true
                onSuccess()
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Login failed. Please check credentials."
            }
        }
    }

    fun signUp(
        name: String,
        email: String,
        pass: String,
        level: EducationLevel,
        schoolName: String,
        onSuccess: () -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _authError.value = "Please fill in all required fields."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            val result = authRepo.signUp(name, email, pass, level, schoolName)
            _isLoading.value = false
            if (result.isSuccess) {
                _isLoggedIn.value = true
                onSuccess()
            } else {
                _authError.value = result.exceptionOrNull()?.message ?: "Sign up failed."
            }
        }
    }

    fun loginAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val profile = authRepo.loginAsGuest()
            _userProfile.value = profile
            _isLoggedIn.value = true
            _isLoading.value = false
            onSuccess()
        }
    }

    fun logout(onLogoutDone: () -> Unit) {
        viewModelScope.launch {
            authRepo.logout()
            _isLoggedIn.value = false
            _userProfile.value = null
            onLogoutDone()
        }
    }

    fun clearError() {
        _authError.value = null
    }
}

// --- AI Homework Helper ViewModel ---
class AiHelperViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepo = GeminiAiRepository(application)
    private val db = EduDatabase.getDatabase(application)

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                sender = MessageSender.AI,
                text = "Akwaba! 👋 I am EduMate Ghana AI, your personal GES & WASSCE tutor. Ask me any homework question, formula, or upload/scan your assignment!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _savedNotes = MutableStateFlow<List<SavedNoteEntity>>(emptyList())
    val savedNotes: StateFlow<List<SavedNoteEntity>> = _savedNotes.asStateFlow()

    init {
        viewModelScope.launch {
            db.savedNoteDao().getAllSavedNotes().collectLatest { notes ->
                _savedNotes.value = notes
            }
        }
    }

    fun sendQuestion(
        prompt: String,
        subject: String = "General Education",
        level: String = "SHS",
        imageUri: String? = null
    ) {
        if (prompt.isBlank() && imageUri == null) return

        val userMsg = ChatMessage(
            sender = MessageSender.USER,
            text = prompt.ifBlank { "Scanned Homework Image Question" },
            imageUri = imageUri
        )
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isAiThinking.value = true
            val aiAnswer = aiRepo.askAiHomeworkHelper(
                userPrompt = prompt,
                subjectContext = subject,
                gradeLevel = level,
                hasImageScan = (imageUri != null)
            )
            _isAiThinking.value = false

            val aiMsg = ChatMessage(
                sender = MessageSender.AI,
                text = aiAnswer
            )
            _chatMessages.value = _chatMessages.value + aiMsg
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                sender = MessageSender.AI,
                text = "Akwaba! 👋 Chat reset. What concept or problem can I help you understand today?"
            )
        )
    }
}

// --- Subjects ViewModel ---
class SubjectsViewModel : androidx.lifecycle.ViewModel() {
    private val curriculumRepo = CurriculumRepository()

    private val _selectedLevel = MutableStateFlow(EducationLevel.SHS)
    val selectedLevel: StateFlow<EducationLevel> = _selectedLevel.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _subjects = MutableStateFlow<List<SubjectInfo>>(emptyList())
    val subjects: StateFlow<List<SubjectInfo>> = _subjects.asStateFlow()

    init {
        loadSubjectsForLevel(EducationLevel.SHS)
    }

    fun selectLevel(level: EducationLevel) {
        _selectedLevel.value = level
        loadSubjectsForLevel(level)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        val levelSubjects = curriculumRepo.getSubjectsByLevel(_selectedLevel.value)
        if (query.isBlank()) {
            _subjects.value = levelSubjects
        } else {
            _subjects.value = levelSubjects.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.code.contains(query, ignoreCase = true)
            }
        }
    }

    private fun loadSubjectsForLevel(level: EducationLevel) {
        val list = curriculumRepo.getSubjectsByLevel(level)
        if (_searchQuery.value.isBlank()) {
            _subjects.value = list
        } else {
            setSearchQuery(_searchQuery.value)
        }
    }
}

// --- Quiz ViewModel ---
class QuizViewModel(application: Application) : AndroidViewModel(application) {
    private val curriculumRepo = CurriculumRepository()
    private val db = EduDatabase.getDatabase(application)

    private val _questions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val questions: StateFlow<List<QuizQuestion>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap()) // qIndex -> optionIndex
    val selectedAnswers: StateFlow<Map<Int, Int>> = _selectedAnswers.asStateFlow()

    private val _isQuizSubmitted = MutableStateFlow(false)
    val isQuizSubmitted: StateFlow<Boolean> = _isQuizSubmitted.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _quizHistory = MutableStateFlow<List<QuizResultEntity>>(emptyList())
    val quizHistory: StateFlow<List<QuizResultEntity>> = _quizHistory.asStateFlow()

    init {
        loadQuiz("C_MATH")
        viewModelScope.launch {
            db.quizResultDao().getAllQuizResults().collectLatest { list ->
                _quizHistory.value = list
            }
        }
    }

    fun loadQuiz(subjectCode: String) {
        _questions.value = curriculumRepo.getQuizQuestions(subjectCode)
        _currentQuestionIndex.value = 0
        _selectedAnswers.value = emptyMap()
        _isQuizSubmitted.value = false
        _score.value = 0
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        if (_isQuizSubmitted.value) return
        val current = _selectedAnswers.value.toMutableMap()
        current[questionIndex] = optionIndex
        _selectedAnswers.value = current
    }

    fun nextQuestion() {
        if (_currentQuestionIndex.value < _questions.value.size - 1) {
            _currentQuestionIndex.value += 1
        }
    }

    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
        }
    }

    fun submitQuiz(subjectName: String = "WASSCE Core Maths") {
        var correct = 0
        _questions.value.forEachIndexed { index, q ->
            if (_selectedAnswers.value[index] == q.correctAnswerIndex) {
                correct += 1
            }
        }
        _score.value = correct
        _isQuizSubmitted.value = true

        viewModelScope.launch {
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            db.quizResultDao().insertQuizResult(
                QuizResultEntity(
                    subject = subjectName,
                    topic = "General Revision",
                    score = correct,
                    totalQuestions = _questions.value.size,
                    dateFormatted = dateStr
                )
            )
        }
    }
}

// --- Study Planner ViewModel ---
class StudyPlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val db = EduDatabase.getDatabase(application)
    private val taskDao = db.studyTaskDao()

    private val _tasks = MutableStateFlow<List<StudyTaskEntity>>(emptyList())
    val tasks: StateFlow<List<StudyTaskEntity>> = _tasks.asStateFlow()

    init {
        viewModelScope.launch {
            taskDao.getAllTasks().collectLatest { list ->
                if (list.isEmpty()) {
                    seedDefaultTasks()
                } else {
                    _tasks.value = list
                }
            }
        }
    }

    private suspend fun seedDefaultTasks() {
        val defaults = listOf(
            StudyTaskEntity(title = "Review WASSCE Core Maths Logarithms", subject = "Core Maths", dueDate = "Today", time = "16:00", isCompleted = false, priority = "High"),
            StudyTaskEntity(title = "Read Integrated Science Photosynthesis Notes", subject = "Integrated Science", dueDate = "Today", time = "18:30", isCompleted = false, priority = "Medium"),
            StudyTaskEntity(title = "Practice English Formal Letter Format", subject = "English", dueDate = "Tomorrow", time = "15:00", isCompleted = true, priority = "Low")
        )
        defaults.forEach { taskDao.insertTask(it) }
    }

    fun addTask(title: String, subject: String, dueDate: String, time: String, priority: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskDao.insertTask(
                StudyTaskEntity(
                    title = title,
                    subject = subject.ifBlank { "General" },
                    dueDate = dueDate.ifBlank { "Today" },
                    time = time.ifBlank { "17:00" },
                    isCompleted = false,
                    priority = priority
                )
            )
        }
    }

    fun toggleTaskCompleted(task: StudyTaskEntity) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskDao.deleteTask(taskId)
        }
    }
}
