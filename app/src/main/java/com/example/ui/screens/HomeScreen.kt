package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AcademiesCatalog
import com.example.data.DailyChallengeRecord
import com.example.data.UserProfile
import com.example.ui.components.AprendeProBrandHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold

private data class QuickModuleItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val accent: Color
)

@Composable
fun HomeScreen(
    profile: UserProfile?,
    challenges: List<DailyChallengeRecord>,
    certificatesCount: Int,
    onNavigate: (String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onCompleteChallenge: (String, String, Long) -> Unit
) {
    val modules = listOf(
        QuickModuleItem("15 Instrumentos", "Piano, Guitarra, Batería...", Icons.Default.Piano, "instruments", ElectricBlue),
        QuickModuleItem("Para Dios", "Coros, Alabanzas e Himnos", Icons.Default.Favorite, "christian_music", WorshipGold),
        QuickModuleItem("Aprender a Cantar", "Afinador y Técnica Vocal", Icons.Default.Mic, "singing", RoyalViolet),
        QuickModuleItem("Estudio Musical", "DAW, Grabadora y MIDI", Icons.Default.GraphicEq, "music_studio", NeonCyan),
        QuickModuleItem("Profesor IA", "Tutor con Texto y Voz", Icons.Default.AutoAwesome, "ai_tutor", RoyalViolet),
        QuickModuleItem("Escuela de Música", "Solfeo y Armonía", Icons.Default.MusicNote, "music_school", ElectricBlue),
        QuickModuleItem("14 Academias", "Mate, Inglés, Código, IA", Icons.Default.School, "academies", EmeraldSuccess),
        QuickModuleItem("Cursos", "Catálogo Completo", Icons.AutoMirrored.Filled.LibraryBooks, "courses", NeonCyan),
        QuickModuleItem("Mi Progreso", "XP, Historial y Favoritos", Icons.Default.TrendingUp, "progress", ElectricBlue),
        QuickModuleItem("Certificados", "$certificatesCount obtenidos", Icons.Default.WorkspacePremium, "certificates", WorshipGold)
    )

    val completedChallengeIds = challenges.filter { it.completed }.map { it.challengeId }.toSet()
    val isPremium = profile?.planTier == "Premium"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AprendeProBrandHeader()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TierBadge(isPremium = isPremium)
                    IconButton(
                        onClick = { onNavigate("settings") },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onNavigate("instruments") }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_academy),
                    contentDescription = "Academia Aprende Pro+",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.92f),
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Hola, ${profile?.displayName ?: "Estudiante"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Nivel ${profile?.skillLevel ?: "Principiante"} • Sigue elevando tu talento",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onNavigate("ai_tutor") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
                            modifier = Modifier.testTag("hero_ai_tutor_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Profesor IA")
                        }
                        Button(
                            onClick = { onNavigate("music_studio") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.testTag("hero_studio_button")
                        ) {
                            Icon(Icons.Default.GraphicEq, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Estudio")
                        }
                    }
                }
            }
        }

        // Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard(
                    label = "Experiencia",
                    value = "${profile?.xp ?: 120} XP",
                    icon = Icons.Default.EmojiEvents,
                    tint = WorshipGold,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("progress") }
                )
                StatMiniCard(
                    label = "Racha",
                    value = "${profile?.streakDays ?: 1} día(s)",
                    icon = Icons.Default.LocalFireDepartment,
                    tint = ElectricBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("progress") }
                )
                StatMiniCard(
                    label = "Lecciones",
                    value = "${profile?.completedLessonsCount ?: 0}",
                    icon = Icons.Default.CheckCircle,
                    tint = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("progress") }
                )
            }
        }

        // All Modules Grid (2 columns)
        item {
            SectionHeader(
                title = "Ecosistema Aprende Pro+",
                subtitle = "Accede a todas las áreas de la academia"
            )
        }

        items(modules.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { mod ->
                    GlassCard(
                        onClick = { onNavigate(mod.route) },
                        accentBrush = Brush.linearGradient(
                            listOf(mod.accent.copy(alpha = 0.55f), Color.Transparent)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("module_card_${mod.route}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = mod.accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(mod.icon, contentDescription = mod.title, tint = mod.accent, modifier = Modifier.size(22.dp))
                                }
                            }
                            Text(
                                text = mod.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = mod.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Featured Courses Horizontal Carousel
        item {
            SectionHeader(
                title = "Cursos Recomendados",
                subtitle = "Comienza desde cero o avanza al nivel Pro+",
                actionLabel = "Ver todos",
                onActionClick = { onNavigate("courses") }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(AcademiesCatalog.allCourses.take(8), key = { it.id }) { course ->
                    GlassCard(
                        onClick = { onOpenCourse(course.id) },
                        modifier = Modifier.width(240.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = course.level.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                                TierBadge(isPremium = course.premiumOnly)
                            }
                            Text(
                                text = course.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = course.academyName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Daily Challenges
        item {
            SectionHeader(
                title = "Retos Diarios",
                subtitle = "Completa metas hoy y suma puntos XP"
            )
        }

        items(AcademiesCatalog.dailyChallenges, key = { it.id }) { challenge ->
            val done = challenge.id in completedChallengeIds
            GlassCard(
                onClick = {
                    if (!done) {
                        onCompleteChallenge(challenge.id, challenge.title, challenge.xpReward.toLong())
                    } else {
                        onNavigate(challenge.targetRoute)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (done) EmeraldSuccess else NeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = challenge.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = CardSurfaceHigh
                    ) {
                        Text(
                            text = if (done) "Listo" else "+${challenge.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (done) EmeraldSuccess else WorshipGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Business Model Card (Gratis vs Premium)
        if (!isPremium) {
            item {
                GlassCard(
                    onClick = { onNavigate("profile") },
                    accentBrush = Brush.linearGradient(listOf(RoyalViolet, WorshipGold)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, null, tint = WorshipGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Activa Aprende Pro+ Premium", style = MaterialTheme.typography.titleMedium, color = WorshipGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Desbloquea los cursos avanzados, las 14 academias completas, certificados y Profesor IA ampliado sin publicidad.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(onClick = onClick, modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
