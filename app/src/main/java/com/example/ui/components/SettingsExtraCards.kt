package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AdhanVoice
import com.example.model.PrayerType
import com.example.ui.theme.*

@Composable
fun CollapsibleSettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    glassBrush: Brush,
    glassBorder: Brush,
    testTag: String,
    badgeText: String? = null,
    badgeColor: Color = GoldLight,
    content: @Composable ColumnScope.() -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "settings_chevron_rotation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(glassBrush)
            .border(
                width = if (isExpanded) 1.25.dp else 1.dp,
                brush = if (isExpanded) {
                    Brush.linearGradient(
                        colors = listOf(
                            GoldAccent.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.25f),
                            EmeraldLight.copy(alpha = 0.35f)
                        )
                    )
                } else {
                    glassBorder
                },
                shape = RoundedCornerShape(24.dp)
            )
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable Header Row (minimum 48dp+ touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isExpanded) GoldAccent.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isExpanded) GoldAccent.copy(alpha = 0.55f)
                                else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isExpanded) GoldLight else EmeraldLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!badgeText.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.18f),
                                    border = BorderStroke(0.75.dp, badgeColor.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xD8E2E8F0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "طي $title" else "توسيع $title",
                        tint = if (isExpanded) GoldLight else Color.White,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    content()
                }
            }
        }
    }
}

@Composable
fun PerPrayerAdhanVoiceCard(
    prayerVoiceOverrides: Map<String, String>,
    globalVoiceId: String,
    availableVoices: List<AdhanVoice>,
    glassBrush: Brush,
    glassBorder: Brush,
    onSelectOverride: (PrayerType, String) -> Unit
) {
    val prayers = remember {
        listOf(
            PrayerType.FAJR,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )
    }
    var activePickerPrayer by remember { mutableStateOf<PrayerType?>(null) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(glassBrush)
            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
            .testTag("per_prayer_adhan_customization_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تخصيص الأذان لكل صلاة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر صوت مؤذن مختلف أو كتم الأذان لكل صلاة على حدة",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xD8E2E8F0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            prayers.forEachIndexed { index, prayer ->
                val overrideId = prayerVoiceOverrides[prayer.name].orEmpty()
                val labelText = when (overrideId) {
                    "silent" -> "صامت (بدون صوت)"
                    "" -> "الافتراضي (${AdhanVoice.getById(globalVoiceId).placeAr})"
                    else -> availableVoices.find { it.id == overrideId }?.nameAr
                        ?: "الافتراضي (${AdhanVoice.getById(globalVoiceId).placeAr})"
                }
                val isSilent = overrideId == "silent"
                val isCustom = overrideId.isNotBlank() && !isSilent

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activePickerPrayer = prayer }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("per_prayer_voice_row_${prayer.name}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSilent) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = when {
                                isSilent -> Color(0xFFFFB74D)
                                isCustom -> GoldLight
                                else -> EmeraldLight
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = prayer.titleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSilent -> Color(0x2EFFB74D)
                                isCustom -> GoldAccent.copy(alpha = 0.22f)
                                else -> Color.White.copy(alpha = 0.12f)
                            },
                            border = BorderStroke(
                                width = 0.75.dp,
                                color = when {
                                    isSilent -> Color(0x88FFB74D)
                                    isCustom -> GoldAccent.copy(alpha = 0.6f)
                                    else -> Color.White.copy(alpha = 0.22f)
                                }
                            )
                        ) {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    isSilent -> Color(0xFFFFCC80)
                                    isCustom -> GoldLight
                                    else -> Color(0xFFE2E8F0)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 175.dp)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "تغيير صوت ${prayer.titleAr}",
                            tint = Color(0x99FFFFFF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (index < prayers.lastIndex) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }

    activePickerPrayer?.let { prayer ->
        val currentOverride = prayerVoiceOverrides[prayer.name].orEmpty()
        AlertDialog(
            onDismissRequest = { activePickerPrayer = null },
            containerColor = DarkSurface,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Text(
                    text = "صوت أذان صلاة ${prayer.titleAr}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    VoiceOptionDialogRow(
                        title = "الافتراضي (الصوت العام)",
                        subtitle = AdhanVoice.getById(globalVoiceId).nameAr,
                        selected = currentOverride.isEmpty(),
                        onClick = {
                            onSelectOverride(prayer, "")
                            activePickerPrayer = null
                        }
                    )
                    VoiceOptionDialogRow(
                        title = "صامت (إشعار بدون صوت)",
                        subtitle = "يصل التنبيه مكتوماً دون تشغيل صوت الأذان",
                        selected = currentOverride == "silent",
                        accent = Color(0xFFFFB74D),
                        onClick = {
                            onSelectOverride(prayer, "silent")
                            activePickerPrayer = null
                        }
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    availableVoices.forEach { voice ->
                        VoiceOptionDialogRow(
                            title = voice.nameAr,
                            subtitle = voice.placeAr,
                            selected = currentOverride == voice.id,
                            onClick = {
                                onSelectOverride(prayer, voice.id)
                                activePickerPrayer = null
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activePickerPrayer = null }) {
                    Text("إغلاق", color = GoldLight, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun VoiceOptionDialogRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color = GoldAccent,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = accent)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color(0xFFE2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xB8E2E8F0),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SpecialAlertsAndRamadanCard(
    isSuhoorAlertEnabled: Boolean,
    suhoorMinutesBeforeFajr: Int,
    isFridayKahfReminderEnabled: Boolean,
    ramadanModePreference: String,
    glassBrush: Brush,
    glassBorder: Brush,
    onToggleSuhoor: () -> Unit,
    onSelectSuhoorMinutes: (Int) -> Unit,
    onToggleFridayKahf: () -> Unit,
    onSelectRamadanMode: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(glassBrush)
            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
            .testTag("special_alerts_ramadan_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Suhoor & Imsak Alert
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NightlightRound,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "تنبيه السحور والإمساك",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "إشعار قبل أذان الفجر بـ $suhoorMinutesBeforeFajr دقيقة للاستعداد للصيام",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xD8E2E8F0)
                        )
                    }
                }
                Switch(
                    checked = isSuhoorAlertEnabled,
                    onCheckedChange = { onToggleSuhoor() },
                    modifier = Modifier.testTag("suhoor_alert_switch")
                )
            }

            AnimatedVisibility(visible = isSuhoorAlertEnabled) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(20, 30, 45, 60).forEach { minutes ->
                            val isSelected = suhoorMinutesBeforeFajr == minutes
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) GoldAccent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) GoldAccent else Color.White.copy(alpha = 0.20f)
                                ),
                                onClick = { onSelectSuhoorMinutes(minutes) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("suhoor_minutes_$minutes")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$minutes د",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) GoldLight else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(modifier = Modifier.height(12.dp))

            // Friday Surah Al-Kahf & Salawat Reminder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "تذكير سورة الكهف والصلاة على النبي ﷺ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "إشعار أسبوعي تلقائي كل يوم جمعة الساعة 9:00 صباحاً",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xD8E2E8F0)
                        )
                    }
                }
                Switch(
                    checked = isFridayKahfReminderEnabled,
                    onCheckedChange = { onToggleFridayKahf() },
                    modifier = Modifier.testTag("friday_kahf_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(modifier = Modifier.height(12.dp))

            // Ramadan Mode Preference
            Text(
                text = "وضع رمضان (عداد الإفطار والإمساك)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "يعرض بطاقة عدّاد خاصة لرمضان أعلى الشاشة الرئيسية",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xD8E2E8F0)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    "auto" to "تلقائي",
                    "on" to "مفعّل",
                    "off" to "إيقاف"
                )
                options.forEach { (key, label) ->
                    val isSelected = ramadanModePreference == key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldLight else Color.White.copy(alpha = 0.20f)
                        ),
                        onClick = { onSelectRamadanMode(key) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ramadan_mode_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BatteryOptimizationHelperCard(
    glassBrush: Brush,
    glassBorder: Brush
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkIgnoring(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }
    }

    var isIgnoringOptimization by remember { mutableStateOf(checkIgnoring()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isIgnoringOptimization = checkIgnoring()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(glassBrush)
            .border(
                width = 1.dp,
                color = if (isIgnoringOptimization) EmeraldLight.copy(alpha = 0.45f)
                else Color(0x66FFB74D),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("battery_optimization_helper_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isIgnoringOptimization) Icons.Default.BatterySaver else Icons.Default.BatteryAlert,
                        contentDescription = null,
                        tint = if (isIgnoringOptimization) EmeraldLight else Color(0xFFFFB74D),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "منع إيقاف الأذان بالخلفية",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isIgnoringOptimization) {
                                "التطبيق مستثنى من توفير البطارية ✓"
                            } else {
                                "قد توقف بعض الأجهزة الأذان أثناء السكون"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isIgnoringOptimization) EmeraldLight else Color(0xFFFFCC80)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "• سامسونج (Samsung): البطارية ← غير مقيّد (Unrestricted).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                    Text(
                        text = "• شاومي (Xiaomi): توفير البطارية ← لا توجد قيود + التشغيل التلقائي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                    Text(
                        text = "• هواوي (Huawei): إطلاق التطبيقات ← إدارة يدوياً ← تفعيل التشغيل بالخلفية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val opened = runCatching {
                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        context.startActivity(intent)
                    }.isSuccess
                    if (!opened) {
                        runCatching {
                            val fallback = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(fallback)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isIgnoringOptimization) EmeraldPrimary.copy(alpha = 0.85f) else GoldAccent,
                    contentColor = if (isIgnoringOptimization) Color.White else Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_battery_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isIgnoringOptimization) "مراجعة إعدادات البطارية" else "فتح إعدادات استثناء البطارية",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
