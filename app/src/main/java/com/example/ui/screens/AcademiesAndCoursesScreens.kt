package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.InstrumentSoundEngine
import com.example.data.AcademiesCatalog
import com.example.data.CourseItem
import com.example.data.InstrumentTimbre
import com.example.data.LessonProgress
import com.example.data.SkillLevel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun academyIconFor(key: String): ImageVector = when (key) {
    "calculate" -> Icons.Default.Calculate
    "translate" -> Icons.Default.Translate
    "computer" -> Icons.Default.Computer
    "code" -> Icons.Default.Code
    "psychology" -> Icons.Default.Psychology
    "palette" -> Icons.Default.Palette
    "movie" -> Icons.Default.Movie
    "camera" -> Icons.Default.CameraAlt
    "memory" -> Icons.Default.Memory
    "science" -> Icons.Default.Science
    "history" -> Icons.Default.HistoryEdu
    "rocket" -> Icons.Default.RocketLaunch
    "savings" -> Icons.Default.Savings
    else -> Icons.Default.Edit
}

@Composable
fun AcademiesScreen(
    isPremiumUser: Boolean,
    onOpenCourse: (String) -> Unit,
    onOpenMusicSchool: () -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) AcademiesCatalog.allAcademies
        else AcademiesCatalog.allAcademies.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Explorar Academias",
                subtitle = "14 disciplinas + Escuela de Música con clases y exámenes"
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar matemáticas, inglés, IA, programación...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("academies_search_input")
            )
        }

        item {
            GlassCard(
                onClick = onOpenMusicSchool,
                accentBrush = Brush.linearGradient(listOf(RoyalViolet, ElectricBlue)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalViolet.copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MusicNote, null, tint = NeonCyan)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Escuela de Música & Solfeo", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Lectura de pentagrama, entrenamiento auditivo e intervalos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { academy ->
            val accent = Color(academy.accentHex)
            val mainCourse = academy.courses.firstOrNull()
            GlassCard(
                onClick = { mainCourse?.let { onOpenCourse(it.id) } },
                accentBrush = Brush.linearGradient(listOf(accent.copy(alpha = 0.6f), Color.Transparent)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accent.copy(alpha = 0.16f),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(academyIconFor(academy.iconKey), null, tint = accent, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(academy.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                academy.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TierBadge(isPremium = mainCourse?.premiumOnly == true && !isPremiumUser)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onAskAiTutor("Crea un plan de estudio práctico para ${academy.name}") },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tutor IA")
                            }
                            Button(
                                onClick = { mainCourse?.let { onOpenCourse(it.id) } },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text("Abrir curso")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MusicSchoolScreen(
    onOpenCourse: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val earIntervals = listOf(
        Triple("3ra Mayor (Do - Mi)", listOf(60, 64), "Sonido alegre y luminoso"),
        Triple("5ta Justa (Do - Sol)", listOf(60, 67), "Base firme de poder y armonía"),
        Triple("Octava (Do4 - Do5)", listOf(60, 72), "Misma nota en registro agudo"),
        Triple("Acorde Menor (Lam)", listOf(57, 60, 64), "Matiz profundo y emotivo")
    )
    var quizTargetIndex by remember { mutableIntStateOf(0) }
    var earFeedback by remember { mutableStateOf("Escucha el intervalo y selecciona cuál es") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Escuela de Música",
                subtitle = "Solfeo, pentagrama, armonía moderna y oído musical"
            )
        }

        // Interactive Ear Training Trainer
        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(ElectricBlue, RoyalViolet)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Entrenamiento Auditivo en Vivo", style = MaterialTheme.typography.titleLarge)
                    Text(
                        earFeedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val notes = earIntervals[quizTargetIndex].second
                                scope.launch {
                                    notes.forEach { n ->
                                        InstrumentSoundEngine.playNote(n, InstrumentTimbre.PIANO, 450)
                                        delay(380)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Icon(Icons.Default.VolumeUp, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Escuchar Reto")
                        }
                        OutlinedButton(
                            onClick = {
                                quizTargetIndex = (0 until earIntervals.size).random()
                                earFeedback = "Nuevo reto listo. Pulsa 'Escuchar Reto' e identifícalo."
                            }
                        ) {
                            Text("Nuevo Intervalo")
                        }
                    }
                    earIntervals.forEachIndexed { idx, (label, notes, hint) ->
                        Surface(
                            onClick = {
                                InstrumentSoundEngine.playChord(notes, InstrumentTimbre.PIANO, 600)
                                earFeedback = if (idx == quizTargetIndex) {
                                    "¡Correcto! Era $label ($hint)"
                                } else {
                                    "Ese es $label. Intenta escuchar el reto de nuevo."
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(label, style = MaterialTheme.typography.titleMedium)
                                    Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.PlayArrow, null, tint = NeonCyan)
                            }
                        }
                    }
                }
            }
        }

        items(AcademiesCatalog.musicSchoolCourses, key = { it.id }) { course ->
            CourseSummaryCard(
                course = course,
                isFavorite = false,
                isCompleted = false,
                onClick = { onOpenCourse(course.id) },
                onToggleFavorite = null
            )
        }
    }
}

@Composable
fun CoursesScreen(
    progressList: List<LessonProgress>,
    isPremiumUser: Boolean,
    onOpenCourse: (String) -> Unit,
    onToggleFavorite: (CourseItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("Todos") }
    val filters = listOf("Todos", "Gratis", "Pro+", "Favoritos", "Principiante")

    val favCourseIds = remember(progressList) {
        progressList.filter { it.favorite }.map { it.courseId }.toSet()
    }
    val completedCourseIds = remember(progressList) {
        progressList.filter { it.completed }.map { it.courseId }.toSet()
    }

    val filtered = remember(searchQuery, filterMode, favCourseIds) {
        AcademiesCatalog.allCourses.filter { c ->
            val matchesQuery = searchQuery.isBlank() ||
                c.title.contains(searchQuery, ignoreCase = true) ||
                c.academyName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (filterMode) {
                "Gratis" -> !c.premiumOnly
                "Pro+" -> c.premiumOnly
                "Favoritos" -> c.id in favCourseIds
                "Principiante" -> c.level == SkillLevel.PRINCIPIANTE
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Catálogo de Cursos",
                subtitle = "${AcademiesCatalog.allCourses.size} programas desde cero hasta avanzado"
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar curso o instrumento...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = filterMode == f,
                        onClick = { filterMode = f },
                        label = { Text(f) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No encontramos cursos con ese filtro. Prueba cambiar la búsqueda o explorar las 14 academias.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                CourseSummaryCard(
                    course = course,
                    isFavorite = course.id in favCourseIds,
                    isCompleted = course.id in completedCourseIds,
                    onClick = { onOpenCourse(course.id) },
                    onToggleFavorite = { onToggleFavorite(course) }
                )
            }
        }
    }
}

@Composable
fun CourseSummaryCard(
    course: CourseItem,
    isFavorite: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)?
) {
    GlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${course.academyName} • ${course.level.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCompleted) {
                        Icon(Icons.Default.CheckCircle, "Completado", tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    TierBadge(isPremium = course.premiumOnly)
                    if (onToggleFavorite != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (isFavorite) RoyalViolet else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(course.title, style = MaterialTheme.typography.titleLarge)
            Text(
                course.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${course.lessons.size} lecciones • Evaluación incluida • +${course.xpReward} XP",
                style = MaterialTheme.typography.labelMedium,
                color = WorshipGold
            )
        }
    }
}

@Composable
fun CourseDetailScreen(
    courseId: String,
    isPremiumUser: Boolean,
    recipientName: String,
    onBack: () -> Unit,
    onUpgradeToPremium: () -> Unit,
    onCompleteLesson: (CourseItem, String, String) -> Unit,
    onSubmitQuiz: (CourseItem, Long, String) -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    val course = remember(courseId) {
        AcademiesCatalog.allCourses.firstOrNull { it.id == courseId }
    } ?: AcademiesCatalog.allCourses.first()

    val scope = rememberCoroutineScope()
    val lockedByTier = course.premiumOnly && !isPremiumUser
    var selectedAnswers by remember(courseId) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var quizResultText by remember(courseId) { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("course_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Column(Modifier.weight(1f)) {
                    Text(course.academyName, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    Text(course.title, style = MaterialTheme.typography.headlineMedium)
                }
                TierBadge(isPremium = course.premiumOnly)
            }
        }

        item {
            Text(course.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (lockedByTier) {
            item {
                GlassCard(
                    accentBrush = Brush.linearGradient(listOf(RoyalViolet, WorshipGold)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, null, tint = WorshipGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Contenido Exclusivo Pro+", style = MaterialTheme.typography.titleMedium, color = WorshipGold)
                        }
                        Text(
                            "Este curso avanzado forma parte de la modalidad Aprende Pro+ Premium. Activa tu acceso Premium en tu perfil para desbloquear todas las lecciones y certificados.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onUpgradeToPremium,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet)
                        ) {
                            Text("Ir a Planes Premium")
                        }
                    }
                }
            }
        }

        items(course.lessons, key = { it.id }) { lesson ->
            val lessonLocked = lesson.premiumOnly && !isPremiumUser
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(lesson.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Text("${lesson.durationMinutes} min", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    }
                    Text(lesson.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (!lessonLocked) {
                        lesson.theorySteps.forEach { step ->
                            Text(step, style = MaterialTheme.typography.bodyMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardSurfaceHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Práctica: ${lesson.practiceExercise}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (course.academyId == "musica" || course.academyId == "canto" || course.academyId == "escuela_musica") {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            lesson.sampleNotes.forEach { note ->
                                                InstrumentSoundEngine.playNote(note, InstrumentTimbre.PIANO, 420)
                                                delay(320)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.VolumeUp, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Escuchar")
                                }
                            }
                            OutlinedButton(
                                onClick = { onAskAiTutor("Explícame paso a paso la lección: ${lesson.title} (${course.title})") }
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Explicar IA")
                            }
                            Button(
                                onClick = { onCompleteLesson(course, lesson.id, lesson.title) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Completar", maxLines = 1)
                            }
                        }
                    } else {
                        Text(
                            "Lección avanzada bloqueada en plan Gratis.",
                            style = MaterialTheme.typography.labelMedium,
                            color = WorshipGold
                        )
                    }
                }
            }
        }

        // Graded Evaluation Quiz
        if (!lockedByTier && course.quiz.isNotEmpty()) {
            item {
                GlassCard(
                    accentBrush = Brush.linearGradient(listOf(ElectricBlue, NeonCyan)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Evaluación del Curso", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Obtén 70% o más para aprobar y recibir tu certificado oficial en la nube.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        course.quiz.forEach { q ->
                            Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                            q.options.forEachIndexed { idx, opt ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedAnswers[q.id] == idx,
                                        onClick = { selectedAnswers = selectedAnswers + (q.id to idx) }
                                    )
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        if (quizResultText != null) {
                            Text(
                                text = quizResultText!!,
                                style = MaterialTheme.typography.titleMedium,
                                color = WorshipGold
                            )
                        }
                        Button(
                            onClick = {
                                val correct = course.quiz.count { selectedAnswers[it.id] == it.correctIndex }
                                val pct = ((correct * 100.0) / course.quiz.size).toLong()
                                val explanations = course.quiz.joinToString("\n") { "• ${it.explanation}" }
                                quizResultText = "Resultado: $pct% ($correct/${course.quiz.size})\n$explanations"
                                onSubmitQuiz(course, pct, recipientName)
                            },
                            enabled = selectedAnswers.size == course.quiz.size,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_quiz_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("Evaluar y Emitir Certificado", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
