package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.BioPrefsState
import com.example.data.BioSeedAtlasAndLabs
import com.example.data.L
import com.example.data.LeaderboardEntry
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors

@Composable
fun ArenaVideosScreen(
    prefs: BioPrefsState,
    importedFriends: List<LeaderboardEntry>,
    lastChallengeCode: String,
    onImportChallenge: (String) -> Unit
) {
    val lang = prefs.language
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var codeInput by remember { mutableStateOf("") }
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tab,
            containerColor = Color.Transparent,
            contentColor = cs.primary,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(L(lang, "স্টাডি এরিনা", "Study Arena")) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(L(lang, "মাইক্রো-ভিডিও", "Story Vault")) })
        }

        if (tab == 0) {
            val board = (BioSeedAtlasAndLabs.sampleLeaderboard + importedFriends +
                LeaderboardEntry(
                    name = prefs.displayName.ifBlank { "You" },
                    xp = prefs.xpPoints,
                    streak = prefs.streakDays,
                    accuracy = 92,
                    isCurrentUser = true
                )).sortedByDescending { it.xp }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(L(lang, "শেয়ারযোগ্য কুইজ চ্যালেঞ্জ কোড", "Shareable Quiz Challenge Code"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        if (lastChallengeCode.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "BioBeans Biology Challenge Code:\n$lastChallengeCode")
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Challenge"))
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L(lang, "তোমার সর্বশেষ কোড শেয়ার করো", "Share Your Challenge Code"))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it },
                            label = { Text(L(lang, "বন্ধুর চ্যালেঞ্জ কোড পেস্ট করো", "Paste friend's code")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (codeInput.isNotBlank()) {
                                    onImportChallenge(codeInput)
                                    codeInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(L(lang, "স্কোর তুলনা করো", "Import & Compare"))
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(L(lang, "ব্যাজসমূহ (Badges)", "Badges"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BioSeedAtlasAndLabs.badges.forEach { badge ->
                                val unlocked = prefs.xpPoints >= badge.xpNeeded
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (unlocked) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = if (unlocked) extras.amber else cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                        Text("${badge.xpNeeded}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(L(lang, "লোকাল লিডারবোর্ড", "Local Leaderboard"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                items(board) { entry ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (entry.isCurrentUser) cs.primary else null,
                        contentPadding = 12.dp
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(
                                    text = if (entry.isCurrentUser) "⭐ ${entry.name} (${L(lang, "তুমি", "You")})" else entry.name,
                                    fontWeight = FontWeight.Bold,
                                    color = if (entry.isCurrentUser) cs.primary else cs.onSurface
                                )
                                Text("🔥 ${entry.streak}d • Accuracy ${entry.accuracy}%", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            }
                            BioBadgeChip("${entry.xp} XP", extras.amber)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(BioSeedAtlasAndLabs.videoStories, key = { it.id }) { story ->
                    var frameIdx by remember { mutableIntStateOf(0) }
                    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.cyan.copy(alpha = 0.35f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                BioBadgeChip("${L(lang, "অধ্যায়", "Ch")} ${story.chapterId} • ${story.duration}", extras.cyan)
                                Spacer(Modifier.height(4.dp))
                                Text(story.title.get(lang), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        val frame = story.storyboardFrames[frameIdx % story.storyboardFrames.size]
                        Surface(shape = RoundedCornerShape(12.dp), color = cs.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(frame.first.get(lang), fontWeight = FontWeight.Bold, color = cs.onSecondaryContainer)
                                Text(frame.second.get(lang), style = MaterialTheme.typography.bodyMedium, color = cs.onSecondaryContainer)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { frameIdx = (frameIdx + 1) % story.storyboardFrames.size },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(L(lang, "পরের স্লাইড (${(frameIdx % story.storyboardFrames.size) + 1}/${story.storyboardFrames.size})", "Next Frame"))
                            }
                            Button(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(story.externalUrl))) }
                                },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("YouTube")
                            }
                        }
                    }
                }
            }
        }
    }
}
