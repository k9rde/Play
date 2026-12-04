package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.model.UpdateStatus
import com.example.model.UpdateUiState
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.example.ui.theme.VioletAura

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpdateOverlayModal(
    state: UpdateUiState,
    isEn: Boolean,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetryCheck: () -> Unit,
    onInstallOrOpen: () -> Intent?,
    onDismiss: () -> Unit,
) {
    val visible = state.status != UpdateStatus.HIDDEN
    val context = LocalContext.current
    val glass = LocalGlassConfig.current
    val uiSound = LocalUiSound.current
    var needsInstallPermission by remember { mutableStateOf(false) }
    var autoTriggeredPath by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = visible) {
        if (state.status != UpdateStatus.DOWNLOADING) {
            onDismiss()
        }
    }

    fun canInstallPackages(ctx: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ctx.packageManager.canRequestPackageInstalls()
    }

    fun launchInstallerOrRequestPermission() {
        if (!canInstallPackages(context)) {
            needsInstallPermission = true
            return
        }
        needsInstallPermission = false
        val installIntent = onInstallOrOpen() ?: return
        runCatching { context.startActivity(installIntent) }
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (canInstallPackages(context)) {
            needsInstallPermission = false
            onInstallOrOpen()?.let { intent ->
                runCatching { context.startActivity(intent) }
            }
        }
    }

    LaunchedEffect(state.status, state.downloadedApkPath) {
        if (state.status == UpdateStatus.READY_TO_INSTALL &&
            state.downloadedApkPath != null &&
            autoTriggeredPath != state.downloadedApkPath
        ) {
            autoTriggeredPath = state.downloadedApkPath
            launchInstallerOrRequestPermission()
        } else if (state.status != UpdateStatus.READY_TO_INSTALL) {
            needsInstallPermission = false
            if (state.status == UpdateStatus.HIDDEN || state.status == UpdateStatus.DOWNLOADING) {
                autoTriggeredPath = null
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = state.progress,
        animationSpec = tween(durationMillis = 120),
        label = "update_progress_anim",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.95f, animationSpec = tween(180)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .padding(18.dp)
                .testTag("in_app_update_modal"),
            contentAlignment = Alignment.Center,
        ) {
            val modalShape = RoundedCornerShape(28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clip(modalShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MidnightOcean.copy(alpha = glass.modalAlpha),
                                DeepNavy.copy(alpha = (glass.modalAlpha + 0.08f).coerceAtMost(0.98f)),
                            )
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                PureWhite.copy(alpha = 0.34f),
                                ElectricCyan.copy(alpha = 0.3f),
                                PureWhite.copy(alpha = 0.1f),
                            )
                        ),
                        shape = modalShape,
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Card with App Icon, Status Text & Installed Version
                LiquidGlassCard(
                    elevated = true,
                    accentColor = ElectricCyan,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg_1796321724146),
                            contentDescription = "أيقونة برا السالفة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            val statusText = when (state.status) {
                                UpdateStatus.CHECKING -> if (isEn) "Checking for updates..." else "جاري التحقق من التحديثات..."
                                UpdateStatus.AVAILABLE -> if (isEn) "New update available!" else "يتوفر تحديث جديد للتطبيق!"
                                UpdateStatus.DOWNLOADING -> if (isEn) "Downloading update..." else "جاري تنزيل التحديث..."
                                UpdateStatus.READY_TO_INSTALL -> if (isEn) "Download complete — Installing..." else "اكتمل التنزيل — جاري التثبيت!"
                                UpdateStatus.UP_TO_DATE -> if (isEn) "App is up to date" else "تطبيقك على أحدث إصدار"
                                UpdateStatus.ERROR -> if (isEn) "Update failed" else "تعذر إتمام التحديث"
                                UpdateStatus.HIDDEN -> ""
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isEn) "Installed: ${state.installedVersion}" else "الإصدار المثبت حالياً: ${state.installedVersion}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectricCyan,
                            )
                        }
                        if (state.status != UpdateStatus.DOWNLOADING) {
                            IconButton(onClick = {
                                uiSound.play(UiSoundType.BACK)
                                onDismiss()
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isEn) "Close" else "إغلاق",
                                    tint = SoftIce,
                                )
                            }
                        }
                    }
                }

                // Metadata Chips Row (Release Date, Package Size MB, Version Transition)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiquidGlassChip(
                        text = state.releaseDate,
                        icon = Icons.Rounded.CalendarMonth,
                        color = VioletAura,
                    )
                    LiquidGlassChip(
                        text = "${state.totalSizeMb} MB",
                        icon = Icons.Rounded.Storage,
                        color = NeonTeal,
                    )
                    LiquidGlassChip(
                        text = "${state.installedVersion} ← ${state.targetVersion}",
                        icon = Icons.Rounded.NewReleases,
                        color = ElectricCyan,
                    )
                }

                // Live Progress Bar (0% to 100%)
                if (state.status == UpdateStatus.CHECKING) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(if (isEn) "Connecting to update server..." else "يتم الاتصال بخادم التحديثات...", color = SoftIce)
                    }
                } else if (state.status == UpdateStatus.ERROR && state.errorMessage != null) {
                    LiquidGlassCard(accentColor = RoseImposter, contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoseImposter,
                        )
                    }
                } else {
                    LiquidGlassCard(accentColor = NeonTeal, contentPadding = PaddingValues(14.dp)) {
                        val pct = (animatedProgress * 100).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = when (state.status) {
                                    UpdateStatus.DOWNLOADING -> if (isEn) "Downloading..." else "جاري التنزيل..."
                                    UpdateStatus.READY_TO_INSTALL -> if (isEn) "Ready to install" else "جاهز للتثبيت"
                                    UpdateStatus.UP_TO_DATE -> if (isEn) "Fully updated" else "الإصدار محدث بالكامل"
                                    else -> if (isEn) "Waiting to download" else "في انتظار بدء التنزيل"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftIce,
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (pct == 100) EmeraldSuccess else ElectricCyan,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = if (pct == 100) EmeraldSuccess else ElectricCyan,
                            trackColor = PureWhite.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isEn) {
                                "Downloaded ${state.downloadedMb} MB | Total: ${state.totalSizeMb} MB"
                            } else {
                                "تم تنزيل ${state.downloadedMb} MB | الحجم الكلي: ${state.totalSizeMb} MB"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                        )
                    }
                }

                // Changelog Section ("ما تم إضافته أو تحديثه")
                LiquidGlassCard(accentColor = VioletAura, contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = if (isEn) "What's New & Updated" else "ما تم إضافته أو تحديثه",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan,
                    )
                    Spacer(Modifier.height(8.dp))
                    state.changelog.forEach { bullet ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text("• ", color = NeonTeal, fontWeight = FontWeight.Bold)
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftIce,
                            )
                        }
                    }
                }

                // Action Control
                when (state.status) {
                    UpdateStatus.AVAILABLE -> {
                        LiquidGlassPrimaryButton(
                            text = if (isEn) "Download & Install (${state.totalSizeMb} MB)" else "تنزيل وتثبيت التحديث (${state.totalSizeMb} MB)",
                            icon = Icons.Rounded.CloudDownload,
                            onClick = onStartDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_update_download_button"),
                        )
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Later" else "لاحقاً",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    UpdateStatus.DOWNLOADING -> {
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Cancel Download" else "إلغاء التنزيل",
                            icon = Icons.Rounded.Close,
                            tint = RoseImposter,
                            onClick = onCancelDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cancel_update_download_button"),
                        )
                    }

                    UpdateStatus.READY_TO_INSTALL -> {
                        if (needsInstallPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            LiquidGlassCard(accentColor = ElectricCyan, contentPadding = PaddingValues(12.dp)) {
                                Text(
                                    text = if (isEn) {
                                        "Allow app installs from this source to complete the update automatically."
                                    } else {
                                        "اسمح بتثبيت التطبيقات من هذا المصدر لإكمال تثبيت التحديث مباشرة."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftIce,
                                )
                            }
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Allow & Install Update" else "السماح وتثبيت التحديث",
                                icon = Icons.Rounded.InstallMobile,
                                onClick = {
                                    val settingsIntent = Intent(
                                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:${context.packageName}"),
                                    )
                                    unknownSourcesLauncher.launch(settingsIntent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("grant_install_permission_button"),
                            )
                        } else {
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Install Update Now" else "تثبيت التحديث الآن",
                                icon = Icons.Rounded.InstallMobile,
                                onClick = { launchInstallerOrRequestPermission() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("install_update_button"),
                            )
                        }
                    }

                    UpdateStatus.ERROR -> {
                        LiquidGlassPrimaryButton(
                            text = if (isEn) "Retry" else "إعادة المحاولة",
                            icon = Icons.Rounded.CloudDownload,
                            onClick = onRetryCheck,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Close" else "إغلاق",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    else -> {
                        LiquidGlassSecondaryButton(
                            text = if (isEn) "Close" else "إغلاق",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
