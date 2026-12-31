package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.BioSeedAtlasAndLabs
import com.example.data.BioSeedChapters
import com.example.data.ConceptDebtEntity
import com.example.data.L
import com.example.data.SrsCardEntity
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.delay

@Composable
fun MemoryEngineScreen(
    lang: AppLang,
    debtItems: List<ConceptDebtEntity>,
    srsCards: List<SrsCardEntity>,
    onRateSrs: (String, SrsCardEntity?, Int) -> Unit,
    onResolveDebt: (ConceptDebtEntity, Boolean) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    val flashcards = remember {
        BioSeedChapters.chapters.flatMap { ch ->
            ch.keyTerms.mapIndexed { idx, (term, def) ->
                Triple("srs_${ch.id}_$idx", term, def)
            }
        }
    }
    var cardIndex by rememberSaveable { mutableIntStateOf(0) }
    var revealAnswer by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = cs.primary,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("SRS", maxLines = 1) }, modifier = Modifier.testTag("mem_tab_srs"))
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(L(lang, "ড্রিল", "Drill"), maxLines = 1) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Debt(${debtItems.size})", maxLines = 1) })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(L(lang, "তুলনা", "Compare"), maxLines = 1) })
        }

        when (selectedTab) {
            0 -> {
                val (cardId, term, def) = flashcards[cardIndex % flashcards.size]
                val existing = srsCards.firstOrNull { it.cardId == cardId }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().testTag("srs_flashcard"),
                            onClick = { revealAnswer = !revealAnswer },
                            borderColor = cs.primary.copy(alpha = 0.45f)
                        ) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                BioBadgeChip("${L(lang, "কার্ড", "Card")} ${(cardIndex % flashcards.size) + 1}/${flashcards.size}", cs.primary)
                                BioBadgeChip(L(lang, "ব্যবধান: ${existing?.intervalDays ?: 1} দিন", "Interval: ${existing?.intervalDays ?: 1}d"), extras.cyan)
                            }
                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = term.get(lang),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface
                            )
                            Spacer(Modifier.height(14.dp))
                            if (revealAnswer) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cs.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = def.get(lang),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = cs.onPrimaryContainer,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = L(lang, "উত্তর দেখতে কার্ডে ট্যাপ করো...", "Tap card to reveal definition..."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                Triple(1, L(lang, "আবার", "Again"), extras.crimson),
                                Triple(2, L(lang, "কঠিন", "Hard"), extras.amber),
                                Triple(3, L(lang, "ভালো", "Good"), cs.primary),
                                Triple(4, L(lang, "সহজ", "Easy"), extras.cyan)
                            ).forEach { (q, lbl, color) ->
                                Button(
                                    onClick = {
                                        onRateSrs(cardId, existing, q)
                                        revealAnswer = false
                                        cardIndex = (cardIndex + 1) % flashcards.size
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = color),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Text(lbl, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val drills = BioSeedAtlasAndLabs.diagramDrills
                var drillIdx by rememberSaveable { mutableIntStateOf(0) }
                val drill = drills[drillIdx % drills.size]
                var labelStep by remember(drillIdx) { mutableIntStateOf(0) }
                var drillStatus by remember(drillIdx) { mutableStateOf("") }
                val currentPair = drill.labels[labelStep % drill.labels.size]
                val shuffledOptions = remember(drillIdx, labelStep) { drill.labels.map { it.second }.shuffled() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            drills.forEachIndexed { idx, d ->
                                FilterChip(
                                    selected = idx == drillIdx,
                                    onClick = { drillIdx = idx },
                                    label = { Text(d.title.get(lang).take(14)) }
                                )
                            }
                        }
                    }
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            BioBadgeChip(L(lang, "ব্লাইন্ড ডায়াগ্রাম ড্রিল", "Blind Diagram Drill"), extras.violet)
                            Spacer(Modifier.height(10.dp))
                            Text(drill.title.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extras.cyan.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${L(lang, "টার্গেট অংশ:", "Target Part:")} [ ? ]  (#${labelStep + 1}/${drill.labels.size}, ID: ${currentPair.first.uppercase()})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = extras.cyan,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            shuffledOptions.forEach { opt ->
                                OutlinedButton(
                                    onClick = {
                                        if (opt == currentPair.second) {
                                            drillStatus = "✅ ${L(lang, "সঠিক লেবেল!", "Correct!")}"
                                            labelStep = (labelStep + 1) % drill.labels.size
                                        } else {
                                            drillStatus = "❌ ${L(lang, "আবার চেষ্টা করো!", "Try again!")}"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(opt.get(lang))
                                }
                            }
                            if (drillStatus.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(drillStatus, style = MaterialTheme.typography.titleMedium, color = cs.primary)
                            }
                        }
                    }
                }
            }

            2 -> {
                var recallSeconds by remember { mutableIntStateOf(60) }
                var timerActive by remember { mutableStateOf(false) }
                LaunchedEffect(timerActive) {
                    while (timerActive && recallSeconds > 0) {
                        delay(1000L)
                        recallSeconds--
                    }
                    if (recallSeconds == 0) timerActive = false
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.crimson.copy(alpha = 0.4f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(L(lang, "Concept Debt ভল্ট (১/৩/৭ দিন)", "Concept Debt Vault (1/3/7d)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(L(lang, "ভুল MCQ এখানে জমে থাকে। ৬০ সেকেন্ডে রিকল করো!", "Missed MCQs queue here for 60s recall drills."), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                }
                                Button(onClick = { recallSeconds = 60; timerActive = !timerActive }) {
                                    Text(if (timerActive) "${recallSeconds}s" else L(lang, "৬০s শুরু", "Start 60s"))
                                }
                            }
                        }
                    }
                    if (debtItems.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    L(lang, "দারুণ! কোনো Concept Debt বাকি নেই। এক্সাম ওয়ার-রুমে কুইজ দিলে ভুল প্রশ্ন এখানে আসবে।", "All clear! No Concept Debt due. Missed MCQs in Exam War-Room appear here."),
                                    color = cs.primary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    } else {
                        items(debtItems, key = { it.questionId }) { item ->
                            var showAns by remember { mutableStateOf(false) }
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                BioBadgeChip(L(lang, "ধাপ ${item.reviewStage + 1}/3 • ভুল ${item.wrongCount}x", "Stage ${item.reviewStage + 1}/3 • Missed ${item.wrongCount}x"), extras.crimson)
                                Spacer(Modifier.height(6.dp))
                                Text(item.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                if (showAns) {
                                    Text("${L(lang, "সঠিক উত্তর:", "Answer:")} ${item.correctAnswerText}", color = cs.primary, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onResolveDebt(item, false) }, modifier = Modifier.weight(1f).height(48.dp)) {
                                            Text(L(lang, "মনে ছিল না", "Forgot"))
                                        }
                                        Button(onClick = { onResolveDebt(item, true) }, modifier = Modifier.weight(1f).height(48.dp)) {
                                            Text(L(lang, "মনে আছে! ✓", "Got It! ✓"))
                                        }
                                    }
                                } else {
                                    OutlinedButton(onClick = { showAns = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                        Text(L(lang, "উত্তর যাচাই করো", "Reveal Answer"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(BioSeedAtlasAndLabs.comparisons, key = { it.id }) { card ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.cyan.copy(alpha = 0.35f)) {
                            Text(card.title.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.primary)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(L(lang, "বিষয়", "Aspect"), modifier = Modifier.weight(0.9f), style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                                Text(card.leftTitle.get(lang), modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.labelLarge, color = extras.cyan, fontWeight = FontWeight.Bold)
                                Text(card.rightTitle.get(lang), modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.labelLarge, color = extras.amber, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            card.rows.forEach { row ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = cs.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                ) {
                                    Row(modifier = Modifier.padding(8.dp)) {
                                        Text(row.aspect.get(lang), modifier = Modifier.weight(0.9f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                        Text(row.left.get(lang), modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.bodyMedium)
                                        Text(row.right.get(lang), modifier = Modifier.weight(1.1f), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
