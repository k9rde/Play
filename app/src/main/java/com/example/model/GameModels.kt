package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class GameMode(
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
) {
    CLASSIC(
        titleAr = "النمط الكلاسيكي",
        subtitleAr = "أسئلة تحجيرية ذكية، نقاش حاد، وتصويت لكشف اللي برا السالفة!",
        badgeAr = "الأشهر",
    ),
    ANSWERS(
        titleAr = "نمط الأجوبة السرية",
        subtitleAr = "كل لاعب يجاوب سراً على سؤال، وتظهر كل الأجوبة معاً للشك والتحليل!",
        badgeAr = "ممتع",
    ),
    DRAWING(
        titleAr = "نمط الرسم الجماعي",
        subtitleAr = "ارسموا السالفة خطوة بخطوة على لوحة واحدة، والمخادع يرسم على عماها!",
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

data class Player(
    val id: String,
    val name: String,
    val score: Int = 0,
    val colorIndex: Int = 0,
)

data class SalfahCategory(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val icon: ImageVector,
    val accentColor: Color,
    val words: List<String>,
    val questionStarters: List<String>,
    val insiderAnswerPrompt: String,
    val outsiderAnswerPrompt: String,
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
    // Classic discussion
    val currentAskerIndex: Int = 0,
    val currentTargetIndex: Int = 1,
    val suggestedQuestion: String = "",
    val timerRemainingSec: Int = 120,
    val isTimerRunning: Boolean = false,
    // Answers mode
    val currentAnswerPlayerIndex: Int = 0,
    val insiderPromptText: String = "",
    val outsiderPromptText: String = "",
    val playerAnswers: Map<String, String> = emptyMap(),
    // Drawing mode
    val currentDrawerIndex: Int = 0,
    val strokes: List<DrawStroke> = emptyList(),
    // Voting
    val currentVoterIndex: Int = 0,
    val votes: Map<String, String> = emptyMap(), // voterId -> suspectId
    // Final guess & results
    val mostVotedSuspectIds: List<String> = emptyList(),
    val guessOptions: List<String> = emptyList(),
    val outsiderGuessWord: String? = null,
    val scoreDeltas: List<RoundScoreDelta> = emptyList(),
)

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
    val targetVersion: String = "v1.0.1",
    val releaseDate: String = "2026-12-03",
    val totalSizeMb: Float = 49.1f,
    val downloadedMb: Float = 0f,
    val progress: Float = 0f,
    val downloadUrl: String = "https://k9rde.github.io/barra-alsalfah/barra-alsalfah.apk",
    val pageUrl: String = "https://k9rde.github.io/barra-alsalfah/?v=1.0.1",
    val changelog: List<String> = listOf(
        "تحسين أداء الواجهات الزجاجية لتعمل بسلاسة 120Hz بدون أي تقطيع.",
        "إضافة حزم سوالف جديدة في أقسام الأنمي والقيمرز والأكلات الشعبية.",
        "تطوير نمط الأجوبة السرية ونمط الرسم الجماعي بأدوات أسرع.",
        "إصلاحات عامة وتحسين استهلاك البطارية والذاكرة.",
    ),
    val errorMessage: String? = null,
    val downloadedApkPath: String? = null,
)
