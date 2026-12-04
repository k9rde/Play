package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class GameMode(
    val titleAr: String,
    val titleEn: String,
    val shortTitleAr: String,
    val subtitleAr: String,
    val infoDetailsAr: String,
    val infoDetailsEn: String,
    val badgeAr: String,
) {
    CLASSIC(
        titleAr = "النمط الكلاسيكي",
        titleEn = "Classic",
        shortTitleAr = "كلاسيكي",
        subtitleAr = "أسئلة تحجيرية ذكية، نقاش حاد، وتصويت لكشف اللي برا السالفة!",
        infoDetailsAr = "جميع اللاعبين يعرفون السالفة ما عدا شخص واحد (أو أكثر). كل لاعب يسأل الثاني سؤال ذكي بدون ما يكشف الكلمة، ثم يصوتون لكشف المخادع!",
        infoDetailsEn = "Everyone knows the secret word except one (or more) outsider. Take turns asking clever questions without giving the word away, then vote out the outsider!",
        badgeAr = "الأشهر",
    ),
    ANSWERS(
        titleAr = "نمط الأجوبة السرية",
        titleEn = "Answers",
        shortTitleAr = "الأجوبة",
        subtitleAr = "كل لاعب يجاوب سراً على سؤال، وتظهر كل الأجوبة معاً للشك والتحليل!",
        infoDetailsAr = "اللاعبين داخل السالفة يجاوبون على سؤال يخص الكلمة السرية، واللي برا السالفة يجاوب على سؤال تمويهي مشابه. بعدين تنكشف كل الإجابات معاً للتحليل!",
        infoDetailsEn = "Insiders answer a question about the secret word, while the outsider gets a sneaky decoy prompt. Everyone's answers appear together to spark suspicion!",
        badgeAr = "ممتع",
    ),
    DRAWING(
        titleAr = "نمط الرسم الجماعي",
        titleEn = "Drawing",
        shortTitleAr = "الرسم",
        subtitleAr = "ارسموا السالفة خطوة بخطوة على لوحة واحدة، والمخادع يرسم على عماها!",
        infoDetailsAr = "ارسموا على لوحة مشتركة واحدة! اللي يعرفون السالفة يرسمون تلميحات ذكية، واللي برا السالفة يرسم أي شيء يموّه فيه نفسه بدون ما ينكشف!",
        infoDetailsEn = "Draw together on one shared canvas! Insiders sketch subtle hints while the outsider improvises blindly to blend in without getting caught!",
        badgeAr = "إبداعي",
    ),
}

enum class GamePhase {
    ROLE_REVEAL,
    CLASSIC_DISCUSSION,
    ANSWERS_INPUT,
    ANSWERS_BOARD,
    DRAWING_TURN,
    DRAWING_REVIEW,
    VOTING,
    REVEAL_OUTSIDER,
    OUTSIDER_GUESS,
    ROUND_SUMMARY,
}

enum class RoomStatus {
    LOBBY,
    ROLE_REVEAL,
    IN_GAME,
    BOARD_REVIEW,
    VOTING,
    REVEAL_OUTSIDER,
    OUTSIDER_GUESS,
    ROUND_SUMMARY,
    MATCH_OVER,
}

data class Player(
    val id: String,
    val name: String,
    val score: Int = 0,
    val colorIndex: Int = 0,
)

data class SalfahCategory(
    val id: String,
    val titleAr: String,
    val titleEn: String = titleAr,
    val descriptionAr: String,
    val descriptionEn: String = descriptionAr,
    val icon: ImageVector,
    val accentColor: Color,
    val words: List<String>,
    val wordsEn: List<String> = words,
    val questionStarters: List<String>,
    val questionStartersEn: List<String> = questionStarters,
    val insiderAnswerPrompt: String,
    val insiderAnswerPromptEn: String = insiderAnswerPrompt,
    val outsiderAnswerPrompt: String,
    val outsiderAnswerPromptEn: String = outsiderAnswerPrompt,
    val isCustom: Boolean = false,
)

data class CustomCategoryData(
    val id: String,
    val title: String,
    val words: List<String>,
)

data class DrawStroke(
    val points: List<Pair<Float, Float>>, // Normalized 0f..1f coordinates
    val colorArgb: Long,
    val strokeWidth: Float = 9f,
    val playerId: String,
    val strokeId: String = "",
    val playerName: String = "",
)

data class RoundScoreDelta(
    val playerId: String,
    val playerName: String,
    val delta: Int,
    val reason: String,
    val wasOutsider: Boolean,
)

data class ActiveRoundState(
    val mode: GameMode,
    val category: SalfahCategory,
    val secretWord: String,
    val outsiderIds: Set<String>,
    val isChaosAllOut: Boolean = false,
    val phase: GamePhase = GamePhase.ROLE_REVEAL,
    val currentRevealIndex: Int = 0,
    val isRolePeeked: Boolean = false,
    val currentAskerIndex: Int = 0,
    val currentTargetIndex: Int = 1,
    val suggestedQuestion: String = "",
    val timerRemainingSec: Int = 120,
    val isTimerRunning: Boolean = false,
    val currentAnswerPlayerIndex: Int = 0,
    val insiderPromptText: String = "",
    val outsiderPromptText: String = "",
    val playerAnswers: Map<String, String> = emptyMap(),
    val currentDrawerIndex: Int = 0,
    val strokes: List<DrawStroke> = emptyList(),
    val currentVoterIndex: Int = 0,
    val votes: Map<String, String> = emptyMap(),
    val mostVotedSuspectIds: List<String> = emptyList(),
    val guessOptions: List<String> = emptyList(),
    val outsiderGuessWord: String? = null,
    val scoreDeltas: List<RoundScoreDelta> = emptyList(),
)

data class OnlineRoom(
    val roomCode: String = "",
    val hostUid: String = "",
    val memberUids: List<String> = emptyList(),
    val mode: GameMode = GameMode.CLASSIC,
    val totalRounds: Int = 3,
    val currentRound: Int = 1,
    val selectedCategoryIds: List<String> = listOf("objects", "food", "animals", "adventure", "countries"),
    val multipleOutsiders: Boolean = false,
    val tvDisplayMode: Boolean = false,
    val chatEnabled: Boolean = true,
    val micEnabled: Boolean = true,
    val status: RoomStatus = RoomStatus.LOBBY,
    val currentCategoryId: String = "food",
    val questionText: String = "",
    val insiderPrompt: String = "",
    val outsiderPrompt: String = "",
    val currentTurnUid: String = "",
    val revealedSecretWord: String = "",
    val outsiderUids: List<String> = emptyList(),
    val guessOptions: List<String> = emptyList(),
    val outsiderGuess: String = "",
    val mostVotedUids: List<String> = emptyList(),
)

data class OnlinePlayer(
    val uid: String = "",
    val roomCode: String = "",
    val name: String = "",
    val score: Int = 0,
    val lastDelta: Int = 0,
    val lastReason: String = "",
    val colorIndex: Int = 0,
    val isReady: Boolean = false,
    val answer: String = "",
    val voteTargetUid: String = "",
)

data class OnlineSecretRole(
    val playerUid: String = "",
    val roomCode: String = "",
    val isOutsider: Boolean = false,
    val categoryTitle: String = "",
    val secretWord: String = "",
    val promptText: String = "",
    val roundNumber: Int = 1,
)

data class RoomChatMessage(
    val messageId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val createdAtMs: Long = 0L,
)

data class OnlineStroke(
    val strokeId: String = "",
    val playerUid: String = "",
    val playerName: String = "",
    val colorArgb: Long = 0xFF38BDF8L,
    val points: List<Pair<Float, Float>> = emptyList(),
    val roundNumber: Int = 1,
)

data class OnlineVoiceClip(
    val clipId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val audioB64: String = "",
    val sampleRate: Int = 16000,
    val durationMs: Int = 0,
    val createdAtMs: Long = 0L,
)

data class UserProfile(
    val userId: String = "",
    val displayName: String = "عبدالكريم",
    val lastRoomCode: String = "",
    val soundEnabled: Boolean = true,
    val languageCode: String = "ar",
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val exception: Throwable? = null) : UiState<Nothing>
}

data class AppSettings(
    val glassTransparency: Float = 0.55f,
    val blurIntensity: Float = 0.75f,
    val smooth120Hz: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val discussionSeconds: Int = 120,
    val drawingTurnSeconds: Int = 15,
    val outsiderCount: Int = 1, // 0 = auto based on players
    val chaosMode: Boolean = false,
    val soundEffects: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val forceRtl: Boolean = true,
    val nickname: String = "عبدالكريم",
    val languageCode: String = "ar",
    val lastRoomCode: String = "",
)

enum class UpdateStatus {
    HIDDEN,
    CHECKING,
    AVAILABLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    UP_TO_DATE,
    ERROR,
}

data class UpdateUiState(
    val status: UpdateStatus = UpdateStatus.HIDDEN,
    val installedVersion: String = "v1.0.0",
    val targetVersion: String = "v1.0.0",
    val targetVersionCode: Int = 1,
    val releaseDate: String = "2026-12-03",
    val totalSizeMb: Float = 49.1f,
    val downloadedMb: Float = 0f,
    val progress: Float = 0f,
    val downloadUrl: String = "https://k9rde.github.io/Play/barra-alsalfah.apk",
    val pageUrl: String = "https://k9rde.github.io/Play/?v=1.0.0",
    val changelog: List<String> = listOf(
        "أوضاع لعب أونلاين متعددة الجولات مع رمز غرفة ومشاركة QR.",
        "دردشة نصية حية، وضع الشاشة TV، واختيار متعدد للباقات.",
        "واجهة Liquid Glass كاملة بسلاسة 120Hz وتحكم بالشفافية.",
        "فحص وتنزيل التحديثات الجديدة مباشرة من داخل التطبيق.",
    ),
    val errorMessage: String? = null,
    val downloadedApkPath: String? = null,
)
