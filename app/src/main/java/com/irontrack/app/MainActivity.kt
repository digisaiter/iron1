package com.irontrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private data class Exercise(val en: String, val fa: String, val sets: String)
private data class TrainingDay(val en: String, val fa: String, val exercises: List<Exercise>)

private val plan = listOf(
    TrainingDay("Day 1 · Chest & Triceps", "روز ۱ · سینه و پشت بازو", listOf(
        Exercise("Bench Press", "پرس سینه هالتر", "4 × 6–10"),
        Exercise("Incline Dumbbell Press", "پرس بالا سینه دمبل", "3 × 8–12"),
        Exercise("Cable Fly", "قفسه سیم‌کش", "3 × 12–15"),
        Exercise("Triceps Pushdown", "پشت بازو سیم‌کش", "3 × 10–12"),
        Exercise("Overhead Triceps Extension", "پشت بازو بالای سر", "3 × 10–12")
    )),
    TrainingDay("Day 2 · Back & Biceps", "روز ۲ · پشت و جلو بازو", listOf(
        Exercise("Lat Pulldown", "لت سیم‌کش", "4 × 8–12"),
        Exercise("Barbell Row", "زیر بغل هالتر", "3 × 6–10"),
        Exercise("Seated Cable Row", "قایقی سیم‌کش", "3 × 10–12"),
        Exercise("Dumbbell Curl", "جلو بازو دمبل", "3 × 10–12"),
        Exercise("Hammer Curl", "چکشی", "3 × 10–12")
    )),
    TrainingDay("Day 3 · Legs & Abs", "روز ۳ · پا و شکم", listOf(
        Exercise("Squat", "اسکوات", "4 × 6–10"),
        Exercise("Romanian Deadlift", "ددلیفت رومانیایی", "3 × 8–10"),
        Exercise("Leg Press", "پرس پا", "3 × 10–12"),
        Exercise("Leg Curl", "پشت پا دستگاه", "3 × 10–12"),
        Exercise("Calf Raise", "ساق پا", "4 × 12–15"),
        Exercise("Plank", "پلانک", "3 × 30–60 sec")
    )),
    TrainingDay("Day 4 · Shoulders & Arms", "روز ۴ · سرشانه و بازو", listOf(
        Exercise("Overhead Press", "پرس سرشانه", "4 × 6–10"),
        Exercise("Lateral Raise", "نشر جانب", "3 × 12–15"),
        Exercise("Rear Delt Fly", "نشر خم", "3 × 12–15"),
        Exercise("EZ Bar Curl", "جلو بازو EZ", "3 × 8–12"),
        Exercise("Skull Crusher", "پشت بازو خوابیده", "3 × 8–12")
    ))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IronTrackApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IronTrackApp() {
    var isPersian by remember { mutableStateOf(true) }
    var selectedDay by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(setOf<String>()) }
    var restSeconds by remember { mutableIntStateOf(90) }
    var timerRunning by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(90) }

    LaunchedEffect(timerRunning, remaining) {
        if (timerRunning && remaining > 0) {
            delay(1000)
            remaining -= 1
        } else if (remaining == 0) timerRunning = false
    }

    val day = plan[selectedDay]
    val total = plan.sumOf { it.exercises.size }
    val done = completed.size
    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFFB8F36B))) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("IRON TRACK", fontWeight = FontWeight.Black) },
                    actions = {
                        TextButton(onClick = { isPersian = !isPersian }) {
                            Text(if (isPersian) "EN" else "FA")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(if (isPersian) "برنامه تمرینی تو" else "YOUR TRAINING PLAN", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(if (isPersian) "۴ جلسه در هفته · ثبت پیشرفت تمرین" else "4 sessions per week · Track your progress")
                            LinearProgressIndicator(progress = { if (total == 0) 0f else done.toFloat() / total }, modifier = Modifier.fillMaxWidth())
                            Text("$done / $total ${if (isPersian) "حرکت تکمیل‌شده" else "exercises completed"}")
                        }
                    }
                }
                item {
                    Text(if (isPersian) "انتخاب جلسه" else "SELECT WORKOUT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        plan.forEachIndexed { index, _ ->
                            FilterChip(selected = selectedDay == index, onClick = { selectedDay = index }, label = { Text(if (isPersian) "روز ${index + 1}" else "Day ${index + 1}") })
                        }
                    }
                }
                item {
                    Text(if (isPersian) day.fa else day.en, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(day.exercises) { exercise ->
                    val key = "$selectedDay-${exercise.en}"
                    Card {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = key in completed, onCheckedChange = { checked ->
                                completed = if (checked) completed + key else completed - key
                            })
                            Column(Modifier.weight(1f)) {
                                Text(if (isPersian) exercise.fa else exercise.en, fontWeight = FontWeight.SemiBold)
                                Text(exercise.sets, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (isPersian) "تایمر استراحت" else "REST TIMER", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("%02d:%02d".format(remaining / 60, remaining % 60), style = MaterialTheme.typography.headlineLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { restSeconds = 60; remaining = 60; timerRunning = false }) { Text("60s") }
                                OutlinedButton(onClick = { restSeconds = 90; remaining = 90; timerRunning = false }) { Text("90s") }
                                OutlinedButton(onClick = { restSeconds = 120; remaining = 120; timerRunning = false }) { Text("120s") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { if (remaining == 0) remaining = restSeconds; timerRunning = !timerRunning }) {
                                    Text(if (timerRunning) { if (isPersian) "توقف" else "Pause" } else { if (isPersian) "شروع" else "Start" })
                                }
                                OutlinedButton(onClick = { timerRunning = false; remaining = restSeconds }) { Text(if (isPersian) "بازنشانی" else "Reset") }
                            }
                        }
                    }
                }
            }
        }
    }
}
