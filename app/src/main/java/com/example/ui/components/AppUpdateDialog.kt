package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AppUpdateInfo
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.Glassmorphism
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalWaterOpacity
import com.example.util.AppUpdateChecker

@Composable
fun AppUpdateDialog(
    updateInfo: AppUpdateInfo,
    onDismiss: () -> Unit,
    onOpenTelegram: () -> Unit,
    onStartDirectDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallDownloadedApk: () -> Unit
) {
    val waterOpacity = LocalWaterOpacity.current

    Dialog(
        onDismissRequest = {
            if (!updateInfo.isMandatory && !updateInfo.isDownloading) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !updateInfo.isMandatory && !updateInfo.isDownloading,
            dismissOnClickOutside = !updateInfo.isMandatory && !updateInfo.isDownloading,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8030A0F))
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .wrapContentHeight()
                    .testTag("app_update_dialog"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xEC06171C)
                ),
                border = BorderStroke(
                    width = 1.25.dp,
                    brush = Glassmorphism.dynamicGlassBorder(waterOpacity)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Card: Illustration/Icon + Live Status + Installed Version
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_header_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x3612333D),
                        border = BorderStroke(1.dp, Color(0x337DD3FC))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (!updateInfo.isMandatory && !updateInfo.isDownloading) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .testTag("update_dialog_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "إغلاق",
                                        tint = Color(0xB3FFFFFF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            val showClose = !updateInfo.isMandatory && !updateInfo.isDownloading
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 14.dp,
                                        top = 14.dp,
                                        bottom = 14.dp,
                                        end = if (showClose) 42.dp else 14.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            1.5.dp,
                                            if (updateInfo.isDownloadComplete) EmeraldLight else GoldAccent.copy(alpha = 0.8f),
                                            RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (updateInfo.isDownloadComplete) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFF0A2E22)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldLight,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_prayer_man),
                                            contentDescription = "أيقونة تطبيق صلاتي وأذكاري",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            updateInfo.isDownloading -> "جاري تنزيل التحديث..."
                                            updateInfo.isDownloadComplete -> "اكتمل تنزيل التحديث ✓"
                                            else -> "يتوفر تحديث جديد للتطبيق"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "الإصدار المثبت حالياً: v${updateInfo.currentVersionName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xD8E2E8F0)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metadata Chips Row: Release Date, Package Size MB, Version Transition
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_metadata_chips_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UpdateMetadataChip(
                            text = "v${updateInfo.currentVersionName} ← v${updateInfo.latestVersionName}",
                            accentColor = GoldLight
                        )
                        if (updateInfo.packageSizeMb.isNotBlank()) {
                            UpdateMetadataChip(
                                icon = Icons.Default.SdStorage,
                                text = updateInfo.packageSizeMb,
                                accentColor = Color(0xFF7DD3FC)
                            )
                        }
                        if (updateInfo.releaseDate.isNotBlank()) {
                            UpdateMetadataChip(
                                icon = Icons.Default.CalendarToday,
                                text = updateInfo.releaseDate,
                                accentColor = EmeraldLight
                            )
                        }
                    }

                    // Changelog Section ("ما تم إضافته أو تحديثه")
                    if (updateInfo.releaseNotesAr.isNotBlank()) {
                        val noteItems = AppUpdateChecker.extractReleaseNoteItems(updateInfo.releaseNotesAr)
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = if (updateInfo.isDownloading) 125.dp else 185.dp)
                                .testTag("update_release_notes_card"),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x30000000),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = "✨ ما تم إضافته أو تحديثه",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLight
                                )
                                noteItems.forEach { (emoji, featureText) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0x14FFFFFF))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = emoji,
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(top = 1.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = featureText,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                            color = Color(0xF0FFFFFF),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Progress Bar (0% to 100%)
                    if (updateInfo.isDownloading) {
                        val animatedProgress by animateFloatAsState(
                            targetValue = updateInfo.downloadProgress,
                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                            label = "download_progress"
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("in_app_download_progress_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0x300F3B36),
                            border = BorderStroke(1.dp, Color(0x6638BDF8))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.FileDownload,
                                            contentDescription = null,
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "جاري تنزيل التحديث...",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Text(
                                        text = "${updateInfo.downloadPercentage}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF7DD3FC),
                                        modifier = Modifier.testTag("download_percentage_text")
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = Color(0xFF38BDF8),
                                    trackColor = Color(0x28FFFFFF)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = updateInfo.downloadProgressText.ifBlank { "جارٍ تحضير حزمة التحديث..." },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xDCE2E8F0),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onCancelDownload,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cancel_in_app_download_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0x88EF5350)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0x22EF5350),
                                contentColor = Color(0xFFFFB4AB)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إلغاء التنزيل",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Error state during download
                    if (updateInfo.downloadErrorMessage != null && !updateInfo.isDownloading) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0x33D32F2F),
                            border = BorderStroke(1.dp, Color(0xFFEF5350))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = updateInfo.downloadErrorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onStartDirectDownload,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة المحاولة الآن")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Action Buttons (When not downloading)
                    if (!updateInfo.isDownloading) {
                        if (updateInfo.isDownloadComplete) {
                            Button(
                                onClick = onInstallDownloadedApk,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .testTag("install_update_apk_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.InstallMobile,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "تثبيت التحديث الآن 🚀",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = onStartDirectDownload,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0x44FFFFFF))
                            ) {
                                Text(
                                    text = "إعادة تحميل ملف التحديث (APK)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xCCFFFFFF)
                                )
                            }
                        } else {
                            Button(
                                onClick = onStartDirectDownload,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("start_in_app_download_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF38BDF8),
                                    contentColor = Color(0xFF04131E)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تنزيل وتثبيت التحديث الآن (APK)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = onOpenTelegram,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_telegram_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, Color(0xFF2AABEE)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xFF2AABEE).copy(alpha = 0.12f)
                                )
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_social_telegram),
                                    contentDescription = null,
                                    tint = Color(0xFF2AABEE),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "تحديث عبر التليكرام (\u2066@AS3SA\u2069)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2AABEE)
                                )
                            }
                        }

                        if (!updateInfo.isMandatory) {
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("update_dismiss_button")
                            ) {
                                Text(
                                    text = "تذكيري لاحقاً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xB3FFFFFF)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateMetadataChip(
    text: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}
