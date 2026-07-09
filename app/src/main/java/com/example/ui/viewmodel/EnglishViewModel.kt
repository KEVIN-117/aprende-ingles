package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.speech.tts.TextToSpeech
import android.content.Intent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.Progress
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import com.example.data.repository.DailyPack
import com.example.data.repository.LanguageRepository
import com.example.data.api.GeminiService
import com.example.data.api.FirebaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.content.edit
import com.example.ui.types.Badge

class EnglishViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val sharedPrefs = application.getSharedPreferences("english_learner_prefs", Context.MODE_PRIVATE)
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val firebaseService = FirebaseService(application)
    private val repository = LanguageRepository(database.verbDao(), database.progressDao(), database.linkingWordDao(), firebaseService)
    private val geminiService = GeminiService()


    // --- Core UI State ---
    val isOnboarded = MutableStateFlow(sharedPrefs.getBoolean("is_onboarded", false))
    val selectedCategory = MutableStateFlow(sharedPrefs.getString("selected_category", "General") ?: "General")
    
    private val _availableCategories = MutableStateFlow<List<String>>(listOf("General", "Ingeniería de Software", "Medicina", "Derecho"))
    val availableCategories: StateFlow<List<String>> = _availableCategories.asStateFlow()
    
    val streak = MutableStateFlow(sharedPrefs.getInt("streak", 0))
    val totalPoints = MutableStateFlow(sharedPrefs.getInt("total_points", 0))
    val lastActiveDate = MutableStateFlow(sharedPrefs.getString("last_active_date", "") ?: "")
    val lastQuizDate = MutableStateFlow(sharedPrefs.getString("last_quiz_date", "") ?: "")

    private val _dailyPack = MutableStateFlow<DailyPack?>(null)
    val dailyPack: StateFlow<DailyPack?> = _dailyPack.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    private val _aiGenerationStatus = MutableStateFlow<String?>(null)
    val aiGenerationStatus: StateFlow<String?> = _aiGenerationStatus.asStateFlow()

    // --- Linking Words States ---
    val linkingWordsSearchQuery = MutableStateFlow("")
    val linkingWordsCurrentPage = MutableStateFlow(1)
    
    private val _linkingWordsList = MutableStateFlow<List<LinkingWord>>(emptyList())
    val linkingWordsList: StateFlow<List<LinkingWord>> = _linkingWordsList.asStateFlow()

    private val _linkingWordsTotalPages = MutableStateFlow(1)
    val linkingWordsTotalPages: StateFlow<Int> = _linkingWordsTotalPages.asStateFlow()

    private val _isLinkingWordsLoading = MutableStateFlow(false)
    val isLinkingWordsLoading: StateFlow<Boolean> = _isLinkingWordsLoading.asStateFlow()

    // TextToSpeech
    private var tts: TextToSpeech? = null

    // --- Quiz States ---
    data class QuizQuestion(
        val questionText: String,
        val options: List<String>,
        val correctAnswer: String,
        val itemType: String, // "verb"
        val itemId: String
    )

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswer = MutableStateFlow<String?>(null)
    val selectedAnswer: StateFlow<String?> = _selectedAnswer.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private val _isQuizActive = MutableStateFlow(false)
    val isQuizActive: StateFlow<Boolean> = _isQuizActive.asStateFlow()

    // --- Progress history ---
    val allProgress: StateFlow<List<Progress>> = repository.allProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayProgress: StateFlow<List<Progress>> = repository.allProgressFlow
        .map { list ->
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            list.filter { it.learnedDate == todayStr }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDaysCount: StateFlow<Int> = repository.activeDaysCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCorrectItems: StateFlow<Int> = repository.totalCorrectItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        // Initialize TTS
        tts = TextToSpeech(application, this)
        
        // Fetch categories dynamically from Firestore
        viewModelScope.launch {
            try {
                val fetchedCategories = firebaseService.fetchCategories()
                if (fetchedCategories.isNotEmpty()) {
                    _availableCategories.value = fetchedCategories
                }
            } catch (e: Exception) {
                Log.e("EnglishViewModel", "Failed to fetch categories: ${e.localizedMessage}")
            }
        }
        
        // Load initial daily pack
        viewModelScope.launch {
            // Verify if streak is broken (if more than 1 day has passed since last_active_date)
            checkStreakValidity()
            
            // Wait for the first database state, then load the pack once.
            database.verbDao().getAllVerbsFlow().first()
            loadDailyPack()
        }

        // Sync linking words and initial load
        viewModelScope.launch(Dispatchers.IO) {
            repository.syncLinkingWordsFromFirebase()
            loadLinkingWords()
        }

        // Observe search query and page changes to reload data
        viewModelScope.launch {
            combine(linkingWordsSearchQuery, linkingWordsCurrentPage) { _, _ -> }
                .collectLatest {
                    loadLinkingWords()
                }
        }
    }

    // --- TTS Callback ---
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                _isTtsReady.value = true
            }
        }
    }

    fun speak(text: String) {
        if (_isTtsReady.value) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }

    // --- Core Operations ---
    
    fun setOnboarded(category: String) {
        selectedCategory.value = category
        isOnboarded.value = true
        sharedPrefs.edit {
            putBoolean("is_onboarded", true)
                .putString("selected_category", category)
        }
        
        loadDailyPack()
    }

    fun changeCategory(category: String) {
        selectedCategory.value = category
        sharedPrefs.edit { putString("selected_category", category) }
        loadDailyPack()
    }

    fun triggerWidgetUpdate() {
        val context = getApplication<Application>()
        try {
            val verbsIntent = Intent(context, com.example.widget.VerbsWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val verbsIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, com.example.widget.VerbsWidgetProvider::class.java)
            )
            verbsIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, verbsIds)
            context.sendBroadcast(verbsIntent)
            Log.d("EnglishViewModel", "Widget update broadcast sent for VerbsWidget.")
        } catch (e: Exception) {
            Log.e("EnglishViewModel", "Failed to trigger widget update: ${e.localizedMessage}")
        }
    }

    fun loadDailyPack() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val pack = repository.getDailyPack(selectedCategory.value)
            _dailyPack.value = pack
            _isLoading.value = false
            triggerWidgetUpdate()
        }
    }

    fun updateLinkingWordsSearch(query: String) {
        linkingWordsSearchQuery.value = query
        linkingWordsCurrentPage.value = 1
    }

    fun changeLinkingWordsPage(page: Int) {
        if (page in 1.._linkingWordsTotalPages.value) {
            linkingWordsCurrentPage.value = page
        }
    }

    fun loadLinkingWords() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLinkingWordsLoading.value = true
            val query = linkingWordsSearchQuery.value
            val page = linkingWordsCurrentPage.value
            val pageSize = 4

            Log.d("EnglishViewModel", "loadLinkingWords: Query='$query', Page=$page")
            val words = repository.getLinkingWordsPage(page, pageSize, query)
            val totalCount = repository.getLinkingWordsCount(query)
            Log.d("EnglishViewModel", "loadLinkingWords: Found ${words.size} items in Room for this page. Total count=$totalCount")
            
            _linkingWordsList.value = words
            _linkingWordsTotalPages.value = maxOf(1, kotlin.math.ceil(totalCount.toDouble() / pageSize).toInt())
            _isLinkingWordsLoading.value = false
        }
    }

    // AI Generation (Gemini)
    fun generateWithGemini() {
        viewModelScope.launch {
            _isLoading.value = true
            _aiGenerationStatus.value = "Conectando con Gemini..."
            try {
                val newVerbs = geminiService.generateDailyPack(selectedCategory.value)
                if (newVerbs != null && newVerbs.isNotEmpty()) {
                    _aiGenerationStatus.value = "Guardando verbos..."
                    // Insert into local DB
                    repository.insertVerbs(newVerbs)
                    
                    // Directly assign as today's active pack
                    _dailyPack.value = DailyPack(verbs = newVerbs)
                    _aiGenerationStatus.value = "¡Verbos personalizados generados con éxito!"
                    triggerWidgetUpdate()
                } else {
                    _aiGenerationStatus.value = "No se pudo conectar o API Key faltante. Cargando lección local estándar."
                    loadDailyPack()
                }
            } catch (e: Exception) {
                _aiGenerationStatus.value = "Error al generar: ${e.localizedMessage}. Cargando lección local."
                loadDailyPack()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- Gamification logic ---

    private fun checkStreakValidity() {
        val todayStr = getTodayDateString()
        val lastActiveStr = lastActiveDate.value
        
        if (lastActiveStr.isNotEmpty() && lastActiveStr != todayStr) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            try {
                val lastDate = sdf.parse(lastActiveStr)
                val todayDate = sdf.parse(todayStr)
                if (lastDate != null && todayDate != null) {
                    val diff = todayDate.time - lastDate.time
                    val diffDays = diff / (1000 * 60 * 60 * 24)
                    if (diffDays > 1) {
                        // Streak broken
                        streak.value = 0
                        sharedPrefs.edit { putInt("streak", 0) }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun addPoints(points: Int) {
        val newPoints = totalPoints.value + points
        totalPoints.value = newPoints
        sharedPrefs.edit { putInt("total_points", newPoints) }
    }

    private fun updateStreak() {
        val todayStr = getTodayDateString()
        val lastActiveStr = lastActiveDate.value
        
        if (lastActiveStr != todayStr) {
            val newStreak = streak.value + 1
            streak.value = newStreak
            lastActiveDate.value = todayStr
            sharedPrefs.edit {
                putInt("streak", newStreak)
                    .putString("last_active_date", todayStr)
            }
        }
    }

    // --- Quiz Engine ---

    fun startQuiz() {
        val currentPack = _dailyPack.value ?: return
        if (currentPack.verbs.isEmpty()) return

        val questions = mutableListOf<QuizQuestion>()

        // Generate questions for verbs
        currentPack.verbs.forEach { verb ->
            // Question 1: Regular or Irregular
            val correctType = if (verb.isIrregular) "Irregular" else "Regular"
            questions.add(
                QuizQuestion(
                    questionText = "¿El verbo '${verb.present}' es Regular o Irregular?",
                    options = listOf("Regular", "Irregular"),
                    correctAnswer = correctType,
                    itemType = "verb",
                    itemId = verb.present
                )
            )

            // Question 2: Translation
            val wrongTranslations = currentPack.verbs.filter { it.present != verb.present }.map { it.spanish }.shuffled()
            val verbOptions = (listOf(verb.spanish) + wrongTranslations.take(2)).shuffled()
            questions.add(
                QuizQuestion(
                    questionText = "¿Cuál es el significado del verbo '${verb.present}'?",
                    options = verbOptions,
                    correctAnswer = verb.spanish,
                    itemType = "verb",
                    itemId = verb.present
                )
            )

            // Question 3: Sentence completion
            val presentRegex = Regex(verb.present, RegexOption.IGNORE_CASE)
            val pastRegex = Regex(verb.past, RegexOption.IGNORE_CASE)
            val participleRegex = Regex(verb.participle, RegexOption.IGNORE_CASE)

            var blankExample = verb.exampleEnglish
            if (verb.present.isNotEmpty()) blankExample = blankExample.replace(presentRegex, "_____")
            if (verb.past.isNotEmpty()) blankExample = blankExample.replace(pastRegex, "_____")
            if (verb.participle.isNotEmpty()) blankExample = blankExample.replace(participleRegex, "_____")

            val wrongOptions = currentPack.verbs.filter { it.present != verb.present }.map { it.present }.shuffled()
            val sentenceOptions = (listOf(verb.present) + wrongOptions.take(2)).shuffled()

            questions.add(
                QuizQuestion(
                    questionText = "Completa la oración:\n\"$blankExample\"\n\nTraducción: \"${verb.exampleSpanish}\"",
                    options = sentenceOptions,
                    correctAnswer = verb.present,
                    itemType = "verb",
                    itemId = verb.present
                )
            )
        }

        // Shuffle and select 5 unique questions
        _quizQuestions.value = questions.shuffled().take(5)
        _currentQuestionIndex.value = 0
        _selectedAnswer.value = null
        _isAnswerSubmitted.value = false
        _quizScore.value = 0
        _isQuizFinished.value = false
        _isQuizActive.value = true
    }

    fun selectAnswer(answer: String) {
        if (!_isAnswerSubmitted.value) {
            _selectedAnswer.value = answer
        }
    }

    fun submitAnswer() {
        if (_isAnswerSubmitted.value || _selectedAnswer.value == null) return
        
        val question = _quizQuestions.value[_currentQuestionIndex.value]
        val isCorrect = _selectedAnswer.value == question.correctAnswer
        _isAnswerSubmitted.value = true

        if (isCorrect) {
            _quizScore.value += 1
        }

        // Record progress in database
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertProgress(
                Progress(
                    itemId = question.itemId,
                    itemType = question.itemType,
                    learnedDate = getTodayDateString(),
                    isCorrect = isCorrect
                )
            )
        }
    }

    fun nextQuestion() {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < _quizQuestions.value.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswer.value = null
            _isAnswerSubmitted.value = false
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        _isQuizFinished.value = true
        _isQuizActive.value = false
        
        // Award points
        val earnedPoints = _quizScore.value * 10
        addPoints(earnedPoints)
        
        // Update streak and last active date if they scored at least 1 correct answer
        if (_quizScore.value > 0) {
            updateStreak()
            val todayStr = getTodayDateString()
            lastQuizDate.value = todayStr
            sharedPrefs.edit { putString("last_quiz_date", todayStr) }
        }
    }

    fun quitQuiz() {
        _isQuizActive.value = false
        _isQuizFinished.value = false
        _quizQuestions.value = emptyList()
    }

    // --- Helpers ---
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getTodayDisplayString(): String {
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
        return sdf.format(Date()).replaceFirstChar { it.uppercase() }
    }

    // Badges calculation
    fun getEarnedBadges(): List<Badge> {
        val points = totalPoints.value
        val currentStreak = streak.value
        val progressCount = allProgress.value.size

        val badgesList = mutableListOf<Badge>()

        // Points badges
        if (points >= 10) {
            badgesList.add(Badge("Principiante", "Consigue tus primeros 10 puntos.", "⭐", "Bronze"))
        }
        if (points >= 50) {
            badgesList.add(Badge("Explorador", "Consigue 50 puntos acumulados.", "⚡", "Silver"))
        }
        if (points >= 100) {
            badgesList.add(
                Badge(
                    "Maestro de Inglés",
                    "Consigue 100 puntos acumulados.",
                    "🏆",
                    "Gold"
                )
            )
        }

        // Streak badges
        if (currentStreak >= 1) {
            badgesList.add(Badge("Primer Paso", "Inicia tu racha de aprendizaje.", "🔥", "Bronze"))
        }
        if (currentStreak >= 3) {
            badgesList.add(
                Badge(
                    "Inquebrantable",
                    "Mantén una racha de 3 días consecutivos.",
                    "⚔️",
                    "Silver"
                )
            )
        }
        if (currentStreak >= 7) {
            badgesList.add(
                Badge(
                    "Fénix Constante",
                    "Mantén una racha de 7 días consecutivos.",
                    "🌟",
                    "Gold"
                )
            )
        }

        // Total items badges
        if (progressCount >= 10) {
            badgesList.add(
                Badge(
                    "Políglota Jr",
                    "Repasa 10 verbos en total.",
                    "📚",
                    "Bronze"
                )
            )
        }
        if (progressCount >= 30) {
            badgesList.add(
                Badge(
                    "Erudito de Vocabulario",
                    "Repasa 30 verbos en total.",
                    "🧠",
                    "Gold"
                )
            )
        }

        return badgesList
    }
}
