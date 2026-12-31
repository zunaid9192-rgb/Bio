package com.example.data

data class UserSession(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val isGuest: Boolean = false
)

data class ChapterSection(
    val heading: BiText,
    val body: BiText,
    val examTip: BiText
)

data class BioChapter(
    val id: Int,
    val numberLabel: BiText,
    val title: BiText,
    val summary: BiText,
    val difficulty: String,
    val estimatedMinutes: Int,
    val sections: List<ChapterSection>,
    val keyTerms: List<Pair<BiText, BiText>>
)

data class AnatomyPart(
    val id: String,
    val name: BiText,
    val function: BiText,
    val examFact: BiText,
    val colorHex: Long,
    val layerIndex: Int,
    val relX: Float,
    val relY: Float,
    val relZ: Float,
    val radius: Float
)

data class AnatomyModel3D(
    val id: String,
    val title: BiText,
    val subtitle: BiText,
    val chapterId: Int,
    val parts: List<AnatomyPart>
)

data class McqQuestion(
    val id: String,
    val chapterId: Int,
    val question: BiText,
    val options: List<BiText>,
    val correctIndex: Int,
    val explanation: BiText
)

data class CqQuestion(
    val id: String,
    val chapterId: Int,
    val stem: BiText,
    val ka: Pair<BiText, BiText>,
    val kha: Pair<BiText, BiText>,
    val ga: Pair<BiText, BiText>,
    val gha: Pair<BiText, BiText>,
    val rubricPoints: List<BiText>
)

data class VivaQuestion(
    val id: String,
    val chapterId: Int,
    val prompt: BiText,
    val idealAnswer: BiText,
    val keywords: List<String>
)

data class ComparisonRow(
    val aspect: BiText,
    val left: BiText,
    val right: BiText
)

data class ComparisonCard(
    val id: String,
    val title: BiText,
    val leftTitle: BiText,
    val rightTitle: BiText,
    val rows: List<ComparisonRow>
)

data class DiagramDrillItem(
    val id: String,
    val modelId: String,
    val title: BiText,
    val labels: List<Pair<String, BiText>> // partId -> expected label
)

data class VideoStoryCard(
    val id: String,
    val chapterId: Int,
    val title: BiText,
    val duration: String,
    val externalUrl: String,
    val storyboardFrames: List<Pair<BiText, BiText>>
)

data class BadgeItem(
    val id: String,
    val title: BiText,
    val requirement: BiText,
    val xpNeeded: Int
)

data class LeaderboardEntry(
    val name: String,
    val xp: Int,
    val streak: Int,
    val accuracy: Int,
    val isCurrentUser: Boolean = false
)

data class ChatMessage(
    val id: String,
    val role: String, // "user" or "model"
    val text: String,
    val hasImage: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AppScreen {
    DASHBOARD,
    BOOK_HUB,
    ATLAS_3D,
    WET_LAB,
    MEMORY,
    BEAN_AI,
    EXAM_WAR_ROOM,
    COMMAND_CENTER,
    ARENA_VIDEOS,
    SETTINGS_PROFILE
}
