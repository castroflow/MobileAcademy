package com.mobileacademy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobileacademy.app.data.AcademyDatabase
import com.mobileacademy.app.data.Attempt
import com.mobileacademy.app.data.AttemptDao
import com.mobileacademy.app.data.MissedQuestion
import com.mobileacademy.app.data.QuestionBank
import com.mobileacademy.app.data.QuizQuestion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151E32)
private val Panel2 = Color(0xFF1D2942)
private val Accent = Color(0xFF8B7CFF)
private val Mint = Color(0xFF52D6A5)
private val Muted = Color(0xFF9AA8C2)
private val Danger = Color(0xFFFF719A)

// --- Modo contrarreloj ---
private const val TIME_PER_QUESTION = 20   // segundos por pregunta
private const val FAST_THRESHOLD = 10      // si responde bien con 10 s o más restantes, gana bonus
private const val FAST_BONUS = 2           // puntos extra por respuesta rápida
private const val TIME_UP = 99             // valor de "selected" cuando se acaba el tiempo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AcademyDatabase.get(this).attemptDao()
        setContent { MobileAcademyApp(dao) }
    }
}

@Composable
fun MobileAcademyApp(dao: AttemptDao) {
    var screen by remember { mutableStateOf("home") }
    var activeLevel by remember { mutableStateOf("Entrada") }

    // Repaso de errores: lista fija de preguntas tomada al iniciar el repaso
    var reviewMode by remember { mutableStateOf(false) }
    var reviewIds by remember { mutableStateOf(emptyList<Int>()) }

    // Contrarreloj
    var timedMode by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(TIME_PER_QUESTION) }
    var answeredFast by remember { mutableStateOf(false) }
    var bonusPoints by remember { mutableIntStateOf(0) }

    var runId by remember { mutableIntStateOf(0) }  // cambia en cada intento para reiniciar el temporizador
    var questionIndex by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var correctCount by remember { mutableIntStateOf(0) }

    var finishedScore by remember { mutableIntStateOf(0) }
    var finishedCorrect by remember { mutableIntStateOf(0) }
    var finishedTotal by remember { mutableIntStateOf(0) }
    var finishedBonus by remember { mutableIntStateOf(0) }
    var finishedTimed by remember { mutableStateOf(false) }

    val attempts by dao.observeAll().collectAsState(initial = emptyList())
    val missed by dao.observeMissed().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    val questions = remember(activeLevel, reviewMode, reviewIds) {
        if (reviewMode) QuestionBank.questions.filter { it.id in reviewIds }
        else QuestionBank.questions.filter { it.level == activeLevel }
    }
    val current = questions.getOrNull(questionIndex)
    val timerOn = timedMode && !reviewMode

    fun beginRun() {
        questionIndex = 0; selected = -1; correctCount = 0
        bonusPoints = 0; answeredFast = false
        runId++
        screen = "quiz"
    }

    fun startLevel(level: String) {
        reviewMode = false
        activeLevel = level
        beginRun()
    }

    fun startReview() {
        val ids = missed.map { it.questionId }
        if (ids.isEmpty()) { screen = "home"; return }
        reviewMode = true
        reviewIds = ids
        beginRun()
    }

    // Temporizador: cuenta hacia atrás mientras la pregunta no se haya respondido
    LaunchedEffect(runId, questionIndex, screen, timerOn) {
        if (screen == "quiz" && timerOn) {
            timeLeft = TIME_PER_QUESTION
            while (timeLeft > 0 && selected == -1) {
                delay(1000)
                if (selected == -1) timeLeft--
            }
            if (selected == -1) selected = TIME_UP
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent, secondary = Mint,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            when (screen) {
                "home" -> HomeScreen(
                    attempts = attempts,
                    missedCount = missed.size,
                    onStart = { screen = "levels" },
                    onLevel = { startLevel(it) },
                    onReview = { startReview() },
                    onProgress = { screen = "progress" }
                )
                "levels" -> LevelsScreen(
                    timedMode = timedMode,
                    onTimedChange = { timedMode = it },
                    onBack = { screen = "home" },
                    onSelect = { startLevel(it) }
                )
                "quiz" -> if (current != null) QuizScreen(
                    question = current,
                    index = questionIndex,
                    total = questions.size,
                    selected = selected,
                    isReview = reviewMode,
                    timeLeft = if (timerOn) timeLeft else null,
                    fastBonus = answeredFast,
                    onSelect = {
                        if (selected == -1) {
                            selected = it
                            answeredFast = timerOn && it == current.answer && timeLeft >= FAST_THRESHOLD
                        }
                    },
                    onNext = {
                        val q = current
                        val wasCorrect = selected == q.answer
                        val newCorrect = correctCount + if (wasCorrect) 1 else 0
                        val newBonus = bonusPoints + if (answeredFast) FAST_BONUS else 0
                        correctCount = newCorrect
                        bonusPoints = newBonus

                        // Guardar o quitar la pregunta de la lista de errores
                        scope.launch {
                            if (wasCorrect) dao.removeMissed(q.id)
                            else dao.addMissed(MissedQuestion(questionId = q.id, level = q.level))
                        }

                        if (questionIndex == questions.lastIndex) {
                            finishedCorrect = newCorrect
                            finishedTotal = questions.size
                            finishedScore = newCorrect * 100 / questions.size
                            finishedBonus = newBonus
                            finishedTimed = timerOn
                            // Los repasos no cuentan como intentos de nivel
                            if (!reviewMode) scope.launch {
                                dao.insert(Attempt(
                                    level = activeLevel, correct = newCorrect, total = questions.size,
                                    score = finishedScore, timed = timerOn, bonus = newBonus
                                ))
                            }
                            screen = "result"
                        } else {
                            questionIndex++; selected = -1; answeredFast = false
                        }
                    },
                    onExit = { screen = if (reviewMode) "home" else "levels" }
                ) else LaunchedEffect(Unit) { screen = "home" }
                "result" -> ResultScreen(
                    title = if (reviewMode) "Repaso completado" else "Nivel $activeLevel completado",
                    correct = finishedCorrect,
                    total = finishedTotal,
                    score = finishedScore,
                    bonus = finishedBonus,
                    timed = finishedTimed,
                    isReview = reviewMode,
                    pendingMissed = missed.size,
                    onRetry = { if (reviewMode) startReview() else startLevel(activeLevel) },
                    onHome = { screen = "home" },
                    onProgress = { screen = "progress" }
                )
                "progress" -> ProgressScreen(attempts, missed.size, onBack = { screen = "home" })
            }
        }
    }
}

@Composable
private fun HomeScreen(
    attempts: List<Attempt>,
    missedCount: Int,
    onStart: () -> Unit,
    onLevel: (String) -> Unit,
    onReview: () -> Unit,
    onProgress: () -> Unit
) {
    val avg = if (attempts.isEmpty()) 0 else attempts.map { it.score }.average().toInt()
    val correct = attempts.sumOf { it.correct }
    val total = attempts.sumOf { it.total }
    val accuracy = if (total == 0) 0 else correct * 100 / total
    // Se agrega scroll para que el contenido no se corte en pantallas pequeñas
    Column(
        Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MOBILE ACADEMY", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("¡Hola, developer!", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Tu siguiente nivel comienza aquí.", color = Muted, fontSize = 14.sp)
            }
            Box(Modifier.size(48.dp).background(Panel2, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Code, contentDescription = null, tint = Mint, modifier = Modifier.size(27.dp))
            }
        }
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF39316D), Color(0xFF182B45))), RoundedCornerShape(24.dp)).padding(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("TU CAMINO DE APRENDIZAJE", color = Color(0xFFC7C1FF), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Aprende. Practica.\nSube de nivel.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp)
                Text("40 desafíos para poner a prueba tus habilidades en Android.", color = Color(0xFFD6D9E8), fontSize = 13.sp)
                Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Bg), shape = RoundedCornerShape(14.dp)) {
                    Text("Comenzar evaluación", fontWeight = FontWeight.Bold); Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ArrowForward, null)
                }
            }
        }

        // Nuevo: acceso al repaso de errores
        ReviewCard(missedCount, onReview)

        Text("TU RESUMEN", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Calificación", "$avg/100", Icons.Default.EmojiEvents, Modifier.weight(1f))
            StatCard("Aciertos", "$accuracy%", Icons.Default.TrackChanges, Modifier.weight(1f))
            StatCard("Intentos", "${attempts.size}", Icons.Default.Replay, Modifier.weight(1f))
        }
        Text("NIVELES DISPONIBLES", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf("Entrada" to "Primeros pasos", "Básico" to "Conceptos esenciales", "Medio" to "Construye soluciones", "Alto" to "Domina la arquitectura").forEachIndexed { i, item ->
                // Corrección: ahora las tarjetas de nivel abren la evaluación
                Row(
                    Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).clickable { onLevel(item.first) }.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(listOf("01", "02", "03", "04")[i], color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(item.first, color = Color.White, fontWeight = FontWeight.SemiBold); Text(item.second, color = Muted, fontSize = 12.sp) }
                    Icon(Icons.Default.ChevronRight, null, tint = Muted)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        OutlinedButton(onClick = onProgress, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
            Icon(Icons.Default.BarChart, null); Spacer(Modifier.width(8.dp)); Text("Ver mi progreso")
        }
    }
}

@Composable
private fun ReviewCard(missedCount: Int, onReview: () -> Unit) {
    val hasPending = missedCount > 0
    Row(
        Modifier.fillMaxWidth()
            .background(if (hasPending) Color(0xFF402638) else Panel, RoundedCornerShape(18.dp))
            .clickable(enabled = hasPending) { onReview() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).background(if (hasPending) Danger.copy(alpha = .2f) else Panel2, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.School, null, tint = if (hasPending) Danger else Mint)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(if (hasPending) "Repasar mis errores" else "Sin errores pendientes", color = Color.White, fontWeight = FontWeight.Bold)
            Text(
                if (hasPending) "$missedCount pregunta(s) por volver a intentar" else "Las preguntas que falles aparecerán aquí.",
                color = Muted, fontSize = 12.sp
            )
        }
        if (hasPending) Icon(Icons.Default.ChevronRight, null, tint = Danger)
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = Mint, modifier = Modifier.size(19.dp)); Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(title, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun LevelsScreen(timedMode: Boolean, onTimedChange: (Boolean) -> Unit, onBack: () -> Unit, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Header("Elige tu nivel", "Selecciona el desafío que quieres resolver.", onBack)

        // Nuevo: interruptor del modo contrarreloj
        Row(
            Modifier.fillMaxWidth().background(if (timedMode) Color(0xFF34305D) else Panel, RoundedCornerShape(18.dp)).padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Timer, null, tint = if (timedMode) Accent else Muted)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Modo contrarreloj", color = Color.White, fontWeight = FontWeight.Bold)
                Text("$TIME_PER_QUESTION s por pregunta · +$FAST_BONUS puntos si respondes bien en menos de ${TIME_PER_QUESTION - FAST_THRESHOLD} s", color = Muted, fontSize = 12.sp)
            }
            Switch(
                checked = timedMode,
                onCheckedChange = onTimedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Bg, checkedTrackColor = Mint)
            )
        }

        listOf(
            Triple("Entrada", "Conceptos y fundamentos", "🌱"),
            Triple("Básico", "Kotlin y componentes Android", "🧩"),
            Triple("Medio", "Persistencia, API y arquitectura", "⚡"),
            Triple("Alto", "Buenas prácticas y diseño avanzado", "🚀")
        ).forEachIndexed { i, item ->
            val color = listOf(Color(0xFF245B54), Color(0xFF344B79), Color(0xFF59437D), Color(0xFF75456C))[i]
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).clickable { onSelect(item.first) }.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).background(color, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { Text(item.third, fontSize = 27.sp) }
                Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text(item.first, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text(item.second, color = Muted, fontSize = 12.sp); Text("10 preguntas · 100 puntos", color = Mint, fontSize = 11.sp) }
                Icon(Icons.Default.ArrowForward, null, tint = Accent)
            }
        }
        Text("Puedes realizar los niveles en cualquier orden.", color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun QuizScreen(
    question: QuizQuestion,
    index: Int,
    total: Int,
    selected: Int,
    isReview: Boolean,
    timeLeft: Int?,
    fastBonus: Boolean,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit
) {
    val answered = selected >= 0
    val timedOut = selected == TIME_UP
    val isCorrect = answered && selected == question.answer
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit) { Icon(Icons.Default.Close, null, tint = Muted) }
            Column(Modifier.weight(1f)) {
                val label = if (isReview) "REPASO · ${question.level.uppercase()}" else question.level.uppercase()
                Text("$label · ${question.topic.uppercase()}", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Pregunta ${index + 1} de $total", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Text("${(index * 100 / total)}%", color = Muted, fontSize = 12.sp)
        }
        LinearProgressIndicator(progress = { (index + 1).toFloat() / total }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Mint, trackColor = Panel2)

        // Nuevo: barra de tiempo del modo contrarreloj
        if (timeLeft != null) {
            val urgent = timeLeft <= 5
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, null, tint = if (urgent) Danger else Accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = { timeLeft / TIME_PER_QUESTION.toFloat() },
                    modifier = Modifier.weight(1f).height(7.dp),
                    color = if (urgent) Danger else Accent,
                    trackColor = Panel2
                )
                Spacer(Modifier.width(8.dp))
                Text("$timeLeft s", color = if (urgent) Danger else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Se agrega scroll para preguntas largas o con código
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Box(Modifier.fillMaxWidth().height(115.dp).background(Brush.linearGradient(listOf(Color(0xFF292451), Color(0xFF17394A))), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                    Text(question.visual, fontSize = 53.sp)
                }
                Text(question.prompt, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                question.code?.let { Text(it, color = Mint, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth().background(Color(0xFF080D18), RoundedCornerShape(12.dp)).padding(15.dp)) }
                Text("Selecciona una respuesta", color = Muted, fontSize = 12.sp)
                question.options.forEachIndexed { i, option ->
                    val bg = when { answered && i == question.answer -> Color(0xFF164A40); answered && i == selected && !isCorrect -> Color(0xFF572C43); selected == i -> Color(0xFF34305D); else -> Panel }
                    val border = when { answered && i == question.answer -> Mint; answered && i == selected && !isCorrect -> Danger; selected == i -> Accent; else -> Panel2 }
                    Row(Modifier.fillMaxWidth().background(bg, RoundedCornerShape(14.dp)).clickable(enabled = !answered) { onSelect(i) }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(29.dp).background(border.copy(alpha = .2f), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) { Text("${'A' + i}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        Spacer(Modifier.width(12.dp)); Text(option, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        if (answered && i == question.answer) Icon(Icons.Default.CheckCircle, null, tint = Mint)
                        else if (answered && i == selected) Icon(Icons.Default.Cancel, null, tint = Danger)
                    }
                }
                AnimatedVisibility(answered) {
                    Column(Modifier.fillMaxWidth().background(if (isCorrect) Color(0xFF123D36) else Color(0xFF402638), RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        val headline = when {
                            timedOut -> "¡Se acabó el tiempo!"
                            isCorrect && fastBonus -> "¡Correcto! +10 XP · +$FAST_BONUS por rapidez"
                            isCorrect -> "¡Correcto! +10 XP"
                            else -> "Respuesta incorrecta"
                        }
                        Text(headline, color = if (isCorrect) Mint else Color(0xFFFF9AB5), fontWeight = FontWeight.Bold)
                        if (!isCorrect) Text("Guardada en tus errores para repasar después.", color = Muted, fontSize = 11.sp)
                        Text(question.explanation, color = Color(0xFFE0E5F0), fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
        Button(onClick = onNext, enabled = answered, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Bg, disabledContainerColor = Panel2)) {
            Text(if (index == total - 1) "Ver resultados" else "Continuar", fontWeight = FontWeight.Bold); Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ArrowForward, null)
        }
    }
}

@Composable
private fun ResultScreen(
    title: String,
    correct: Int,
    total: Int,
    score: Int,
    bonus: Int,
    timed: Boolean,
    isReview: Boolean,
    pendingMissed: Int,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onProgress: () -> Unit
) {
    val precision = if (total == 0) 0 else correct * 100 / total
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Spacer(Modifier.height(22.dp)); Text(if (isReview) "REPASO FINALIZADO" else "EVALUACIÓN FINALIZADA", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(if (isReview) "🧠" else "🏆", fontSize = 75.sp); Text("¡Buen trabajo!", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text(title, color = Muted)
        Box(Modifier.size(190.dp).background(Brush.linearGradient(listOf(Color(0xFF40366E), Color(0xFF1B3D4C))), RoundedCornerShape(35.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$score", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold); Text("DE 100 PUNTOS", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Corrección: se usa el total real de preguntas, no "10" fijo
            StatCard("Correctas", "$correct / $total", Icons.Default.CheckCircle, Modifier.weight(1f))
            StatCard("Precisión", "$precision%", Icons.Default.TrackChanges, Modifier.weight(1f))
            if (timed) StatCard("Bonus rapidez", "+$bonus", Icons.Default.Timer, Modifier.weight(1f))
        }
        if (isReview) {
            Text(
                if (pendingMissed == 0) "¡Repasaste todos tus errores!" else "Te quedan $pendingMissed pregunta(s) por repasar",
                color = Accent, fontWeight = FontWeight.Bold
            )
        } else {
            val badge = when { score >= 90 -> "Experto"; score >= 70 -> "Avanzando"; score >= 50 -> "En práctica"; else -> "Sigue intentando" }
            Text("Insignia: $badge", color = Accent, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        if (!isReview || pendingMissed > 0) {
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent), shape = RoundedCornerShape(14.dp)) {
                Text(if (isReview) "Repasar de nuevo" else "Repetir evaluación")
            }
        }
        OutlinedButton(onClick = onProgress, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("Ver progreso") }
        TextButton(onClick = onHome) { Text("Volver al inicio", color = Muted) }
    }
}

@Composable
private fun ProgressScreen(attempts: List<Attempt>, missedCount: Int, onBack: () -> Unit) {
    val overall = if (attempts.isEmpty()) 0 else attempts.map { it.score }.average().toInt()
    val totalCorrect = attempts.sumOf { it.correct }
    val totalQuestions = attempts.sumOf { it.total }
    val accuracy = if (totalQuestions == 0) 0 else totalCorrect * 100 / totalQuestions
    // Corrección: toda la pantalla es una sola LazyColumn, así el historial ya no se corta
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Header("Mi progreso", "Tu evolución en Mobile Academy.", onBack) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Nota general", "$overall/100", Icons.Default.EmojiEvents, Modifier.weight(1f))
                StatCard("Aciertos", "$accuracy%", Icons.Default.TrackChanges, Modifier.weight(1f))
                StatCard("Por repasar", "$missedCount", Icons.Default.School, Modifier.weight(1f))
            }
        }
        item { Text("PROGRESO POR NIVEL", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
        items(QuestionBank.levels) { level ->
            val levelAttempts = attempts.filter { it.level == level }
            val best = levelAttempts.maxOfOrNull { it.score } ?: 0
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text(level, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text(if (levelAttempts.isEmpty()) "Sin intentos" else "Mejor: $best/100", color = Mint, fontSize = 12.sp) }
                LinearProgressIndicator(progress = { best / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Accent, trackColor = Panel2)
                Text("${levelAttempts.size} evaluación(es) realizadas", color = Muted, fontSize = 11.sp)
            }
        }
        item { Text("HISTORIAL", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
        if (attempts.isEmpty()) {
            item { Text("Aún no tienes evaluaciones. Completa tu primer nivel para ver resultados aquí.", color = Muted, fontSize = 13.sp) }
        } else {
            items(attempts, key = { it.id }) { attempt ->
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(13.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(attempt.level, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("${attempt.correct}/${attempt.total} respuestas correctas", color = Muted, fontSize = 11.sp)
                        if (attempt.timed) Text("⏱ Contrarreloj · +${attempt.bonus} de bonus", color = Accent, fontSize = 11.sp)
                    }
                    Text("${attempt.score}/100", color = Mint, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Muted) }
        Column { Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 12.sp) }
    }
}
