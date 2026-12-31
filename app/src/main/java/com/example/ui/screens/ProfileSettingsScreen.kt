package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.APP_NAME
import com.example.data.APP_SUBTITLE
import com.example.data.AppLang
import com.example.data.AppScreen
import com.example.data.BioPrefsState
import com.example.data.BioSeedChapters
import com.example.data.L
import com.example.data.StudyRoutineEntity
import com.example.data.WeakTopicEntity
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.components.MandatoryCreditBanner
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
    prefs: BioPrefsState,
    routines: List<StudyRoutineEntity>,
    weakTopics: List<WeakTopicEntity>,
    onToggleLang: () -> Unit,
    onToggleDark: (Boolean) -> Unit,
    onToggleLite: (Boolean) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onToggleChapterDone: (Int) -> Unit,
    onAddRoutine: (Int, String, Int, String, String) -> Unit,
    onDeleteRoutine: (Int) -> Unit,
    onAddWeakTopic: (Int, String, String, String) -> Unit,
    onToggleWeakResolved: (Int, Boolean) -> Unit,
    onDeleteWeakTopic: (Int) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onUpgradeGuest: (String, String, String, () -> Unit) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onLogout: () -> Unit
) {
    val lang = prefs.language
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showEditProfile by remember { mutableStateOf(false) }
    var editName by remember(prefs.displayName) { mutableStateOf(prefs.displayName) }
    var editClass by remember(prefs.studentClass) { mutableStateOf(prefs.studentClass) }
    var editSchool by remember(prefs.schoolOrBatch) { mutableStateOf(prefs.schoolOrBatch) }
    var editBio by remember(prefs.bioLine) { mutableStateOf(prefs.bioLine) }

    var showUpgrade by remember { mutableStateOf(false) }
    var upName by remember { mutableStateOf("") }
    var upEmail by remember { mutableStateOf("") }
    var upPass by remember { mutableStateOf("") }

    // Weak topic form
    var weakTopicInput by remember { mutableStateOf("") }
    var weakChapterId by remember { mutableIntStateOf(2) }
    var weakSeverity by remember { mutableStateOf("HIGH") }

    // Quick schedule form
    val dayNames = listOf("শনি/Sat", "রবি/Sun", "সোম/Mon", "মঙ্গল/Tue", "বুধ/Wed", "বৃহ/Thu", "শুক্র/Fri")
    var schDay by remember { mutableIntStateOf(0) }
    var schTime by remember { mutableStateOf("07:00 PM") }
    var schTeacher by remember { mutableStateOf("") }
    var schTopic by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText().orEmpty()
                if (text.isNotBlank()) onImportJson(text)
            }
        }
    }

    val hasPhoto = prefs.profilePhotoPath.isNotBlank() && File(prefs.profilePhotoPath).exists()
    val readCount = prefs.completedChapters.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Profile Card with Photo Picker + Edit Info + Mandatory Credit
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = cs.primary.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(cs.primaryContainer)
                            .border(2.dp, cs.primary, CircleShape)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasPhoto) {
                            AsyncImage(
                                model = File(prefs.profilePhotoPath),
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Filled.Person, contentDescription = "Add profile photo", tint = cs.onPrimaryContainer, modifier = Modifier.size(38.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = "Change photo", tint = cs.onPrimary, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prefs.displayName.ifBlank { "Student" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(prefs.studentClass, style = MaterialTheme.typography.labelLarge, color = cs.primary)
                        if (prefs.schoolOrBatch.isNotBlank()) {
                            Text(prefs.schoolOrBatch, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        if (prefs.bioLine.isNotBlank()) {
                            Text(prefs.bioLine, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        }
                        Text("ID: ${prefs.userId}", style = MaterialTheme.typography.labelSmall, color = cs.secondary)
                    }
                    IconButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_btn")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = cs.primary)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L(lang, "ছবি অ্যাড করো", "Add Photo"))
                    }
                    Button(
                        onClick = { showEditProfile = true },
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L(lang, "প্রোফাইল সাজাও", "Edit Profile"))
                    }
                }

                if (prefs.isGuest) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showUpgrade = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upgrade_guest_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Upgrade, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(L(lang, "এক ক্লিকে ফুল অ্যাকাউন্টে আপগ্রেড করো", "Upgrade Guest to Full Account"))
                    }
                }
                Spacer(Modifier.height(10.dp))
                MandatoryCreditBanner(compact = true)
            }
        }

        // 2. Direct Biology Exam Launch Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("profile_exam_shortcut"),
                borderColor = extras.crimson.copy(alpha = 0.5f),
                onClick = { onNavigate(AppScreen.EXAM_WAR_ROOM) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = extras.crimson, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(L(lang, "বায়োলজি এক্সাম দাও!", "Take Biology Exam"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = extras.crimson)
                            Text(L(lang, "৫৬+ MCQ মক টেস্ট • সৃজনশীল (CQ) • ভয়েস ভাইভা", "56+ MCQs • CQ Rubrics • Voice Viva"), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                    }
                    Button(onClick = { onNavigate(AppScreen.EXAM_WAR_ROOM) }, shape = RoundedCornerShape(12.dp)) {
                        Text(L(lang, "শুরু", "Start"))
                    }
                }
            }
        }

        // 3. Chapters Completed Tracker ("বায়োলজি কয় চ্যাপ্টার পড়া হইছে")
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = cs.primary.copy(alpha = 0.35f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        L(lang, "বায়োলজি কয় চ্যাপ্টার পড়া হয়েছে?", "Biology Chapters Completed"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    BioBadgeChip("$readCount / 14", cs.primary)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (readCount / 14f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = cs.primary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    L(lang, "পড়া শেষ হলে অধ্যায়ের চিপে ট্যাপ করো:", "Tap chapters you have finished studying:"),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                val rows = BioSeedChapters.chapters.chunked(2)
                rows.forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { ch ->
                            val done = prefs.completedChapters.contains(ch.id)
                            FilterChip(
                                selected = done,
                                onClick = { onToggleChapterDone(ch.id) },
                                label = { Text("${ch.numberLabel.get(lang)}: ${ch.title.get(lang)}", maxLines = 1) },
                                leadingIcon = if (done) {
                                    { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.weight(1f).testTag("ch_done_${ch.id}")
                            )
                        }
                    }
                }
            }
        }

        // 4. Problem / Weak Topics Tracker ("বায়োলজির কি কি টপিক সমস্যা আছে")
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.amber.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = extras.amber)
                        Spacer(Modifier.width(8.dp))
                        Text(L(lang, "সমস্যাযুক্ত টপিক ট্র্যাকার", "Problem / Weak Topics"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    BioBadgeChip("${weakTopics.count { !it.isResolved }} ${L(lang, "বাকি", "Open")}", extras.amber)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = weakTopicInput,
                    onValueChange = { weakTopicInput = it },
                    label = { Text(L(lang, "যে টপিকে সমস্যা (যেমন: ক্রেবস চক্র)", "Problem topic (e.g. Krebs cycle)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("weak_topic_input")
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("HIGH" to L(lang, "বেশি কঠিন", "High"), "MEDIUM" to L(lang, "মাঝারি", "Medium"), "LOW" to L(lang, "কম", "Low")).forEach { (sev, lbl) ->
                        FilterChip(selected = weakSeverity == sev, onClick = { weakSeverity = sev }, label = { Text(lbl) })
                    }
                    listOf(2, 4, 6, 8, 10, 12, 14).forEach { ch ->
                        FilterChip(selected = weakChapterId == ch, onClick = { weakChapterId = ch }, label = { Text(L(lang, "অ:$ch", "Ch $ch")) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        if (weakTopicInput.isNotBlank()) {
                            onAddWeakTopic(weakChapterId, weakTopicInput, weakSeverity, "")
                            weakTopicInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_weak_topic_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L(lang, "সমস্যা তালিকায় যুক্ত করো", "Add Problem Topic"))
                }
                if (weakTopics.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    weakTopics.forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                                Checkbox(checked = w.isResolved, onCheckedChange = { onToggleWeakResolved(w.id, it) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = w.topic,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            textDecoration = if (w.isResolved) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text("${L(lang, "অধ্যায়", "Ch")} ${w.chapterId} • ${w.severity}", style = MaterialTheme.typography.labelSmall, color = if (w.severity == "HIGH" && !w.isResolved) extras.crimson else cs.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteWeakTopic(w.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete topic", tint = extras.crimson, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Teacher/Tutor Schedule ("কোন দিন কার পড়া আছে")
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.cyan.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = extras.cyan)
                    Spacer(Modifier.width(8.dp))
                    Text(L(lang, "পড়ার শিডিউল (কোন দিন কার পড়া আছে)", "Class / Tutor Schedule"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayNames.forEachIndexed { idx, d ->
                        FilterChip(selected = schDay == idx, onClick = { schDay = idx }, label = { Text(d.substringAfter("/")) })
                    }
                }
                OutlinedTextField(
                    value = schTeacher,
                    onValueChange = { schTeacher = it },
                    label = { Text(L(lang, "কার পড়া / স্যার / ব্যাচ", "Teacher / Tutor / Batch name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = schTopic,
                        onValueChange = { schTopic = it },
                        label = { Text(L(lang, "বিষয় / অধ্যায়", "Topic")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = schTime,
                        onValueChange = { schTime = it },
                        label = { Text(L(lang, "সময়", "Time")) },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (schTopic.isNotBlank() || schTeacher.isNotBlank()) {
                            onAddRoutine(schDay, schTime, 1, schTopic.ifBlank { "Biology Class" }, schTeacher)
                            schTopic = ""; schTeacher = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(L(lang, "শিডিউলে যোগ করো", "Add to Schedule"))
                }
                if (routines.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    routines.take(7).forEach { r ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${dayNames.getOrElse(r.dayOfWeek) { "Sat" }} • ${r.timeSlot}", style = MaterialTheme.typography.labelSmall, color = cs.primary, fontWeight = FontWeight.Bold)
                                    Text(r.topic, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    if (r.teacherName.isNotBlank()) {
                                        Text("👨‍🏫 ${r.teacherName}", style = MaterialTheme.typography.labelSmall, color = extras.cyan)
                                    }
                                }
                                IconButton(onClick = { onDeleteRoutine(r.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete schedule", tint = extras.crimson, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Theme, Language & Performance Engine
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(L(lang, "সেটিংস ও পারফরম্যান্স ইঞ্জিন", "Settings & Performance"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = cs.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(L(lang, "ভাষা: বাংলা ↔ English", "Language"))
                    }
                    OutlinedButton(onClick = onToggleLang, modifier = Modifier.height(42.dp)) {
                        Text(if (lang == AppLang.BN) "বাংলা" else "EN")
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = extras.cyan)
                        Spacer(Modifier.width(8.dp))
                        Text(L(lang, "Dark Bio-Neon থিম", "Dark Bio-Neon Theme"))
                    }
                    Switch(checked = prefs.darkTheme, onCheckedChange = onToggleDark)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = extras.amber)
                        Spacer(Modifier.width(8.dp))
                        Text(L(lang, "Lite / Low-Data মোড", "Lite / Low-Data Mode"))
                    }
                    Switch(checked = prefs.liteMode, onCheckedChange = onToggleLite)
                }
            }
        }

        // 7. Backup & About
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(L(lang, "অফলাইন ব্যাকআপ (.json)", "Offline Backup (.json)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { exportLauncher.launch("biobeans_backup.json") }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                    OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = cs.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("$APP_NAME — $APP_SUBTITLE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                MandatoryCreditBanner()
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = extras.crimson)
                    Spacer(Modifier.width(6.dp))
                    Text(L(lang, "লগআউট (Sign Out)", "Sign Out"), color = extras.crimson)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showEditProfile) {
        ModalBottomSheet(
            onDismissRequest = { showEditProfile = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(L(lang, "প্রোফাইল তৈরি / এডিট করো", "Create / Edit Profile"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text(L(lang, "তোমার নাম", "Full Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = editClass, onValueChange = { editClass = it }, label = { Text(L(lang, "শ্রেণী (যেমন: Class 10, SSC)", "Class / Group")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = editSchool, onValueChange = { editSchool = it }, label = { Text(L(lang, "স্কুল / ব্যাচ", "School / Batch")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = editBio, onValueChange = { editBio = it }, label = { Text(L(lang, "লক্ষ্য / বায়ো", "Study Goal / Bio")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onUpdateProfile(editName, editClass, editSchool, editBio)
                        showEditProfile = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(L(lang, "প্রোফাইল সংরক্ষণ করো", "Save Profile"))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showUpgrade) {
        ModalBottomSheet(
            onDismissRequest = { showUpgrade = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(L(lang, "গেস্ট অ্যাকাউন্ট আপগ্রেড", "Upgrade Guest Account"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = upName, onValueChange = { upName = it }, label = { Text(L(lang, "পূর্ণ নাম", "Full Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = upEmail, onValueChange = { upEmail = it }, label = { Text(L(lang, "ইমেইল", "Email")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = upPass, onValueChange = { upPass = it }, label = { Text(L(lang, "পাসওয়ার্ড", "Password")) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onUpgradeGuest(upName, upEmail, upPass) { showUpgrade = false } },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(L(lang, "প্রোগ্রেসসহ আপগ্রেড করো", "Upgrade & Preserve Progress"))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
