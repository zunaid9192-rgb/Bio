package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.BioChapter
import com.example.data.BioNoteEntity
import com.example.data.BioSeedChapters
import com.example.data.L
import com.example.data.VaultBookEntity
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookHubScreen(
    lang: AppLang,
    bookmarkedChapters: Set<Int>,
    notes: List<BioNoteEntity>,
    vaultBooks: List<VaultBookEntity>,
    readerAiText: String,
    readerAiLoading: Boolean,
    onToggleBookmark: (Int) -> Unit,
    onSaveNote: (Int, String, String, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onImportBook: (Uri, String) -> Unit,
    onDeleteVaultBook: (VaultBookEntity) -> Unit,
    onExplainParagraph: (String, String) -> Unit,
    onOfflineExplain: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var openedChapterId by rememberSaveable { mutableStateOf<Int?>(null) }
    var noteDialogParagraph by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var aiSheetParagraph by remember { mutableStateOf<Pair<String, String>?>(null) }
    var newNoteTitle by remember { mutableStateOf("") }
    var newNoteBody by remember { mutableStateOf("") }
    var bookTitleFilter by remember { mutableStateOf("") }

    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var fileName = "Biology_Book.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) fileName = c.getString(idx)
            }
            onImportBook(uri, fileName)
        }
    }

    val openedChapter = openedChapterId?.let { id -> BioSeedChapters.chapters.firstOrNull { it.id == id } }

    if (openedChapter != null) {
        ChapterReaderView(
            chapter = openedChapter,
            lang = lang,
            isBookmarked = bookmarkedChapters.contains(openedChapter.id),
            onBack = { openedChapterId = null },
            onToggleBookmark = { onToggleBookmark(openedChapter.id) },
            onAskAi = { para ->
                aiSheetParagraph = openedChapter.title.get(lang) to para
                onExplainParagraph(para, openedChapter.title.get(lang))
            },
            onHighlightSave = { para ->
                newNoteTitle = openedChapter.title.get(lang)
                newNoteBody = ""
                noteDialogParagraph = openedChapter.id to para
            }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = cs.primary,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(L(lang, "বই (১৪ অধ্যায়)", "Chapters (14)"), maxLines = 1) },
                    modifier = Modifier.testTag("book_tab_chapters")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(L(lang, "PDF ভল্ট", "PDF Vault"), maxLines = 1) },
                    modifier = Modifier.testTag("book_tab_vault")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(L(lang, "নোট (${notes.size})", "Notes (${notes.size})"), maxLines = 1) },
                    modifier = Modifier.testTag("book_tab_notes")
                )
            }

            when (selectedTab) {
                0 -> {
                    val filtered = BioSeedChapters.chapters.filter { ch ->
                        val q = searchQuery.trim().lowercase()
                        q.isBlank() ||
                            ch.title.bn.lowercase().contains(q) ||
                            ch.title.en.lowercase().contains(q) ||
                            ch.summary.bn.lowercase().contains(q) ||
                            ch.summary.en.lowercase().contains(q)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                placeholder = { Text(L(lang, "অধ্যায় বা টপিক খুঁজো...", "Search chapters or topics...")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("book_search_input"),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        items(filtered, key = { it.id }) { chapter ->
                            val isBm = bookmarkedChapters.contains(chapter.id)
                            GlassCard(
                                modifier = Modifier.fillMaxWidth().testTag("chapter_card_${chapter.id}"),
                                onClick = { openedChapterId = chapter.id }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            BioBadgeChip(chapter.numberLabel.get(lang), cs.primary)
                                            BioBadgeChip(
                                                "${chapter.estimatedMinutes}m",
                                                when (chapter.difficulty) {
                                                    "Hard" -> extras.crimson
                                                    "Medium" -> extras.amber
                                                    else -> extras.cyan
                                                }
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = chapter.title.get(lang),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = cs.onSurface
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = chapter.summary.get(lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(chapter.id) },
                                        modifier = Modifier.testTag("bookmark_ch_${chapter.id}")
                                    ) {
                                        Icon(
                                            if (isBm) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark chapter",
                                            tint = if (isBm) extras.amber else cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = cs.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = L(lang, "লোকাল অফলাইন বুক ভল্ট (PDF / EPUB)", "Local Offline Book Vault (PDF / EPUB)"),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = cs.onSurface
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = L(
                                        lang,
                                        "তোমার NCTB জীববিজ্ঞান PDF বা EPUB ফাইল এখানে যুক্ত করো। এটি ডিভাইসের ভেতরে অফলাইনে সংরক্ষিত থাকবে।",
                                        "Import your PDF/EPUB textbook via the Android document picker. Stored locally offline with zero storage permissions."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        pdfLauncher.launch(arrayOf("application/pdf", "application/epub+zip"))
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("import_pdf_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(L(lang, "PDF / EPUB বই যুক্ত করো", "Add PDF / EPUB Book"))
                                }
                            }
                        }

                        if (vaultBooks.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = L(
                                            lang,
                                            "এখনো কোনো ফাইল যুক্ত করা হয়নি। উপরের বাটনে ক্লিক করে তোমার বই যুক্ত করো!",
                                            "No offline books imported yet. Tap the button above to add a PDF or EPUB."
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(vaultBooks, key = { it.id }) { book ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = extras.cyan, modifier = Modifier.size(28.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(book.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            val kb = (book.sizeBytes / 1024L).coerceAtLeast(1)
                                            Text("${book.fileType} • ${kb} KB • Offline", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeleteVaultBook(book) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete book", tint = extras.crimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedButton(
                                onClick = {
                                    newNoteTitle = ""
                                    newNoteBody = ""
                                    noteDialogParagraph = 1 to ""
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_note_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(L(lang, "নতুন জীববিজ্ঞান নোট লিখো", "Write New Biology Note"))
                            }
                        }
                        if (notes.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        L(lang, "কোনো সংরক্ষিত নোট নেই। অধ্যায় পড়ার সময় যেকোনো প্যারাগ্রাফ হাইলাইট করে নোট রাখো।", "No saved notes yet. Highlight any paragraph while reading to save notes offline."),
                                        color = cs.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        } else {
                            items(notes, key = { it.id }) { note ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            BioBadgeChip(L(lang, "অধ্যায় ${note.chapterId}", "Ch ${note.chapterId}"), cs.primary)
                                            Spacer(Modifier.height(6.dp))
                                            Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.onSurface)
                                            if (note.highlightText.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = extras.amber.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = "\"${note.highlightText.take(160)}\"",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = extras.amber,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                            if (note.content.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(note.content, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                                            }
                                        }
                                        IconButton(onClick = { onDeleteNote(note.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = extras.crimson)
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

    // Save Note Bottom Sheet
    if (noteDialogParagraph != null) {
        val (chId, highlight) = noteDialogParagraph!!
        ModalBottomSheet(
            onDismissRequest = { noteDialogParagraph = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(L(lang, "হাইলাইট ও নোট সংরক্ষণ", "Save Highlight & Note"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (highlight.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(10.dp), color = extras.amber.copy(alpha = 0.14f)) {
                        Text(highlight.take(200), modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium, color = extras.amber)
                    }
                }
                OutlinedTextField(
                    value = newNoteTitle,
                    onValueChange = { newNoteTitle = it },
                    label = { Text(L(lang, "নোটের শিরোনাম", "Title")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newNoteBody,
                    onValueChange = { newNoteBody = it },
                    label = { Text(L(lang, "তোমার নোট / মনে রাখার কৌশল", "Your note / mnemonic")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveNote(chId, newNoteTitle, newNoteBody, highlight)
                        noteDialogParagraph = null
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(L(lang, "অফলাইনে সংরক্ষণ করো", "Save Note Offline"))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // AI Side-by-Side Reader Sheet
    if (aiSheetParagraph != null) {
        val (chTitle, para) = aiSheetParagraph!!
        ModalBottomSheet(
            onDismissRequest = { aiSheetParagraph = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = cs.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L(lang, "BeanAI সাইড-বাই-সাইড রিডার", "BeanAI Side-by-Side Reader"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(chTitle, style = MaterialTheme.typography.labelLarge, color = cs.primary)
                if (readerAiLoading && readerAiText.isBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(L(lang, "BeanAI সারাংশ ও উদাহরণ তৈরি করছে...", "Generating summary, example & MCQs..."))
                    }
                } else {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(readerAiText.ifBlank { L(lang, "ব্যাখ্যা পাওয়া যায়নি।", "No explanation yet.") }, style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onOfflineExplain(para) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(L(lang, "অফলাইন হেল্প", "Offline Help"))
                    }
                    Button(
                        onClick = { onExplainParagraph(para, chTitle) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(L(lang, "আবার ব্যাখ্যা", "Regenerate"))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChapterReaderView(
    chapter: BioChapter,
    lang: AppLang,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAskAi: (String) -> Unit,
    onHighlightSave: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(chapter.numberLabel.get(lang), style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    Text(chapter.title.get(lang), style = MaterialTheme.typography.headlineMedium, color = cs.onBackground)
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) extras.amber else cs.onSurfaceVariant
                    )
                }
            }
        }

        items(chapter.sections) { sec ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(sec.heading.get(lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = cs.primary)
                Spacer(Modifier.height(8.dp))
                Text(sec.body.get(lang), style = MaterialTheme.typography.bodyLarge, color = cs.onSurface)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extras.amber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, extras.amber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${L(lang, "পরীক্ষার টিপস:", "Exam Tip:")} ${sec.examTip.get(lang)}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = extras.amber,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onAskAi(sec.body.get(lang)) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("reader_ai_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L(lang, "AI ব্যাখ্যা", "AI Explain"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onHighlightSave(sec.body.get(lang)) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L(lang, "নোট রাখো", "Save Note"), maxLines = 1)
                    }
                }
            }
        }

        if (chapter.keyTerms.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(L(lang, "গুরুত্বপূর্ণ পরিভাষা (Glossary)", "Key Glossary Terms"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.secondary)
                    Spacer(Modifier.height(8.dp))
                    chapter.keyTerms.forEach { (term, def) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("• ${term.get(lang)}", fontWeight = FontWeight.Bold, color = cs.onSurface)
                            Text(def.get(lang), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
