package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.ChatMessage
import com.example.data.L
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors

@Composable
fun BeanAiScreen(
    lang: AppLang,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    onSendPrompt: (String, Bitmap?) -> Unit,
    onOfflineHelp: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    attachedBitmap = BitmapFactory.decodeStream(stream)
                }
            }
        }
    }

    val quickPrompts = listOf(
        L(lang, "৫টি বোর্ড MCQ তৈরি করো", "Generate 5 SSC MCQs"),
        L(lang, "মাইটোসিস সহজে বোঝাও", "Explain Mitosis simply"),
        L(lang, "সালোকসংশ্লেষণ Mnemonic", "Photosynthesis mnemonic"),
        L(lang, "নেফ্রন সৃজনশীল গাইড", "Nephron CQ outline")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("BeanAI Bio-Tutor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(L(lang, "Gemini AI + ছবি সলভার + অফলাইন হেল্পার", "Gemini AI + Photo Doubt Solver + Offline Helper"), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClearChat) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Chat", tint = cs.onSurfaceVariant)
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            L(lang, "হ্যালো! আমি BeanAI 🧬", "Hello! I'm BeanAI 🧬"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = cs.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            L(
                                lang,
                                "নবম-দশম শ্রেণীর জীববিজ্ঞানের যেকোনো প্রশ্ন, হাতে লেখা নোটের ছবি বা ডায়াগ্রাম আপলোড করে ধাপে ধাপে সমাধান নাও!",
                                "Ask any Class 9–10 Biology question, upload a photo of handwritten notes/diagrams, or generate unlimited MCQs!"
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = cs.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BioBadgeChip("Firebase AI Logic", cs.primary)
                            BioBadgeChip(L(lang, "অফলাইন ফলব্যাক প্রস্তুত", "Offline Fallback"), extras.amber)
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            color = when {
                                msg.isError -> extras.crimson.copy(alpha = 0.16f)
                                isUser -> cs.primaryContainer
                                else -> extras.glassSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    msg.isError -> extras.crimson.copy(alpha = 0.5f)
                                    isUser -> cs.primary.copy(alpha = 0.4f)
                                    else -> extras.glassBorder
                                }
                            ),
                            modifier = Modifier.fillMaxWidth(if (isUser) 0.82f else 0.94f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (msg.hasImage) {
                                    BioBadgeChip(L(lang, "📷 সংযুক্ত ছবি", "📷 Attached Image"), extras.cyan)
                                    Spacer(Modifier.height(4.dp))
                                }
                                if (msg.isOfflineFallback) {
                                    BioBadgeChip(L(lang, "অফলাইন গ্লসারি", "Offline Glossary"), extras.amber)
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (msg.isError) extras.crimson else cs.onSurface
                                )
                                if (msg.isError) {
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { onOfflineHelp(inputText.ifBlank { "মাইটোকন্ড্রিয়া" }) },
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Text(L(lang, "অফলাইন হেল্পার চালাও", "Try Offline Helper"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(L(lang, "BeanAI ভাবছে...", "BeanAI is writing..."), color = cs.primary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick prompt strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { onOfflineHelp(inputText.ifBlank { "মাইটোকন্ড্রিয়া" }) },
                leadingIcon = { Icon(Icons.Filled.OfflineBolt, contentDescription = null, modifier = Modifier.size(16.dp), tint = extras.amber) },
                label = { Text(L(lang, "অফলাইন গ্লসারি", "Offline Lookup")) }
            )
            quickPrompts.forEach { p ->
                AssistChip(
                    onClick = { onSendPrompt(p, null) },
                    label = { Text(p, maxLines = 1) }
                )
            }
        }

        // Attached photo indicator
        if (attachedBitmap != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extras.cyan.copy(alpha = 0.16f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L(lang, "📷 ডায়াগ্রাম/নোটের ছবি সংযুক্ত হয়েছে", "📷 Image attached for solving"), style = MaterialTheme.typography.labelSmall, color = extras.cyan)
                    IconButton(onClick = { attachedBitmap = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove image", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Composer bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.testTag("ai_photo_btn")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Pick biology photo", tint = extras.cyan)
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(L(lang, "প্রশ্ন লিখো...", "Ask BeanAI...")) },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).testTag("ai_input_field")
            )
            IconButton(
                onClick = {
                    val text = inputText
                    val img = attachedBitmap
                    inputText = ""
                    attachedBitmap = null
                    onSendPrompt(text, img)
                },
                enabled = !isLoading,
                modifier = Modifier.testTag("ai_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = cs.primary)
            }
        }
    }
}
