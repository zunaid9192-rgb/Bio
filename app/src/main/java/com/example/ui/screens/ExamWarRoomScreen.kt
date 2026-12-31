package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AppLang
import com.example.data.BioSeedAtlasAndLabs
import com.example.data.BioSeedQuestions
import com.example.data.L
import com.example.data.McqQuestion
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.delay

@Composable
fun ExamWarRoomScreen(
    lang: AppLang,
    negativeMarking: Boolean,
    lastChallengeCode: String,
    onToggleNegative: (Boolean) -> Unit,
    onWrongMcq: (McqQuestion) -> Unit,
    onQuizFinished: (Int, Float, Int, Int, Int, Int) -> Unit,
    onCopyNotice: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val cs = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = cs.primary,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("MCQ", maxLines = 1) }, modifier = Modifier.testTag("exam_tab_mcq"))
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(L(lang, "সৃজনশীল (CQ)", "CQ"), maxLines = 1) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(L(lang, "ভাইভা", "Viva"), maxLines = 1) })
        }

        when (selectedTab) {
            0 -> McqExamTab(lang, negativeMarking, lastChallengeCode, onToggleNegative, onWrongMcq, onQuizFinished, onCopyNotice)
            1 -> CqPracticeTab(lang)
            else -> VivaExaminerTab(lang)
        }
    }
}

@Composable
private fun McqExamTab(
    lang: AppLang,
    negativeMarking: Boolean,
    lastChallengeCode: String,
    onToggleNegative: (Boolean) -> Unit,
    onWrongMcq: (McqQuestion) -> Unit,
    onQuizFinished: (Int, Float, Int, Int, Int, Int) -> Unit,
    onCopyNotice: () -> Unit
) {
    var chapterFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All 56
    var quizActive by rememberSaveable { mutableStateOf(false) }
    var quizDone by rememberSaveable { mutableStateOf(false) }
    var qIndex by rememberSaveable { mutableIntStateOf(0) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    var wrong by rememberSaveable { mutableIntStateOf(0) }
    var chosenIndex by remember { mutableStateOf<Int?>(null) }
    var elapsedSec by rememberSaveable { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current

    val pool = remember(chapterFilter) {
        val raw = if (chapterFilter == 0) BioSeedQuestions.mcqs else BioSeedQuestions.mcqs.filter { it.chapterId == chapterFilter }
        raw.shuffled().take(10)
    }

    LaunchedEffect(quizActive, quizDone) {
        while (quizActive && !quizDone) {
            delay(1000L)
            elapsedSec++
        }
    }

    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!quizActive) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(L(lang, "অধ্যায়ভিত্তিক বা ফুল মক টেস্ট", "Chapter-wise or Full Mock Exam"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(L(lang, "নেগেটিভ মার্কিং (-0.25)", "Negative Marking (-0.25)"), style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = negativeMarking, onCheckedChange = onToggleNegative)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = chapterFilter == 0, onClick = { chapterFilter = 0 }, label = { Text(L(lang, "সব অধ্যায় (56)", "All (56)")) })
                        listOf(2, 3, 4, 6, 8, 9, 10, 12, 14).forEach { ch ->
                            FilterChip(selected = chapterFilter == ch, onClick = { chapterFilter = ch }, label = { Text(L(lang, "অধ্যায় $ch", "Ch $ch")) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            qIndex = 0; correct = 0; wrong = 0; elapsedSec = 0; chosenIndex = null; quizDone = false; quizActive = true
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_mcq_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(L(lang, "এক্সাম শুরু করো (${pool.size}টি প্রশ্ন)", "Start Mock Test (${pool.size} Qs)"))
                    }
                }
            }
        } else if (quizDone) {
            val finalScore = (correct - if (negativeMarking) wrong * 0.25f else 0f).coerceAtLeast(0f)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = cs.primary.copy(alpha = 0.5f)) {
                    Text(L(lang, "মক টেস্ট ফলাফল 🏆", "Exam Result 🏆"), style = MaterialTheme.typography.headlineMedium, color = cs.primary)
                    Spacer(Modifier.height(8.dp))
                    Text("${L(lang, "স্কোর:", "Score:")} ${"%.2f".format(finalScore)} / ${pool.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${L(lang, "সঠিক:", "Correct:")} $correct • ${L(lang, "ভুল:", "Wrong:")} $wrong • ${L(lang, "সময়:", "Time:")} ${elapsedSec}s", color = cs.onSurfaceVariant)
                    if (lastChallengeCode.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(lastChallengeCode))
                                onCopyNotice()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(L(lang, "বন্ধুদের চ্যালেঞ্জ কোড কপি করো", "Copy Challenge Code"))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { quizActive = false; quizDone = false },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(L(lang, "আরেকটি পরীক্ষা দাও", "Take Another Test"))
                    }
                }
            }
        } else {
            val cur = pool[qIndex]
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BioBadgeChip("Q ${qIndex + 1}/${pool.size}", cs.primary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = extras.amber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${elapsedSec}s", style = MaterialTheme.typography.labelMedium, color = extras.amber)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(cur.question.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    cur.options.forEachIndexed { idx, opt ->
                        val isPicked = chosenIndex == idx
                        val isCorrect = idx == cur.correctIndex
                        val border = when {
                            chosenIndex != null && isCorrect -> cs.primary
                            chosenIndex != null && isPicked && !isCorrect -> extras.crimson
                            else -> extras.glassBorder
                        }
                        Surface(
                            onClick = {
                                if (chosenIndex == null) {
                                    chosenIndex = idx
                                    if (idx == cur.correctIndex) correct++
                                    else { wrong++; onWrongMcq(cur) }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = border.copy(alpha = if (chosenIndex != null && (isCorrect || isPicked)) 0.16f else 0.04f),
                            border = BorderStroke(1.2.dp, border),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "${'A' + idx}.  ${opt.get(lang)}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp),
                                color = cs.onSurface
                            )
                        }
                    }
                    if (chosenIndex != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = cs.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                            Text(cur.explanation.get(lang), style = MaterialTheme.typography.bodyMedium, color = cs.onSecondaryContainer, modifier = Modifier.padding(10.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (qIndex + 1 < pool.size) {
                                    qIndex++
                                    chosenIndex = null
                                } else {
                                    val finalScore = (correct - if (negativeMarking) wrong * 0.25f else 0f).coerceAtLeast(0f)
                                    onQuizFinished(chapterFilter, finalScore, pool.size, correct, wrong, elapsedSec)
                                    quizDone = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (qIndex + 1 < pool.size) L(lang, "পরবর্তী প্রশ্ন →", "Next Question →") else L(lang, "ফলাফল দেখো", "See Results"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CqPracticeTab(lang: AppLang) {
    val cs = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(BioSeedAtlasAndLabs.cqQuestions, key = { it.id }) { cq ->
            var showAns by remember { mutableStateOf(false) }
            val checkedRubric = remember { mutableStateMapOf<Int, Boolean>() }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                BioBadgeChip(L(lang, "সৃজনশীল প্রশ্ন • অধ্যায় ${cq.chapterId}", "CQ • Ch ${cq.chapterId}"), cs.primary)
                Spacer(Modifier.height(8.dp))
                Text(L(lang, "উদ্দীপক:", "Stimulus:"), style = MaterialTheme.typography.labelLarge, color = cs.secondary)
                Text(cq.stem.get(lang), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                listOf("ক" to cq.ka, "খ" to cq.kha, "গ" to cq.ga, "ঘ" to cq.gha).forEach { (k, pair) ->
                    Column(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("$k) ${pair.first.get(lang)}", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        AnimatedVisibility(showAns) {
                            Text("→ ${pair.second.get(lang)}", style = MaterialTheme.typography.bodyMedium, color = cs.primary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { showAns = !showAns }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(if (showAns) L(lang, "উত্তর লুকাও", "Hide Answers") else L(lang, "ক, খ, গ, ঘ উত্তর ও রুব্রিক দেখো", "Show Breakdown & Rubric"))
                }
                AnimatedVisibility(showAns) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(L(lang, "স্ব-মূল্যায়ন রুব্রিক:", "Self-Rubric Checklist:"), style = MaterialTheme.typography.labelLarge)
                        cq.rubricPoints.forEachIndexed { idx, pt ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = checkedRubric[idx] == true, onCheckedChange = { checkedRubric[idx] = it })
                                Text(pt.get(lang), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VivaExaminerTab(lang: AppLang) {
    val questions = BioSeedAtlasAndLabs.vivaQuestions
    var idx by rememberSaveable { mutableIntStateOf(0) }
    var answerText by remember { mutableStateOf("") }
    var evaluation by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) answerText = matches.first()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLang.BN) "bn-BD" else "en-US")
            }
            runCatching { speechLauncher.launch(intent) }
        }
    }

    val cur = questions[idx % questions.size]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                BioBadgeChip("${L(lang, "ভাইভা প্রশ্ন", "Viva Q")} ${(idx % questions.size) + 1}/${questions.size}", extras.violet)
                Spacer(Modifier.height(10.dp))
                Text(cur.prompt.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = { Text(L(lang, "উত্তর লিখো অথবা মাইক ব্যবহার করো", "Type or speak your answer")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLang.BN) "bn-BD" else "en-US")
                                }
                                runCatching { speechLauncher.launch(intent) }
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L(lang, "ভয়েস উত্তর", "Voice"))
                    }
                    Button(
                        onClick = {
                            val low = answerText.lowercase()
                            val hit = cur.keywords.count { low.contains(it.lowercase()) }
                            val missed = cur.keywords.filterNot { low.contains(it.lowercase()) }
                            val score = ((hit.toFloat() / cur.keywords.size.coerceAtLeast(1)) * 100f).toInt().coerceIn(if (answerText.isNotBlank()) 25 else 0, 100)
                            evaluation = score to missed
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(L(lang, "যাচাই করো", "Evaluate"))
                    }
                }
                if (evaluation != null) {
                    val (score, missed) = evaluation!!
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = cs.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${L(lang, "কনফিডেন্স স্কোর:", "Confidence Score:")} $score%", fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
                            Text("${L(lang, "আদর্শ উত্তর:", "Model Answer:")} ${cur.idealAnswer.get(lang)}", style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer)
                            if (missed.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text("${L(lang, "বাদ পড়া মূল শব্দ:", "Missed Points:")} ${missed.take(3).joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = extras.amber)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { idx++; answerText = ""; evaluation = null },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(L(lang, "পরবর্তী ভাইভা প্রশ্ন →", "Next Viva Question →"))
                }
            }
        }
    }
}
