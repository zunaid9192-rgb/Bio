package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLang
import com.example.data.BioSeedAtlasAndLabs
import com.example.data.BioSeedChapters
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "BeanAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class BeanAiService {
    private val bioSystemInstruction: Content = content("system") {
        text(
            "You are BeanAI, a friendly, expert Biology tutor specifically tuned for SSC Class 9-10 " +
                "Bangladesh Biology curriculum. Explain clearly in the student's chosen language " +
                "(Bengali by default, or English when requested). Use bullet points, real-life examples, " +
                "memory mnemonics, and likely board-exam MCQ/CQ tips. Keep answers accurate, concise, and encouraging."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = bioSystemInstruction
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        prompt: String,
        history: List<Content>,
        lang: AppLang,
        onChunk: (String) -> Unit
    ): String {
        val langDirective = if (lang == AppLang.BN) {
            "উত্তর বাংলায় দাও (প্রয়োজনে বৈজ্ঞানিক টার্ম ইংরেজিতে ব্র্যাকেটে দাও)।"
        } else {
            "Answer clearly in English (include Bangla terms in parentheses if helpful)."
        }
        val composed = "$langDirective\n\n$prompt"
        return runWithFallback { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(composed).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamImageDoubt(
        prompt: String,
        bitmap: Bitmap,
        lang: AppLang,
        onChunk: (String) -> Unit
    ): String {
        val langDirective = if (lang == AppLang.BN) {
            "এই ছবিটি (হাতে লেখা নোট, ডায়াগ্রাম বা MCQ) বিশ্লেষণ করে ধাপে ধাপে বাংলায় সমাধান দাও।"
        } else {
            "Analyze this biology note, diagram, or MCQ photo and solve it step-by-step in English."
        }
        val inputContent = content {
            image(bitmap)
            text("$langDirective\n$prompt")
        }
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun explainParagraph(
        paragraph: String,
        chapterTitle: String,
        lang: AppLang,
        onChunk: (String) -> Unit
    ): String {
        val prompt = if (lang == AppLang.BN) {
            "অধ্যায়: $chapterTitle\nনিচের অনুচ্ছেদটি পড়ে ৪টি অংশে বাংলায় ব্যাখ্যা দাও:\n" +
                "১) সহজ সারাংশ\n২) বাস্তব জীবনের উদাহরণ\n৩) মনে রাখার কৌশল (Mnemonic)\n৪) ২টি সম্ভাব্য বোর্ড MCQ প্রশ্ন ও উত্তর।\n\nঅনুচ্ছেদ:\n$paragraph"
        } else {
            "Chapter: $chapterTitle\nExplain this paragraph in 4 short sections:\n" +
                "1) Simple Summary\n2) Real-life Example\n3) Memory Mnemonic\n4) 2 Likely SSC Board MCQ Questions with answers.\n\nParagraph:\n$paragraph"
        }
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    /**
     * Explicit offline rule-based glossary & study helper invoked when the user clicks
     * "Offline Helper" or has no connectivity. Never masks live AI failures.
     */
    fun buildOfflineStudyHelp(query: String, lang: AppLang): String {
        val q = query.lowercase().trim()
        val matchedTerm = BioSeedChapters.chapters
            .flatMap { it.keyTerms }
            .firstOrNull { (term, def) ->
                term.bn.lowercase().contains(q) ||
                    term.en.lowercase().contains(q) ||
                    def.bn.lowercase().contains(q) ||
                    def.en.lowercase().contains(q)
            }

        if (matchedTerm != null && q.length >= 2) {
            return if (lang == AppLang.BN) {
                "অফলাইন গ্লসারি ফলাফল:\n\n• ${matchedTerm.first.bn} (${matchedTerm.first.en})\n${matchedTerm.second.bn}\n\nটিপস: আরও গভীর ব্যাখ্যা পেতে অনলাইনে BeanAI চালু করো।"
            } else {
                "Offline Glossary Match:\n\n• ${matchedTerm.first.en} (${matchedTerm.first.bn})\n${matchedTerm.second.en}\n\nTip: Use BeanAI online for custom step-by-step tutoring."
            }
        }

        val matchedChapter = BioSeedChapters.chapters.firstOrNull {
            it.title.bn.lowercase().contains(q) ||
                it.title.en.lowercase().contains(q) ||
                it.summary.bn.lowercase().contains(q) ||
                it.summary.en.lowercase().contains(q)
        }
        if (matchedChapter != null && q.length >= 2) {
            val tip = matchedChapter.sections.firstOrNull()?.examTip?.get(lang).orEmpty()
            return if (lang == AppLang.BN) {
                "অফলাইন অধ্যায় সারাংশ (${matchedChapter.numberLabel.bn}: ${matchedChapter.title.bn}):\n\n${matchedChapter.summary.bn}\n\nপরীক্ষার টিপস: $tip"
            } else {
                "Offline Chapter Summary (${matchedChapter.numberLabel.en}: ${matchedChapter.title.en}):\n\n${matchedChapter.summary.en}\n\nExam Tip: $tip"
            }
        }

        val sampleComp = BioSeedAtlasAndLabs.comparisons.first()
        return if (lang == AppLang.BN) {
            "অফলাইন স্টাডি হেল্পার:\n\"$query\" বিষয়ে সরাসরি গ্লসারি মিল পাওয়া যায়নি। চেষ্টা করো: মাইটোকন্ড্রিয়া, ক্লোরোপ্লাস্ট, DNA, নেফ্রন, মাইটোসিস, সালোকসংশ্লেষণ, এনজাইম।\n\nদ্রুত রিভিশন: ${sampleComp.title.bn} — স্মৃতি ইঞ্জিন ট্যাবে গিয়ে তুলনা কার্ড দেখো!"
        } else {
            "Offline Study Helper:\nNo direct glossary match for \"$query\". Try keywords: Mitochondria, Chloroplast, DNA, Nephron, Mitosis, Photosynthesis, Enzyme.\n\nQuick tip: Review ${sampleComp.title.en} inside the Memory Engine tab."
        }
    }
}
