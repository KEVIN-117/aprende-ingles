package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Progress
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import com.example.data.repository.DailyPack
import com.example.ui.types.CategoryItem
import com.example.ui.types.Badge
import com.example.ui.viewmodel.EnglishViewModel
import com.example.ui.viewmodel.EnglishViewModel.QuizQuestion
import com.example.ui.theme.*
import androidx.compose.foundation.isSystemInDarkTheme
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnglishAppUI(viewModel: EnglishViewModel) {
    val isOnboarded by viewModel.isOnboarded.collectAsState()
    val isQuizActive by viewModel.isQuizActive.collectAsState()

    if (!isOnboarded) {
        OnboardingScreen(
            viewModel = viewModel,
            onStart = { category -> viewModel.setOnboarded(category) }
        )
    } else if (isQuizActive) {
        QuizScreen(viewModel = viewModel)
    } else {
        MainScreen(viewModel = viewModel)
    }
}

fun getCategoryItemForName(name: String): CategoryItem {
    return when (name) {
        "General" -> CategoryItem(
            "General",
            "Vocabulario cotidiano y conversaciones generales.",
            "🌍"
        )
        "Ingeniería de Software" -> CategoryItem(
            "Ingeniería de Software",
            "Terminología técnica: frameworks, bases de datos, APIs y lógica.",
            "💻"
        )
        "Medicina" -> CategoryItem(
            "Medicina",
            "Términos médicos, síntomas, diagnósticos y anatomía clínica.",
            "🩺"
        )
        "Derecho" -> CategoryItem(
            "Derecho",
            "Lenguaje legal, contratos, demandas, veredictos y cláusulas.",
            "⚖️"
        )
        else -> CategoryItem(name, "Vocabulario especializado y términos técnicos para $name.", "📚")
    }
}

// --- Onboarding Screen ---

@Composable
fun OnboardingScreen(viewModel: EnglishViewModel, onStart: (String) -> Unit) {
    var selectedCategory by remember { mutableStateOf("General") }
    val availableCats by viewModel.availableCategories.collectAsState()
    val categories = availableCats.map { getCategoryItemForName(it) }

    val globalGradient = GlobalGradientDark
    val glassSurface = NeonSurface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(globalGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // App Title & Stylized Pure-Compose Logo Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Aprende Inglés Diario",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Vocabulario Inteligente & Verbos Clave",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Selecciona tu área de ocupación",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Text(
                text = "Personalizaremos tu vocabulario diario de 5 palabras para ayudarte a sobresalir en tu profesión.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Occupation area list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { category ->
                    val isSelected = category.name == selectedCategory
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clickable { selectedCategory = category.name }
                            .testTag("onboarding_category_${category.name.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) glassSurface else glassSurface.copy(alpha = 0.1f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = category.icon, fontSize = 24.sp)
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = category.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onStart(selectedCategory) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_start_button"),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Comenzar Aprendizaje",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Continuar"
                    )
                }
            }
        }
    }
}


// --- Main Dashboard Screen ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: EnglishViewModel) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val dailyPack by viewModel.dailyPack.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val aiStatus by viewModel.aiGenerationStatus.collectAsState()
    val streak by viewModel.streak.collectAsState()
    val points by viewModel.totalPoints.collectAsState()
    val lastQuizDate by viewModel.lastQuizDate.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Hoy, 1: Quiz/Progreso (will integrate history here as subtabs or separate bottom items), 2: Historial, 3: Perfil
    
    val todayDateStr = viewModel.getTodayDisplayString()
    val globalGradient = GlobalGradientDark
    val glassSurface = NeonSurface
    val glassBorder = NeonSurfaceLight

    Box(modifier = Modifier.fillMaxSize().background(globalGradient)) {
        Scaffold(
            containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aprende Inglés",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    // Gamification Widgets
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Streak Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFECE0),
                            border = BorderStroke(1.dp, Color(0xFFFFB280))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🔥", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$streak d",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFD34F00)
                                )
                            }
                        }

                        // Points Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF6D0),
                            border = BorderStroke(1.dp, Color(0xFFFFD54F))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "⭐", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$points",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF8D6E00)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = glassSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = glassSurface,
                tonalElevation = 0.dp
            ) {
            val navItemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = NeonCyan,
                selectedTextColor = NeonCyan,
                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                unselectedIconColor = NeonTextSecondary,
                unselectedTextColor = NeonTextSecondary
            )
            
            NavigationBarItem(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                icon = { Icon(Icons.Default.School, contentDescription = "Hoy") },
                label = { Text("Hoy") },
                modifier = Modifier.testTag("tab_today"),
                colors = navItemColors
            )
            NavigationBarItem(
                selected = activeTab == 1,
                onClick = {activeTab = 1},
                icon = {Icon(Icons.Default.AccountTree, contentDescription = "Linking Words")},
                label = {Text("Linking Words")},
                modifier = Modifier.testTag("linking_words"),
                colors = navItemColors
            )
            NavigationBarItem(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                icon = { Icon(Icons.Default.QuestionAnswer, contentDescription = "Quiz") },
                label = { Text("Quiz") },
                modifier = Modifier.testTag("tab_quiz"),
                colors = navItemColors
            )
            NavigationBarItem(
                selected = activeTab == 3,
                onClick = { activeTab = 3 },
                icon = { Icon(Icons.Default.History, contentDescription = "Progreso") },
                label = { Text("Logros") },
                modifier = Modifier.testTag("tab_progress"),
                colors = navItemColors
            )
            NavigationBarItem(
                selected = activeTab == 4,
                onClick = { activeTab = 4 },
                icon = { Icon(Icons.Default.Person, contentDescription = "Ajustes") },
                label = { Text("Perfil") },
                modifier = Modifier.testTag("tab_settings"),
                colors = navItemColors
            )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    (slideInHorizontally { width -> if (targetState > initialState) width else -width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> if (targetState > initialState) -width else width } + fadeOut())
                },
                label = "Tab Transition"
            ) { targetTab ->
                when (targetTab) {
                    0 -> TodayTab(
                        viewModel = viewModel,
                        dailyPack = dailyPack,
                        isLoading = isLoading,
                        aiStatus = aiStatus,
                        selectedCategory = selectedCategory,
                        todayDateStr = todayDateStr
                    )
                    1 -> LinkingWordsTab(viewModel = viewModel)
                    2 -> QuizTab(
                        viewModel = viewModel,
                        lastQuizDate = lastQuizDate,
                        dailyPack = dailyPack
                    )
                    3 -> HistoryTab(viewModel = viewModel)
                    4 -> ProfileTab(
                        viewModel = viewModel,
                        selectedCategory = selectedCategory
                    )
                }
            }
        }
    }
    }
}

// --- TAB 1: Today's Lesson ---

@Composable
fun TodayProgressCard(
    todayCorrect: Int,
    todayTotal: Int
) {
    val progressFraction = if (todayTotal > 0) todayCorrect.toFloat() / todayTotal else 0.0f
    val progressPercent = (progressFraction * 100).toInt()

    val glassSurface = NeonSurface
    val glassBorder = NeonSurfaceLight

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .animateContentSize()
            .testTag("today_progress_card"),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(1.dp, glassBorder),
        colors = CardDefaults.cardColors(
            containerColor = glassSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Progreso de Hoy",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.getDefault(), "%02d", todayCorrect),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = " / 05",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Light,
                            color = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            // Circular progress indicator
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw track background circle
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        radius = size.minDimension / 2,
                        style = Stroke(width = 6.dp.toPx())
                    )
                    // Draw progress arc
                    drawArc(
                        brush = ProgressGradient,
                        startAngle = -90f,
                        sweepAngle = progressFraction * 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$progressPercent%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun TodayTab(
    viewModel: EnglishViewModel,
    dailyPack: DailyPack?,
    isLoading: Boolean,
    aiStatus: String?,
    selectedCategory: String,
    todayDateStr: String
) {
    val todayProgress by viewModel.todayProgress.collectAsState()
    val todayCorrect = todayProgress.count { it.isCorrect }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = aiStatus ?: "Cargando lección diaria...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header: Date & Occupation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = todayDateStr,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tu Lección de Hoy",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                AssistChip(
                    onClick = {},
                    label = { Text(selectedCategory) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Summary Card
            TodayProgressCard(todayCorrect = todayCorrect, todayTotal = 5)

            Spacer(modifier = Modifier.height(8.dp))

            // AI Generator Hero Banner (Gemini Promo)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¿Quieres vocabulario único?",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Genera vocabulario personalizado para tu área utilizando la IA de Gemini en tiempo real.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.generateWithGemini() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(32.dp),
                        modifier = Modifier.testTag("generate_gemini_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Generar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // List Display
            if (dailyPack == null || dailyPack.verbs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No se encontraron elementos.\nPrueba generando con Gemini AI.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(dailyPack.verbs) { verb ->
                        VerbCard(verb = verb, onSpeak = { viewModel.speak(it) })
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.startQuiz() },
                enabled = dailyPack != null && dailyPack.verbs.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("today_start_quiz_button")
            ) {
                Text(
                    text = "Iniciar Quiz Diario",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )
            }
        }
    }
}

@Composable
fun LinkingWordsTab(viewModel: EnglishViewModel) {
    val searchPattern by viewModel.linkingWordsSearchQuery.collectAsState()
    val currentPage by viewModel.linkingWordsCurrentPage.collectAsState()
    val totalPages by viewModel.linkingWordsTotalPages.collectAsState()
    val wordsList by viewModel.linkingWordsList.collectAsState()
    val isLoading by viewModel.isLinkingWordsLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Linking Words",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Conectores y transiciones para sonar más natural",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchPattern,
            onValueChange = { viewModel.updateLinkingWordsSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_linking_words"),
            placeholder = { Text("Buscar conector...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchPattern.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateLinkingWordsSearch("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpiar")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Main List Content
        if (isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (wordsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "🔍", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No se encontraron conectores",
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(wordsList) { word ->
                    LinkingWordCard(word = word, onSpeak = { viewModel.speak(it) })
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pagination Footer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.changeLinkingWordsPage(currentPage - 1) },
                    enabled = currentPage > 1,
                    modifier = Modifier.background(
                        if (currentPage > 1) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        CircleShape
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Anterior",
                        tint = if (currentPage > 1) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                }

                Text(
                    text = "Página $currentPage de $totalPages",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = { viewModel.changeLinkingWordsPage(currentPage + 1) },
                    enabled = currentPage < totalPages,
                    modifier = Modifier.background(
                        if (currentPage < totalPages) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        CircleShape
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Siguiente",
                        tint = if (currentPage < totalPages) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun LinkingWordCard(word: LinkingWord, onSpeak: (String) -> Unit) {
    val glassSurface = NeonSurface
    val glassBorder = NeonSurfaceLight

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("linking_word_card_${word.english}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = glassSurface),
        border = BorderStroke(1.dp, glassBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Word, Pronunciation and TTS Speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = word.english,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = word.pronunciation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace
                        )
                        
                        // Styled Type Badge
                        val (containerColor, contentColor) = when (word.type.lowercase().trim()) {
                            "addition", "conjunction" -> Color(0xFFE0F2F1) to Color(0xFF00796B)
                            "contrast" -> Color(0xFFFFECE0) to Color(0xFFE65100)
                            "cause", "result", "cause-effect" -> Color(0xFFEDE7F6) to Color(0xFF5E35B1)
                            "time", "sequence" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
                            else -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
                        }

                        SuggestionChip(
                            onClick = {},
                            label = { Text(word.type.replaceFirstChar { it.uppercase() }, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = containerColor,
                                labelColor = contentColor
                            ),
                            border = null
                        )
                    }
                }

                IconButton(
                    onClick = { onSpeak(word.english) },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                        .size(40.dp)
                        .testTag("speak_linking_word_${word.english}")
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Escuchar pronunciación",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Translation Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Significado: ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = word.spanish,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bilingual Example Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = word.exampleEnglish,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = word.exampleSpanish,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }

                    IconButton(
                        onClick = { onSpeak(word.exampleEnglish) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Escuchar ejemplo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun VerbCard(verb: Verb, onSpeak: (String) -> Unit) {
    val glassSurface = NeonSurface
    val glassBorder = NeonSurfaceLight

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("verb_card_${verb.present}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = glassSurface),
        border = BorderStroke(1.dp, glassBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Form list & TTS Speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    // Main present, past, participle display
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = verb.present,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = verb.past,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        /*Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = verb.participle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )*/
                    }
                    
                    Spacer(modifier = Modifier.height(2.dp))

                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = verb.pronunciation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            SuggestionChip(
                                onClick = {},
                                label = { Text(if (verb.isIrregular) "Irregular" else "Regular", fontSize = 10.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = if (verb.isIrregular) Color(0xFFFFECE0) else Color(0xFFE0F2F1),
                                    labelColor = if (verb.isIrregular) Color(0xFFE65100) else Color(0xFF00796B)
                                ),
                                border = null
                            )
                        }
                        IconButton(
                            onClick = { onSpeak(verb.present) },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                                .size(40.dp)
                                .testTag("speak_verb_${verb.present}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Escuchar pronunciación",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

            // Translation
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Significado: ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = verb.spanish,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Example sentence
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = verb.exampleEnglish,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = verb.exampleSpanish,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }

                    IconButton(
                        onClick = { onSpeak(verb.exampleEnglish) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Escuchar ejemplo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}




// --- TAB 2: Quiz Tab ---

@Composable
fun QuizTab(
    viewModel: EnglishViewModel,
    lastQuizDate: String,
    dailyPack: DailyPack?
) {
    val todayDateStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date()) }
    val isQuizAlreadyDone = lastQuizDate == todayDateStr

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✍️", fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Quiz Diario",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isQuizAlreadyDone) {
                    "¡Ya has completado el quiz de hoy! Regresa mañana para una nueva lección y un nuevo quiz."
                } else {
                    "Ponte a prueba con los 5 verbos que estás aprendiendo hoy."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isQuizAlreadyDone) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFE0F2F1),
                    border = BorderStroke(1.dp, Color(0xFF009688))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00796B))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "¡Racha de hoy asegurada! +10 puntos 🔥",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF004D40)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = { viewModel.startQuiz() },
                enabled = dailyPack != null && dailyPack.verbs.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_quiz_button"),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text(
                    text = if (isQuizAlreadyDone) "Volver a Repasar" else "Iniciar Quiz de Hoy",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// --- TAB 3: History & Badges Tab ---

@Composable
fun HistoryTab(viewModel: EnglishViewModel) {
    val progressList by viewModel.allProgress.collectAsState()
    val activeDays by viewModel.activeDaysCount.collectAsState()
    val correctItems by viewModel.totalCorrectItems.collectAsState()
    val earnedBadges = viewModel.getEarnedBadges()

    var historySubTab by remember { mutableStateOf(0) } // 0: Logros, 1: Historial

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mi Progreso",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Estadísticas, medallas y repasos",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Stats Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "📅 Días Activos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$activeDays", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "🎯 Aciertos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$correctItems", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subtabs for Badges vs History List
        TabRow(selectedTabIndex = historySubTab) {
            Tab(
                selected = historySubTab == 0,
                onClick = { historySubTab = 0 },
                text = { Text("Medallas (${earnedBadges.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("subtab_badges")
            )
            Tab(
                selected = historySubTab == 1,
                onClick = { historySubTab = 1 },
                text = { Text("Historial de Repasos", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("subtab_history_list")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (historySubTab == 0) {
            // Badges Grid
            if (earnedBadges.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(text = "Aún no tienes insignias. ¡Completa tu primer quiz!", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(earnedBadges) { badge ->
                        BadgeItemCard(badge = badge)
                    }
                }
            }
        } else {
            // History list
            if (progressList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(text = "No hay historial de repasos aún.", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(progressList) { progress ->
                        HistoryRowItem(progress = progress)
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeItemCard(badge: Badge) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (badge.tier) {
                "Gold" -> Color(0xFFFFFBEA)
                "Silver" -> Color(0xFFF1F3F4)
                else -> Color(0xFFFAF2EC)
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = when (badge.tier) {
                "Gold" -> Color(0xFFFFD54F)
                "Silver" -> Color(0xFFBCC1C4)
                else -> Color(0xFFE0A96D)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = badge.icon, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (badge.tier) {
                            "Gold" -> Color(0xFFFFD54F)
                            "Silver" -> Color(0xFFE8EAED)
                            else -> Color(0xFFD7CCC8)
                        }
                    ) {
                        Text(
                            text = badge.tier.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = Color.DarkGray
                        )
                    }
                }
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun HistoryRowItem(progress: Progress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (progress.isCorrect) Color(0xFFE0F2F1) else Color(0xFFFFEBEE),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (progress.isCorrect) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (progress.isCorrect) Color(0xFF00796B) else Color(0xFFC62828),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Elemento #${progress.itemId} (${if (progress.itemType == "verb") "Verbo" else "Vocabulario"})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Repasado el: ${progress.learnedDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Text(
                text = if (progress.isCorrect) "+10 ⭐" else "+0 ⭐",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = if (progress.isCorrect) Color(0xFF00796B) else MaterialTheme.colorScheme.outline
            )
        }
    }
}

// --- TAB 4: Profile & Settings Tab ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTab(
    viewModel: EnglishViewModel,
    selectedCategory: String
) {
    var expanded by remember { mutableStateOf(false) }
    val categories by viewModel.availableCategories.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Estudiante de Inglés",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground        )
        Text(
            text = "Configura tu cuenta y área de estudio",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Occupation selector card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Área de Ocupación",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Cambiar tu área actualizará el conjunto de vocabulario de 5 palabras para mañana.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        readOnly = true,
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Área de Ocupación") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("settings_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    viewModel.changeCategory(category)
                                    expanded = false
                                },
                                modifier = Modifier.testTag("dropdown_item_${category.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Info card about Gemini
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🤖", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Soporte de Inteligencia Artificial",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "Esta aplicación es compatible con Gemini 3.5 Flash para generar oraciones y traducciones contextuales avanzadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

// --- QUIZ OVERLAY SCREEN ---

@Composable
fun QuizScreen(viewModel: EnglishViewModel) {
    val questions by viewModel.quizQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val isSubmitted by viewModel.isAnswerSubmitted.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val isFinished by viewModel.isQuizFinished.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Close quiz header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.quitQuiz() }) {
                    Icon(Icons.Default.Close, contentDescription = "Salir del quiz")
                }

                Text(
                    text = "Quiz de Hoy",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // Placeholder to balance
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isFinished) {
                QuizResultCard(
                    score = score,
                    totalQuestions = questions.size,
                    onClose = { viewModel.quitQuiz() }
                )
            } else if (questions.isNotEmpty() && currentIndex < questions.size) {
                val question = questions[currentIndex]

                // Progress indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pregunta ${currentIndex + 1} de ${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aciertos: $score",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Question card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = question.questionText,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Options
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            question.options.forEach { option ->
                                val isSelected = option == selectedAnswer
                                val isCorrectOption = option == question.correctAnswer
                                
                                val cardColor = when {
                                    isSubmitted && isCorrectOption -> Color(0xFFE0F2F1) // Green for correct answer
                                    isSubmitted && isSelected && !isCorrectOption -> Color(0xFFFFEBEE) // Red for wrong selected
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer // Blue/Purple for selected
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                val borderStrokeColor = when {
                                    isSubmitted && isCorrectOption -> Color(0xFF009688)
                                    isSubmitted && isSelected && !isCorrectOption -> Color(0xFFE53935)
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isSubmitted) { viewModel.selectAnswer(option) }
                                        .testTag("quiz_option_${option.lowercase().replace(" ", "_")}"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardColor),
                                    border = BorderStroke(if (isSelected || isSubmitted) 2.dp else 1.dp, borderStrokeColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                            color = if (isSubmitted && isCorrectOption) Color(0xFF004D40)
                                                    else if (isSubmitted && isSelected && !isCorrectOption) Color(0xFF7F0000)
                                                    else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (isSubmitted && isCorrectOption) {
                                            Icon(Icons.Default.Check, contentDescription = "Correcto", tint = Color(0xFF00796B))
                                        } else if (isSubmitted && isSelected && !isCorrectOption) {
                                            Icon(Icons.Default.Close, contentDescription = "Incorrecto", tint = Color(0xFFC62828))
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Actions
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (!isSubmitted) {
                                Button(
                                    onClick = { viewModel.submitAnswer() },
                                    enabled = selectedAnswer != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("quiz_submit_button"),
                                    shape = RoundedCornerShape(32.dp)
                                ) {
                                    Text("Comprobar Respuesta", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.nextQuestion() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("quiz_next_button"),
                                    shape = RoundedCornerShape(32.dp)
                                ) {
                                    Text(
                                        text = if (currentIndex == questions.size - 1) "Finalizar Quiz" else "Siguiente Pregunta",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultCard(score: Int, totalQuestions: Int, onClose: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🎉 ¡Felicidades! 🎉",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Has finalizado el quiz del día de hoy.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Score Wheel simulation
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score / $totalQuestions",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Aciertos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Points Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6D0)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFFFD54F))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⭐", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "¡Has ganado +${score * 10} puntos!",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8D6E00),
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("quiz_finish_return_button"),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text(text = "Continuar al Panel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
