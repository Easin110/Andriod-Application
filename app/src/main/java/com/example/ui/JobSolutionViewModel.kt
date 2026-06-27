package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.JobSolutionRepository
import com.example.data.Question
import com.example.data.QuizAttemptEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    HOME, SUBJECT_LIST, PRACTICE, RESULT, BOOKMARKS, HISTORY, PROFILE
}

class JobSolutionViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = JobSolutionRepository(database.bookmarkDao(), database.quizAttemptDao())

    // Custom Navigation Backstack
    val screenStack = mutableStateListOf(Screen.HOME)
    val currentScreen: Screen get() = screenStack.lastOrNull() ?: Screen.HOME

    fun navigateTo(screen: Screen) {
        if (screenStack.lastOrNull() != screen) {
            screenStack.add(screen)
        }
        // If we navigating away from practice/search, reset search
        if (screen != Screen.HOME) {
            onSearchQueryChanged("")
        }
    }

    fun navigateBack(): Boolean {
        return if (screenStack.size > 1) {
            screenStack.removeLast()
            // Re-sync bookmark state if we return to Practice or other screens
            if (currentScreen == Screen.PRACTICE) {
                updateBookmarkStateForCurrentQuestion()
            }
            true
        } else {
            false
        }
    }

    fun navigateHome() {
        screenStack.clear()
        screenStack.add(Screen.HOME)
        onSearchQueryChanged("")
    }

    // Static collections from repository
    val subjectsList = repository.subjectsList
    val jobSolutionsList = repository.jobSolutionsList

    // Bookmarks Flow (Room DB)
    val bookmarkedQuestions: StateFlow<List<Question>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // History Flow (Room DB)
    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.allQuizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User Profile settings (local state in memory, editable)
    var userName = mutableStateOf("চাকরি প্রত্যাশী")
    var userEmail = mutableStateOf("user@jobsolution.com")

    // Real-time Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Question>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isNotBlank()) {
                _searchResults.value = repository.searchQuestions(query)
            } else {
                _searchResults.value = emptyList()
            }
        }
    }

    // MCQ Engine state
    var currentTopic = mutableStateOf("")
    val currentQuestions = mutableStateListOf<Question>()
    var currentQuestionIndex = mutableStateOf(0)
    var isAnswered = mutableStateOf(false)
    var selectedOptionIndex = mutableStateOf<Int?>(null)

    var correctCount = mutableStateOf(0)
    var wrongCount = mutableStateOf(0)
    var skippedCount = mutableStateOf(0)

    var isCurrentQuestionBookmarked = mutableStateOf(false)
    private var bookmarkCheckJob: Job? = null

    // Shared Bengali Toast Event Flow
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastEvent.emit(message)
        }
    }

    fun startPractice(topicName: String) {
        currentTopic.value = topicName
        val questions = repository.getQuestionsForSubject(topicName).shuffled()
        currentQuestions.clear()
        currentQuestions.addAll(questions)
        currentQuestionIndex.value = 0
        isAnswered.value = false
        selectedOptionIndex.value = null
        correctCount.value = 0
        wrongCount.value = 0
        skippedCount.value = 0
        
        updateBookmarkStateForCurrentQuestion()
        navigateTo(Screen.PRACTICE)
    }

    fun selectOption(optionIdx: Int) {
        if (isAnswered.value) return
        selectedOptionIndex.value = optionIdx
        isAnswered.value = true
        val question = currentQuestions[currentQuestionIndex.value]
        if (optionIdx == question.correctIndex) {
            correctCount.value++
        } else {
            wrongCount.value++
        }
    }

    fun nextQuestion() {
        val nextIdx = currentQuestionIndex.value + 1
        if (nextIdx < currentQuestions.size) {
            currentQuestionIndex.value = nextIdx
            isAnswered.value = false
            selectedOptionIndex.value = null
            updateBookmarkStateForCurrentQuestion()
        } else {
            finishQuiz()
        }
    }

    fun skipQuestion() {
        if (isAnswered.value) return
        skippedCount.value++
        nextQuestion()
    }

    fun updateBookmarkStateForCurrentQuestion() {
        bookmarkCheckJob?.cancel()
        val idx = currentQuestionIndex.value
        if (idx >= 0 && idx < currentQuestions.size) {
            val q = currentQuestions[idx]
            bookmarkCheckJob = viewModelScope.launch {
                repository.isBookmarked(q.questionText).collect { bookmarked ->
                    isCurrentQuestionBookmarked.value = bookmarked
                }
            }
        } else {
            isCurrentQuestionBookmarked.value = false
        }
    }

    fun toggleBookmarkCurrentQuestion() {
        val idx = currentQuestionIndex.value
        if (idx >= 0 && idx < currentQuestions.size) {
            val q = currentQuestions[idx]
            viewModelScope.launch {
                val bookmarked = isCurrentQuestionBookmarked.value
                if (bookmarked) {
                    repository.removeBookmark(q.questionText)
                    showToast("পছন্দের তালিকা থেকে সরানো হয়েছে")
                } else {
                    repository.addBookmark(q)
                    showToast("পছন্দের তালিকায় যুক্ত করা হয়েছে")
                }
            }
        }
    }

    fun removeBookmark(questionText: String) {
        viewModelScope.launch {
            repository.removeBookmark(questionText)
            showToast("পছন্দের তালিকা থেকে সরানো হয়েছে")
        }
    }

    private fun finishQuiz() {
        viewModelScope.launch {
            repository.saveQuizAttempt(
                subject = currentTopic.value,
                correct = correctCount.value,
                wrong = wrongCount.value,
                skipped = skippedCount.value,
                total = currentQuestions.size
            )
        }
        navigateTo(Screen.RESULT)
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAttempts()
            showToast("অনুশীলনের ইতিহাস মুছে ফেলা হয়েছে")
        }
    }
}
