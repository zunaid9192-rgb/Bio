package com.example.ui.screens

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.BioPrefsState
import com.example.data.L
import com.example.data.StudyRoutineEntity
import com.example.ui.PomodoroState
import com.example.ui.components.GlassCard
import com.example.ui.components.RadialGoalRing
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun CommandCenterScreen(
    prefs: BioPrefsState,
    pomodoro: PomodoroState,
    routines: List<StudyRoutineEntity>,
    onSetGoalHours: (Int) -> Unit,
    onSelectPomodoroMode: (Int) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onAddRoutine: (Int, String, Int, String, String) -> Unit,
    onToggleRoutine: (Int, Boolean) -> Unit,
    onDeleteRoutine: (Int) -> Unit
) {
    val lang = prefs.language
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    var ambientPlaying by remember { mutableStateOf(false) }
    var audioJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            audioJob?.cancel()
            ambientPlaying = false
        }
    }

    fun toggleAmbientSound() {
        if (ambientPlaying) {
            audioJob?.cancel()
            ambientPlaying = false
        } else {
            ambientPlaying = true
            audioJob = CoroutineScope(Dispatchers.IO).launch {
                val sampleRate = 22050
                val minBuf = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(minBuf.coerceAtLeast(2048))
                    .build()
                runCatching {
                    track.play()
                    val buf = ShortArray(1024)
                    var last = 0f
                    while (isActive) {
                        for (i in buf.indices) {
                            val white = Random.nextFloat() * 2f - 1f
                            last = (last + 0.02f * white) / 1.02f // soft brown noise rain/lab hum
                            buf[i] = (last * 6000f).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        }
                        track.write(buf, 0, buf.size)
                    }
                }
                runCatching { track.stop(); track.release() }
            }
        }
    }

    var newTopic by remember { mutableStateOf("") }
    var newTeacher by remember { mutableStateOf("") }
    var newTime by remember { mutableStateOf("08:00 PM") }
    var newDay by remember { mutableIntStateOf(0) }
    val dayNames = listOf("শনি/Sat", "রবি/Sun", "সোম/Mon", "মঙ্গল/Tue", "বুধ/Wed", "বৃহ/Thu", "শুক্র/Fri")
    val goalMin = prefs.dailyGoalHours * 60
    val goalProg = (prefs.studiedMinutesToday.toFloat() / goalMin).coerceIn(0f, 1f)
    val pomoProg = 1f - (pomodoro.remainingSeconds.toFloat() / (pomodoro.modeMinutes * 60).coerceAtLeast(1))
    val mins = pomodoro.remainingSeconds / 60
    val secs = pomodoro.remainingSeconds % 60

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Goal & Streak Calendar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadialGoalRing(
                        progress = goalProg,
                        centerTitle = "${prefs.dailyGoalHours}h",
                        centerSubtitle = "${prefs.studiedMinutesToday}m",
                        size = 98.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(L(lang, "দৈনিক পড়ার লক্ষ্য (১–৬ ঘণ্টা)", "Daily Goal (1–6 hours)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Slider(
                            value = prefs.dailyGoalHours.toFloat(),
                            onValueChange = { onSetGoalHours(it.toInt()) },
                            valueRange = 1f..6f,
                            steps = 4
                        )
                        Text("🔥 ${prefs.streakDays} ${L(lang, "দিনের স্ট্রিক চলছে!", "day study streak!")}", color = extras.amber, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dayNames.forEachIndexed { idx, name ->
                        val active = idx < prefs.streakDays.coerceAtMost(7)
                        Surface(
                            shape = CircleShape,
                            color = if (active) cs.primary else cs.surfaceVariant,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = name.substringAfter("/").take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pomodoro + Ambient Lab Sound
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.cyan.copy(alpha = 0.4f)) {
                Text(L(lang, "পোমোডোরো ফোকাস ও অ্যাম্বিয়েন্ট সাউন্ড", "Pomodoro Focus & Ambient Sound"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25 to "25m", 5 to "5m Break", 15 to "15m").forEach { (m, lbl) ->
                        FilterChip(selected = pomodoro.modeMinutes == m, onClick = { onSelectPomodoroMode(m) }, label = { Text(lbl) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    RadialGoalRing(
                        progress = pomoProg,
                        centerTitle = "%02d:%02d".format(mins, secs),
                        centerSubtitle = if (pomodoro.isRunning) "FOCUS" else "READY",
                        size = 132.dp,
                        color = extras.cyan
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onTogglePomodoro,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pomodoro_toggle_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(if (pomodoro.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (pomodoro.isRunning) L(lang, "বিরতি", "Pause") else L(lang, "শুরু", "Start"))
                    }
                    OutlinedButton(onClick = onResetPomodoro, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reset")
                    }
                    OutlinedButton(onClick = { toggleAmbientSound() }, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Icon(if (ambientPlaying) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff, contentDescription = "Ambient Sound", tint = if (ambientPlaying) cs.primary else cs.onSurfaceVariant)
                    }
                }
            }
        }

        // Weekly Biology Routine Builder
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(L(lang, "সাপ্তাহিক জীববিজ্ঞান রুটিন বিল্ডার", "Weekly Biology Routine"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newTopic,
                    onValueChange = { newTopic = it },
                    label = { Text(L(lang, "নতুন পড়ার টপিক", "Study topic")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = newTeacher,
                    onValueChange = { newTeacher = it },
                    label = { Text(L(lang, "কার পড়া / স্যার / ব্যাচ", "Teacher / Tutor / Batch")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it },
                        label = { Text(L(lang, "সময়", "Time")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newTopic.isNotBlank() || newTeacher.isNotBlank()) {
                                onAddRoutine(newDay, newTime, 2, newTopic.ifBlank { "Biology Class" }, newTeacher)
                                newTopic = ""
                                newTeacher = ""
                                newDay = (newDay + 1) % 7
                            }
                        },
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(L(lang, "যুক্ত", "Add"))
                    }
                }
            }
        }

        items(routines, key = { it.id }) { item ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.isDone, onCheckedChange = { onToggleRoutine(item.id, it) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${dayNames.getOrElse(item.dayOfWeek) { "Sat" }} • ${item.timeSlot}", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                        Text(item.topic, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                        if (item.teacherName.isNotBlank()) {
                            Text("👨‍🏫 ${item.teacherName}", style = MaterialTheme.typography.labelSmall, color = extras.cyan)
                        }
                    }
                    IconButton(onClick = { onDeleteRoutine(item.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete routine", tint = extras.crimson)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
