package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.example.update.AppUpdateManager
import com.example.update.InAppUpdateState
import com.example.update.UpdateReleaseInfo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InAppUpdateModal(
    state: InAppUpdateState,
    isEn: Boolean,
    onStartDownload: (UpdateReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: (InAppUpdateState.ReadyToInstall) -> Unit,
    onRetryCheck: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (state is InAppUpdateState.Hidden) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (state !is InAppUpdateState.Downloading) onDismiss()
            }
            .padding(16.dp)
            .testTag("in_app_update_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {},
        ) {
            LiquidGlassCard(
                elevated = true,
                accentColor = when (state) {
                    is InAppUpdateState.ReadyToInstall -> EmeraldSuccess
                    is InAppUpdateState.Error -> RoseImposter
                    is InAppUpdateState.UpToDate -> NeonTeal
                    else -> ElectricCyan
                },
                contentPadding = PaddingValues(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (state) {
                        InAppUpdateState.Hidden -> Unit

                        InAppUpdateState.Checking -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = ElectricCyan,
                                    modifier = Modifier.size(30.dp),
                                    strokeWidth = 3.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = if (isEn) "Checking GitHub for updates..." else "جاري التحقق من التحديثات على GitHub...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                            }
                        }

                        is InAppUpdateState.UpToDate -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isEn) "You're Up to Date!" else "لديك أحدث إصدار بالفعل!",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = if (isEn) "Installed version: ${state.currentVersion}" else "الإصدار المثبت حالياً: ${state.currentVersion}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NeonTeal,
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Great" else "حسناً",
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        is InAppUpdateState.Available -> {
                            UpdateHeaderCard(
                                title = if (isEn) "New Update Available!" else "يتوفر تحديث جديد للتطبيق!",
                                installedVersion = BuildConfig.VERSION_NAME,
                                isDownloading = false,
                                isReady = false,
                                isEn = isEn,
                            )
                            Spacer(Modifier.height(12.dp))
                            UpdateMetadataRow(info = state.info)
                            Spacer(Modifier.height(14.dp))
                            ChangelogSection(changelog = state.info.changelog, isEn = isEn)
                            Spacer(Modifier.height(16.dp))
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Download Update Now" else "تنزيل التحديث الآن",
                                icon = Icons.Rounded.Download,
                                onClick = { onStartDownload(state.info) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("download_update_now_button"),
                            )
                            Spacer(Modifier.height(8.dp))
                            LiquidGlassSecondaryButton(
                                text = if (isEn) "Later" else "لاحقاً",
                                icon = Icons.Rounded.Schedule,
                                onClick = onDismiss,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_later_button"),
                            )
                        }

                        is InAppUpdateState.Downloading -> {
                            UpdateHeaderCard(
                                title = if (isEn) "Downloading Update..." else "جاري تنزيل التحديث...",
                                installedVersion = BuildConfig.VERSION_NAME,
                                isDownloading = true,
                                isReady = false,
                                isEn = isEn,
                            )
                            Spacer(Modifier.height(12.dp))
                            UpdateMetadataRow(info = state.info)
                            Spacer(Modifier.height(14.dp))

                            val animatedProgress by animateFloatAsState(
                                targetValue = state.progress.coerceIn(0f, 1f),
                                animationSpec = tween(160),
                                label = "apk_download_progress",
                            )
                            val pct = (animatedProgress * 100).toInt()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(DeepNavy.copy(alpha = 0.72f))
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (isEn) "Downloading package..." else "جاري التنزيل...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite,
                                        )
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ElectricCyan,
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { animatedProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = ElectricCyan,
                                        trackColor = PureWhite.copy(alpha = 0.14f),
                                        strokeCap = StrokeCap.Round,
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = if (isEn) {
                                            "Downloaded ${AppUpdateManager.formatMegabytes(state.downloadedBytes)} | Total: ${AppUpdateManager.formatMegabytes(state.totalBytes)}"
                                        } else {
                                            "تم تنزيل ${AppUpdateManager.formatMegabytes(state.downloadedBytes)} | الحجم الكلي: ${AppUpdateManager.formatMegabytes(state.totalBytes)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftIce,
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            ChangelogSection(changelog = state.info.changelog, isEn = isEn)
                            Spacer(Modifier.height(16.dp))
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

                        is InAppUpdateState.ReadyToInstall -> {
                            UpdateHeaderCard(
                                title = if (isEn) "Update Ready to Install!" else "اكتمل التنزيل وجاهز للتثبيت!",
                                installedVersion = BuildConfig.VERSION_NAME,
                                isDownloading = false,
                                isReady = true,
                                isEn = isEn,
                            )
                            Spacer(Modifier.height(12.dp))
                            UpdateMetadataRow(info = state.info)
                            Spacer(Modifier.height(12.dp))

                            if (state.needsInstallPermission) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AmberGold.copy(alpha = 0.14f))
                                        .border(1.dp, AmberGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Tap below to enable 'Install unknown apps' for Barra Al-Salfah, then return to complete installation."
                                        } else {
                                            "اضغط بالأسفل للسماح بتثبيت التحديثات من داخل التطبيق لمرة واحدة، ثم سيعود ويكمل التثبيت فوراً."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AmberGold,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            ChangelogSection(changelog = state.info.changelog, isEn = isEn)
                            Spacer(Modifier.height(16.dp))
                            LiquidGlassPrimaryButton(
                                text = if (state.needsInstallPermission) {
                                    if (isEn) "Allow & Install Update" else "السماح وتثبيت التحديث"
                                } else {
                                    if (isEn) "Install Update Now" else "تثبيت التحديث الآن"
                                },
                                icon = Icons.Rounded.InstallMobile,
                                onClick = { onInstallApk(state) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("install_update_button"),
                            )
                            Spacer(Modifier.height(8.dp))
                            LiquidGlassSecondaryButton(
                                text = if (isEn) "Later" else "لاحقاً",
                                onClick = onDismiss,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        is InAppUpdateState.Error -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RoseImposter, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (isEn) "Update Issue" else "تعذّر إكمال التحديث",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftIce,
                            )
                            Spacer(Modifier.height(16.dp))
                            LiquidGlassPrimaryButton(
                                text = if (isEn) "Retry" else "إعادة المحاولة",
                                icon = Icons.Rounded.Refresh,
                                onClick = {
                                    if (state.info != null) onStartDownload(state.info) else onRetryCheck()
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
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
}

@Composable
private fun UpdateHeaderCard(
    title: String,
    installedVersion: String,
    isDownloading: Boolean,
    isReady: Boolean,
    isEn: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MidnightOcean.copy(alpha = 0.85f),
                        ElectricCyan.copy(alpha = 0.14f),
                    )
                )
            )
            .border(1.dp, PureWhite.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_app_icon_fg_1796321724146),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when {
                        isReady -> Icons.Rounded.CheckCircle
                        isDownloading -> Icons.Rounded.SystemUpdate
                        else -> Icons.Rounded.AutoAwesome
                    },
                    contentDescription = null,
                    tint = if (isReady) EmeraldSuccess else ElectricCyan,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isEn) "Currently installed: v$installedVersion" else "الإصدار المثبت حالياً: v$installedVersion",
                style = MaterialTheme.typography.bodySmall,
                color = SoftIce,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateMetadataRow(info: UpdateReleaseInfo) {
    val cleanRemote = if (info.version.startsWith("v", ignoreCase = true)) info.version else "v${info.version}"
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LiquidGlassChip(
            text = "v${BuildConfig.VERSION_NAME} ← $cleanRemote",
            color = ElectricCyan,
        )
        if (info.sizeMb > 0.0) {
            LiquidGlassChip(
                text = "${info.sizeMb} MB",
                icon = Icons.Rounded.Storage,
                color = NeonTeal,
            )
        }
        if (info.releaseDate.isNotBlank()) {
            LiquidGlassChip(
                text = info.releaseDate,
                color = AmberGold,
            )
        }
    }
}

@Composable
private fun ChangelogSection(
    changelog: List<String>,
    isEn: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PureWhite.copy(alpha = 0.05f))
            .border(1.dp, PureWhite.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Text(
            text = if (isEn) "What's New in This Release" else "ما تم إضافته أو تحديثه",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = ElectricCyan,
        )
        Spacer(Modifier.height(8.dp))
        val notes = changelog.ifEmpty {
            listOf(
                if (isEn) "Performance improvements and bug fixes." else "تحسينات عامة على الأداء وإصلاحات مهمة."
            )
        }
        notes.forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NeonTeal),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftIce,
                )
            }
        }
    }
}
