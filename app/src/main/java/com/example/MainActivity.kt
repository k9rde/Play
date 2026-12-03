package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.UpdateOverlayModal
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BarraAlSalfahTheme
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassVisualConfig
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PureWhite
import com.example.viewmodel.GameViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_CATEGORIES = "categories"
private const val ROUTE_RULES = "rules"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        requestHighestRefreshRate()

        setContent {
            val viewModel: GameViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val players by viewModel.players.collectAsStateWithLifecycle()
            val categories by viewModel.allCategories.collectAsStateWithLifecycle()
            val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
            val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
            val activeRound by viewModel.activeRound.collectAsStateWithLifecycle()
            val updateState by viewModel.updateState.collectAsStateWithLifecycle()

            BarraAlSalfahTheme(
                glassConfig = GlassVisualConfig(
                    transparency = settings.glassTransparency,
                    blurIntensity = settings.blurIntensity,
                    smooth120Hz = settings.smooth120Hz,
                ),
                forceRtl = settings.forceRtl,
            ) {
                LiquidGlassBackground {
                    AnimatedContent(
                        targetState = activeRound != null,
                        transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(180))) },
                        label = "root_game_or_shell",
                    ) { inGame ->
                        val currentRound = activeRound
                        if (inGame && currentRound != null) {
                            GameplayScreen(
                                round = currentRound,
                                players = players,
                                hapticsEnabled = settings.hapticsEnabled,
                                onTogglePeek = viewModel::toggleRolePeek,
                                onConfirmRoleSeen = viewModel::confirmRoleSeenAndNext,
                                onToggleTimer = viewModel::toggleTimer,
                                onNextQuestionPair = viewModel::nextQuestionPair,
                                onRefreshQuestion = viewModel::refreshSuggestedQuestion,
                                onSubmitSecretAnswer = viewModel::submitSecretAnswer,
                                onAddStroke = viewModel::addDrawingStroke,
                                onUndoStroke = viewModel::undoLastPlayerStroke,
                                onStartDrawingTurn = viewModel::startDrawingTurnTimer,
                                onAdvanceDrawingTurn = viewModel::advanceDrawingTurn,
                                onGoToVoting = viewModel::goToVoting,
                                onCastVote = viewModel::castVote,
                                onProceedFromReveal = viewModel::proceedFromRevealToGuessOrSummary,
                                onSubmitOutsiderGuess = viewModel::submitOutsiderGuess,
                                onPlayAgain = { viewModel.startRound() },
                                onExitRound = viewModel::exitRound,
                            )
                        } else {
                            MainNavigationShell(
                                viewModel = viewModel,
                                onStartGame = { viewModel.startRound() },
                            )
                        }
                    }

                    UpdateOverlayModal(
                        state = updateState,
                        onStartDownload = viewModel::startInAppUpdateDownload,
                        onCancelDownload = viewModel::cancelUpdateDownload,
                        onInstallOrOpen = viewModel::installOrOpenUpdatePage,
                        onDismiss = viewModel::dismissUpdateModal,
                    )
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun requestHighestRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val displayModes = display?.supportedModes ?: return
            val bestMode = displayModes.maxByOrNull { it.refreshRate } ?: return
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
            }
        }
    }
}

private enum class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(ROUTE_HOME, "العب", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    CATEGORIES(ROUTE_CATEGORIES, "الأقسام", Icons.Rounded.Category, Icons.Outlined.Category),
    RULES(ROUTE_RULES, "القوانين", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    SETTINGS(ROUTE_SETTINGS, "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

@Composable
private fun MainNavigationShell(
    viewModel: GameViewModel,
    onStartGame: () -> Unit,
) {
    val navController = rememberNavController()
    var activeTab by rememberSaveable { mutableStateOf(NavTab.HOME) }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val players by viewModel.players.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()

    fun navigateTo(tab: NavTab) {
        activeTab = tab
        navController.navigate(tab.route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    players = players,
                    categories = categories,
                    selectedMode = selectedMode,
                    selectedCategoryId = selectedCategoryId,
                    settings = settings,
                    onSelectMode = viewModel::selectMode,
                    onSelectCategory = viewModel::selectCategory,
                    onAddPlayer = viewModel::addPlayer,
                    onRemovePlayer = viewModel::removePlayer,
                    onResetScores = viewModel::resetScores,
                    onStartGame = onStartGame,
                    onOpenCategoriesTab = { navigateTo(NavTab.CATEGORIES) },
                    onOpenUpdateModal = viewModel::openUpdateModalAndCheck,
                )
            }
            composable(ROUTE_CATEGORIES) {
                CategoriesScreen(
                    categories = categories,
                    selectedCategoryId = selectedCategoryId,
                    onSelectAndPlay = { catId ->
                        viewModel.selectCategory(catId)
                        viewModel.startRound(categoryId = catId)
                    },
                    onCreateCustomCategory = viewModel::saveCustomCategory,
                    onDeleteCustomCategory = viewModel::deleteCustomCategory,
                )
            }
            composable(ROUTE_RULES) {
                RulesScreen()
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onTransparencyChange = viewModel::updateGlassTransparency,
                    onBlurChange = viewModel::updateBlurIntensity,
                    onToggleSmooth120Hz = viewModel::setSmooth120Hz,
                    onToggleAutoUpdate = viewModel::setAutoCheckUpdates,
                    onSetDiscussionSeconds = viewModel::setDiscussionSeconds,
                    onSetDrawingSeconds = viewModel::setDrawingTurnSeconds,
                    onSetOutsiderCount = viewModel::setOutsiderCount,
                    onToggleChaosMode = viewModel::setChaosMode,
                    onToggleSoundEffects = viewModel::setSoundEffects,
                    onToggleHaptics = viewModel::setHapticsEnabled,
                    onToggleForceRtl = viewModel::setForceRtl,
                    onCheckUpdates = viewModel::openUpdateModalAndCheck,
                    onResetScores = viewModel::resetScores,
                    onClearAllData = viewModel::clearAllData,
                )
            }
        }

        // Floating Liquid Glass Bottom Bar respecting system navigation bar insets
        FloatingGlassBottomBar(
            activeTab = activeTab,
            onSelectTab = ::navigateTo,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun FloatingGlassBottomBar(
    activeTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassConfig.current
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MidnightOcean.copy(alpha = (glass.modalAlpha + 0.08f).coerceAtMost(0.92f)),
                        DeepNavy.copy(alpha = (glass.modalAlpha + 0.12f).coerceAtMost(0.94f)),
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        PureWhite.copy(alpha = glass.borderAlpha + 0.14f),
                        ElectricCyan.copy(alpha = 0.22f),
                    )
                ),
                shape = shape,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) ElectricCyan.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp)
                    .testTag("nav_tab_${tab.route}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                    tint = if (selected) ElectricCyan else MutedSlate,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PureWhite else MutedSlate,
                )
            }
        }
    }
}
