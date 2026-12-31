package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLang
import com.example.data.AppScreen
import com.example.data.BioPrefsState
import com.example.data.L
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.components.MandatoryCreditBanner
import com.example.ui.components.RadialGoalRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalBioColors
import java.io.File

private data class ModuleTile(
    val screen: AppScreen,
    val titleBn: String,
    val titleEn: String,
    val subBn: String,
    val subEn: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun DashboardScreen(
    prefs: BioPrefsState,
    debtCount: Int,
    notesCount: Int,
    weakTopicsCount: Int,
    onNavigate: (AppScreen) -> Unit
) {
    val lang = prefs.language
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current
    val goalMinutes = prefs.dailyGoalHours * 60
    val goalProgress = (prefs.studiedMinutesToday.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_biobeans_hero_1798734275747) else null

    val modules = listOf(
        ModuleTile(AppScreen.BOOK_HUB, "স্মার্ট বুক হাব", "Smart Book Hub", "১৪ অধ্যায় + PDF ভল্ট + AI রিডার", "14 Chapters + PDF Vault + AI", Icons.AutoMirrored.Filled.MenuBook, cs.primary),
        ModuleTile(AppScreen.ATLAS_3D, "3D অ্যাটলাস স্টুডিও", "3D Atlas Studio", "৯টি ইন্টারঅ্যাক্টিভ 3D মডেল", "9 Interactive 3D Models", Icons.Filled.ViewInAr, extras.cyan),
        ModuleTile(AppScreen.WET_LAB, "ভার্চুয়াল ওয়েট-ল্যাব", "Virtual Wet-Lab", "৫টি লাইভ পরীক্ষা ও মাইক্রোস্কোপ", "5 Live Labs & Microscope", Icons.Filled.Science, extras.amber),
        ModuleTile(AppScreen.MEMORY, "মেন্টাল ম্যাটার", "Memory Engine", "SRS, ড্রিল ও Concept Debt", "SRS, Drills & Debt Vault", Icons.Filled.Psychology, extras.violet),
        ModuleTile(AppScreen.BEAN_AI, "BeanAI টিউটর", "BeanAI Tutor", "চ্যাট ও ক্যামেরা ডাউট সলভার", "Chat & Photo Doubt Solver", Icons.Filled.AutoAwesome, cs.primary),
        ModuleTile(AppScreen.EXAM_WAR_ROOM, "এক্সাম ওয়ার-রুম", "Exam War-Room", "MCQ, সৃজনশীল (CQ) ও ভাইভা", "MCQ, CQ & Voice Viva", Icons.Filled.Quiz, extras.crimson),
        ModuleTile(AppScreen.COMMAND_CENTER, "স্টাডি কমান্ড", "Command Center", "রুটিন, পোমোডোরো ও সাউন্ড", "Routine, Pomodoro & Audio", Icons.Filled.Schedule, extras.cyan),
        ModuleTile(AppScreen.ARENA_VIDEOS, "এরিনা ও স্টোরি ভল্ট", "Arena & Videos", "চ্যালেঞ্জ কোড ও মাইক্রো-ভিডিও", "Challenges & Micro-Videos", Icons.Filled.SmartDisplay, extras.amber),
        ModuleTile(AppScreen.SETTINGS_PROFILE, "প্রোফাইল ও ব্যাকআপ", "Backup & Profile", "JSON ব্যাকআপ ও About", "JSON Export/Import & About", Icons.Filled.Settings, extras.violet)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcome Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_biobeans_hero_1798734275747,
                    contentDescription = "BioBeans Dashboard Hero",
                    placeholder = previewHero,
                    error = previewHero,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterStart
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD6031215), Color(0xCC031215), Color(0xE604171A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            val hasPhoto = prefs.profilePhotoPath.isNotBlank() && File(prefs.profilePhotoPath).exists()
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x3300E5A0))
                                    .border(1.5.dp, Color(0xFF00E5A0), CircleShape)
                                    .clickable { onNavigate(AppScreen.SETTINGS_PROFILE) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasPhoto) {
                                    AsyncImage(
                                        model = File(prefs.profilePhotoPath),
                                        contentDescription = "Profile Avatar",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Filled.Person, contentDescription = "Profile", tint = Color(0xFF00E5A0))
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = L(lang, "স্বাগতম,", "Welcome back,"),
                                    style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFF00E5A0))
                                )
                                Text(
                                    text = prefs.displayName.ifBlank { L(lang, "জীববিজ্ঞান অভিযাত্রী", "Bio Explorer") },
                                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${prefs.studentClass} • ${prefs.userId}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF9CD4CE)),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (prefs.isGuest) {
                            BioBadgeChip(
                                label = L(lang, "গেস্ট", "GUEST"),
                                color = extras.amber
                            )
                        } else {
                            BioBadgeChip(
                                label = L(lang, "ভেরিফায়েড", "PRO"),
                                color = Color(0xFF00E5A0)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BioBadgeChip(
                            label = "🔥 ${prefs.streakDays}d ${L(lang, "স্ট্রিক", "Streak")}",
                            color = Color(0xFFFFB84D)
                        )
                        BioBadgeChip(
                            label = "⚡ ${prefs.xpPoints} XP",
                            color = Color(0xFF00D4FF)
                        )
                        if (prefs.liteMode) {
                            BioBadgeChip(label = "LITE", color = Color(0xFF00E5A0))
                        }
                    }
                }
            }
        }

        // Mandatory Credit Banner
        item {
            MandatoryCreditBanner(compact = true)
        }

        // Progress + Daily Goal Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate(AppScreen.COMMAND_CENTER) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadialGoalRing(
                        progress = goalProgress,
                        centerTitle = "${(goalProgress * 100).toInt()}%",
                        centerSubtitle = "${prefs.studiedMinutesToday}/${goalMinutes}m",
                        size = 96.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = L(lang, "আজকের স্টাডি লক্ষ্য", "Today's Study Goal"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.onSurface
                        )
                        Text(
                            text = L(
                                lang,
                                "অধ্যায় সম্পন্ন: ${prefs.completedChapters.size}/14 • সমস্যা টপিক: $weakTopicsCount • ল্যাব: ${prefs.completedLabs.size}/5",
                                "Chapters: ${prefs.completedChapters.size}/14 • Weak Topics: $weakTopicsCount • Labs: ${prefs.completedLabs.size}/5"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniStat(Icons.Filled.LocalFireDepartment, "${prefs.streakDays}d", extras.amber)
                            MiniStat(Icons.Filled.EmojiEvents, "${prefs.xpPoints} XP", cs.primary)
                            MiniStat(Icons.Filled.Biotech, "${prefs.completedLabs.size}/5", extras.cyan)
                        }
                    }
                }
            }
        }

        // Concept Debt alert if any
        if (debtCount > 0) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("debt_alert_card"),
                    borderColor = extras.crimson.copy(alpha = 0.5f),
                    onClick = { onNavigate(AppScreen.MEMORY) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = extras.crimson.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = extras.crimson)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = L(lang, "Concept Debt ভল্টে $debtCount টি প্রশ্ন অপেক্ষমাণ!", "$debtCount Concept Debt items due!"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = extras.crimson
                            )
                            Text(
                                text = L(lang, "৬০ সেকেন্ডের রিকল চ্যালেঞ্জ দিয়ে পরিশোধ করো।", "Tap to clear them with a 60-second recall drill."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // All Modules Grid
        item {
            SectionHeader(
                title = L(lang, "BioBeans মডিউলসমূহ (১০টি পূর্ণাঙ্গ টুল)", "BioBeans Universe (All Modules)")
            )
        }

        val rows = modules.chunked(2)
        items(rows.size) { rowIdx ->
            val pair = rows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tile ->
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(126.dp)
                            .testTag("module_${tile.screen.name.lowercase()}"),
                        borderColor = tile.accent.copy(alpha = 0.30f),
                        contentPadding = 14.dp,
                        onClick = { onNavigate(tile.screen) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tile.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.titleEn,
                                tint = tile.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = L(lang, tile.titleBn, tile.titleEn),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = L(lang, tile.subBn, tile.subEn),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
