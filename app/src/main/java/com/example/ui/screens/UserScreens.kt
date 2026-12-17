package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CertificateRecord
import com.example.data.LessonProgress
import com.example.data.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WorshipGold
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    profile: UserProfile?,
    progressList: List<LessonProgress>,
    certificatesCount: Int,
    onOpenCourse: (String) -> Unit
) {
    val xp = profile?.xp ?: 120L
    val levelNum = (xp / 500L) + 1L
    val xpInLevel = (xp % 500L).toFloat() / 500f
    val completed = progressList.filter { it.completed }
    val favorites = progressList.filter { it.favorite }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Mi Progreso",
                subtitle = "Estadísticas reales, historial de lecciones y favoritos"
            )
        }

        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(RoyalViolet, ElectricBlue)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rango Académico #$levelNum", style = MaterialTheme.typography.titleLarge)
                        Text("$xp XP", style = MaterialTheme.typography.titleLarge, color = WorshipGold, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { xpInLevel },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = NeonCyan
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Meta diaria: ${profile?.dailyGoalMinutes ?: 20} min", style = MaterialTheme.typography.bodyMedium)
                        Text("Práctica acumulada: ${profile?.practiceMinutes ?: 0} min", style = MaterialTheme.typography.bodyMedium, color = NeonCyan)
                    }
                    Text(
                        "Certificados: $certificatesCount • Lecciones completadas: ${profile?.completedLessonsCount ?: completed.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Favoritos (${favorites.size})")
        }
        if (favorites.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Marca cursos o alabanzas con el ícono de corazón para acceder rápido aquí.")
                }
            }
        } else {
            items(favorites, key = { "fav_${it.id}" }) { fav ->
                GlassCard(
                    onClick = { if (fav.courseId != "musica_cristiana") onOpenCourse(fav.courseId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, null, tint = RoyalViolet)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(fav.title, style = MaterialTheme.typography.titleMedium)
                            Text(fav.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Historial Completado (${completed.size})")
        }
        if (completed.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Completa tu primera lección o canción cristiana para ver tu historial.")
                }
            }
        } else {
            items(completed, key = { "done_${it.id}" }) { item ->
                GlassCard(
                    onClick = { if (item.courseId != "musica_cristiana") onOpenCourse(item.courseId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.CheckCircle, null, tint = EmeraldSuccess)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(item.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("${item.score}% • +${item.xpEarned} XP", style = MaterialTheme.typography.labelMedium, color = WorshipGold)
                    }
                }
            }
        }
    }
}

@Composable
fun CertificatesScreen(
    certificates: List<CertificateRecord>,
    onExploreCourses: () -> Unit
) {
    val context = LocalContext.current
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale("es", "ES"))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Mis Certificados",
                subtitle = "Acredita tus habilidades al aprobar evaluaciones (≥ 70%)"
            )
        }

        if (certificates.isEmpty()) {
            item {
                GlassCard(
                    accentBrush = Brush.linearGradient(listOf(WorshipGold, RoyalViolet)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = WorshipGold, modifier = Modifier.size(48.dp))
                        Text("Aún no tienes certificados emitidos", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Abre cualquier curso, completa sus lecciones y aprueba la evaluación final para generar tu diploma oficial.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onExploreCourses,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("Ir a Cursos")
                        }
                    }
                }
            }
        } else {
            items(certificates, key = { it.id }) { cert ->
                val dateText = cert.createdAt?.toDate()?.let { fmt.format(it) } ?: "Reciente"
                GlassCard(
                    accentBrush = Brush.linearGradient(listOf(WorshipGold, RoyalViolet, ElectricBlue)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, null, tint = WorshipGold)
                                Spacer(Modifier.width(8.dp))
                                Text("APRENDE PRO+ CERTIFICADO", style = MaterialTheme.typography.labelMedium, color = WorshipGold)
                            }
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Certificado oficial de Aprende Pro+ otorgado a ${cert.recipientName} por aprobar '${cert.courseTitle}' con ${cert.score}% (Código: ${cert.verificationCode})."
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Compartir certificado"))
                                }
                            ) {
                                Icon(Icons.Default.Share, "Compartir certificado", tint = NeonCyan)
                            }
                        }
                        Text(cert.courseTitle, style = MaterialTheme.typography.headlineMedium)
                        Text("Otorgado a: ${cert.recipientName}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                        Text(
                            "Academia: ${cert.academyName} • Nivel: ${cert.level} • Calificación: ${cert.score}%",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fecha: $dateText", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("ID: ${cert.verificationCode}", style = MaterialTheme.typography.labelMedium, color = WorshipGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    onSelectLevel: (String) -> Unit,
    onSelectPlan: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val isPremium = profile?.planTier == "Premium"
    val levels = listOf("Principiante", "Intermedio", "Avanzado")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(title = "Mi Perfil", subtitle = "Cuenta segura sincronizada con Google y Firebase")
        }

        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(ElectricBlue, RoyalViolet)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalViolet.copy(alpha = 0.25f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(Icons.Default.Person, null, tint = NeonCyan, modifier = Modifier.padding(14.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(profile?.displayName ?: "Estudiante Pro", style = MaterialTheme.typography.titleLarge)
                            Text(
                                profile?.email ?: "Cuenta Google activa",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    TierBadge(isPremium = isPremium)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Nivel Actual de Aprendizaje", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        levels.forEach { lvl ->
                            FilterChip(
                                selected = (profile?.skillLevel ?: "Principiante") == lvl,
                                onClick = { onSelectLevel(lvl) },
                                label = { Text(lvl) }
                            )
                        }
                    }
                }
            }
        }

        // Gratis vs Premium Business Model
        item {
            GlassCard(
                accentBrush = Brush.linearGradient(listOf(RoyalViolet, WorshipGold)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = WorshipGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Modalidad de Membresía", style = MaterialTheme.typography.titleLarge)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { onSelectPlan("Gratis") },
                            shape = RoundedCornerShape(14.dp),
                            color = if (!isPremium) ElectricBlue.copy(alpha = 0.2f) else CardSurfaceHigh,
                            border = BorderStroke(1.dp, if (!isPremium) NeonCyan else Color.Transparent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Gratis", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                Text("• Cursos gratuitos\n• Lecciones base\n• Ejercicios y afinador", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Surface(
                            onClick = { onSelectPlan("Premium") },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPremium) RoyalViolet.copy(alpha = 0.28f) else CardSurfaceHigh,
                            border = BorderStroke(1.dp, if (isPremium) WorshipGold else Color.Transparent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Pro+ Premium", style = MaterialTheme.typography.titleMedium, color = WorshipGold)
                                Text("• Todas las academias\n• Clases avanzadas\n• Certificados y IA+", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Button(
                        onClick = { onSelectPlan(if (isPremium) "Gratis" else "Premium") },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isPremium) CardSurfaceHigh else RoyalViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("toggle_plan_button")
                    ) {
                        Text(if (isPremium) "Cambiar a Modalidad Gratis" else "Activar Acceso Pro+ Premium")
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onNavigate("progress") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.EmojiEvents, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mi Progreso")
                }
                OutlinedButton(onClick = { onNavigate("certificates") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.WorkspacePremium, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Certificados")
                }
            }
        }

        item {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    onUpdateTheme: (Boolean) -> Unit,
    onUpdateSoundEffects: (Boolean) -> Unit,
    onUpdateVoiceTutor: (Boolean) -> Unit,
    onUpdateDailyGoal: (Long) -> Unit,
    onSignOut: () -> Unit
) {
    val darkTheme = profile?.darkTheme ?: true
    val soundOn = profile?.soundEffectsEnabled ?: true
    val voiceOn = profile?.voiceTutorEnabled ?: false
    val goal = (profile?.dailyGoalMinutes ?: 20L).toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Configuración", subtitle = "Personaliza audio, tema, metas y tutor de voz")
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingSwitchRow(
                        title = "Modo Oscuro Obsidian",
                        subtitle = "Estética premium negro, violeta y azul eléctrico",
                        checked = darkTheme,
                        onCheckedChange = onUpdateTheme
                    )
                    SettingSwitchRow(
                        title = "Sonidos Reales de Instrumentos",
                        subtitle = "Habilita el sintetizador de audio y metrónomo",
                        checked = soundOn,
                        onCheckedChange = onUpdateSoundEffects
                    )
                    SettingSwitchRow(
                        title = "Voz Automática del Profesor IA",
                        subtitle = "Lee en voz alta cada respuesta nueva del tutor",
                        checked = voiceOn,
                        onCheckedChange = onUpdateVoiceTutor
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Meta diaria de práctica: ${goal.roundToInt()} minutos", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = goal,
                        onValueChange = { onUpdateDailyGoal(it.roundToInt().toLong()) },
                        valueRange = 5f..120f
                    )
                }
            }
        }

        item {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar Sesión de Google")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
