package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.AppWallpaper
import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.ui.components.BatteryOptimizationHelperCard
import com.example.ui.components.CollapsibleSettingsCategoryCard
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.PerPrayerAdhanVoiceCard
import com.example.ui.components.SpecialAlertsAndRamadanCard
import com.example.ui.theme.*
import com.example.util.AppUpdateChecker
import com.example.viewmodel.AppUiState
import com.example.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    uiState: AppUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    var showCalcMethodDialog by remember { mutableStateOf(false) }
    var showJuristicDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }

    // Collapsible Category States (clean categorized Settings layout)
    var expandedTiming by remember { mutableStateOf(true) }
    var expandedAdhan by remember { mutableStateOf(false) }
    var expandedAppearance by remember { mutableStateOf(false) }
    var expandedUpdates by remember { mutableStateOf(false) }

    val glassBrush = remember(uiState.waterOpacity) {
        Glassmorphism.dynamicGlassCardGradient(uiState.waterOpacity)
    }
    val glassBorder = remember(uiState.waterOpacity) {
        Glassmorphism.dynamicGlassBorder(uiState.waterOpacity)
    }
    val cardTextPrimary = Color.White
    val cardTextSecondary = Color(0xD8E2E8F0)

    val city = uiState.selectedCity
    val cityLabel = if (city.nameAr.isNotEmpty()) city.nameAr else city.name
    val activeOffsetsCount = remember(uiState.prayerOffsets) {
        uiState.prayerOffsets.values.count { it != 0 }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "الإعدادات وضبط المواقيت",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = cardTextPrimary
                )
                Text(
                    text = "مصنّفة في بطاقات قابلة للطي لسهولة الوصول السريع",
                    style = MaterialTheme.typography.bodySmall,
                    color = cardTextSecondary
                )
            }

            // =========================================================
            // 1. التوقيت والمزامنة (Expanded by default)
            // =========================================================
            item {
                CollapsibleSettingsCategoryCard(
                    title = "التوقيت والمزامنة",
                    subtitle = "$cityLabel • ${uiState.calculationMethod.titleAr}" +
                        if (activeOffsetsCount > 0) " • تعديل يدوي ($activeOffsetsCount)" else "",
                    icon = Icons.Default.Schedule,
                    isExpanded = expandedTiming,
                    onToggle = { expandedTiming = !expandedTiming },
                    glassBrush = glassBrush,
                    glassBorder = glassBorder,
                    badgeText = if (activeOffsetsCount > 0) "أوفست ±" else null,
                    badgeColor = GoldLight,
                    testTag = "settings_category_timing"
                ) {
                    // Sync Now Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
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
                                        imageVector = Icons.Default.CloudSync,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "تحديث وتصحيح الآن عبر الإنترنت",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cardTextPrimary
                                        )
                                        Text(
                                            text = if (uiState.lastSyncFormatted.isNotEmpty()) {
                                                "آخر مزامنة وتصحيح: اليوم ${uiState.lastSyncFormatted}"
                                            } else {
                                                "يقوم بضبط التوقيت آلياً بناءً على الشهر والدولة"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardTextSecondary
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.syncPrayerTimesWithOnline() },
                                    enabled = !uiState.isOnlineSyncing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("manual_sync_button")
                                ) {
                                    if (uiState.isOnlineSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Text("تحديث")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تحديث تلقائي عند توفر الإنترنت",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "تصحيح وضبط الأوقات تلقائياً بمجرد اتصال الجهاز بالشبكة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                                Switch(
                                    checked = uiState.isAutoSyncEnabled,
                                    onCheckedChange = { viewModel.toggleAutoSyncOnline() },
                                    modifier = Modifier.testTag("auto_sync_switch")
                                )
                            }
                        }
                    }

                    // City Selection
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { viewModel.openCityPicker(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_city_item")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "تغيير الدولة أو المدينة",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "$cityLabel، ${if (city.countryAr.isNotEmpty()) city.countryAr else city.country}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldAccent
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = cardTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Calculation Method
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { showCalcMethodDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_calc_method_item")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "طريقة الحساب المعتمدة",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = uiState.calculationMethod.titleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldAccent
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = cardTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Asr Juristic Method
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { showJuristicDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "المذهب الفقهي لصلاة العصر",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = uiState.juristicMethod.titleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GoldAccent
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = cardTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Manual Per-Prayer Minute Offset Adjustments (± minutes)
                    val offsetItems = listOf(
                        "fajr" to "الفجر",
                        "sunrise" to "الشروق",
                        "dhuhr" to "الظهر",
                        "asr" to "العصر",
                        "maghrib" to "المغرب",
                        "isha" to "العشاء"
                    )
                    val hasAnyOffset = offsetItems.any { (key, _) -> (uiState.prayerOffsets[key] ?: 0) != 0 }
                    val dhuhrOffset = uiState.prayerOffsets["dhuhr"] ?: 0

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                            .testTag("settings_prayer_offsets_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تعديل الدقائق يدوياً (±)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "لمطابقة أوقات مسجد منطقتك أو احتياط الظهر (+5 د)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (dhuhrOffset == 5) Color(0x4038BDF8) else Color(0x22FFFFFF),
                                    border = BorderStroke(
                                        1.dp,
                                        if (dhuhrOffset == 5) Color(0xFF38BDF8) else Color(0x33FFFFFF)
                                    ),
                                    onClick = { viewModel.setPrayerOffset("dhuhr", 5) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("offset_preset_iraq_dhuhr")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "احتياط الظهر (+5 د)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (dhuhrOffset == 5) Color(0xFF7DD3FC) else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (hasAnyOffset) Color(0x2EF59E0B) else Color(0x14FFFFFF),
                                    border = BorderStroke(
                                        1.dp,
                                        if (hasAnyOffset) Color(0x99FBBF24) else Color(0x26FFFFFF)
                                    ),
                                    enabled = hasAnyOffset,
                                    onClick = { viewModel.resetPrayerOffsets() },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("offset_reset_all_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "إعادة الكل (0)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (hasAnyOffset) GoldLight else Color(0x88FFFFFF),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            offsetItems.forEachIndexed { index, (key, label) ->
                                val currentOffset = uiState.prayerOffsets[key] ?: 0
                                val offsetText = when {
                                    currentOffset > 0 -> "+$currentOffset د"
                                    currentOffset < 0 -> "$currentOffset د"
                                    else -> "0 د"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { viewModel.setPrayerOffset(key, currentOffset - 1) },
                                            modifier = Modifier.testTag("offset_minus_$key")
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(0x26FFFFFF),
                                                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Remove,
                                                        contentDescription = "إنقاص دقيقة لصلاة $label",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Box(
                                            modifier = Modifier.widthIn(min = 56.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = offsetText,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (currentOffset != 0) GoldLight else cardTextSecondary
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.setPrayerOffset(key, currentOffset + 1) },
                                            modifier = Modifier.testTag("offset_plus_$key")
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(0x3038BDF8),
                                                border = BorderStroke(1.dp, Color(0x667DD3FC)),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = "زيادة دقيقة لصلاة $label",
                                                        tint = Color(0xFF7DD3FC),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (index < offsetItems.lastIndex) {
                                    HorizontalDivider(
                                        color = Color(0x1FFFFFFF),
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================
            // 2. الأذان والأصوات والتنبيهات
            // =========================================================
            item {
                CollapsibleSettingsCategoryCard(
                    title = "الأذان والأصوات والتنبيهات",
                    subtitle = "أصوات الأئمة • تخصيص كل صلاة • السحور • الكهف • البطارية",
                    icon = Icons.Default.NotificationsActive,
                    isExpanded = expandedAdhan,
                    onToggle = { expandedAdhan = !expandedAdhan },
                    glassBrush = glassBrush,
                    glassBorder = glassBorder,
                    badgeText = if (uiState.isAdhanNotificationEnabled) "مفعّل" else "متوقف",
                    badgeColor = if (uiState.isAdhanNotificationEnabled) EmeraldLight else Color(0xFFFFB74D),
                    testTag = "settings_category_adhan"
                ) {
                    // Master Adhan Notification Switch Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                            .testTag("adhan_notification_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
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
                                    Surface(
                                        shape = CircleShape,
                                        color = if (uiState.isAdhanNotificationEnabled) EmeraldContainer else Color(0x33FFFFFF),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isAdhanNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                            contentDescription = null,
                                            tint = if (uiState.isAdhanNotificationEnabled) EmeraldPrimary else cardTextSecondary,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "إشعار الأذان على الهاتف",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = cardTextPrimary
                                        )
                                        Text(
                                            text = "إشعار يقول: الله أكبر الله أكبر بصوت الإمام المفضل عند كل صلاة",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardTextSecondary
                                        )
                                    }
                                }

                                Switch(
                                    checked = uiState.isAdhanNotificationEnabled,
                                    onCheckedChange = {
                                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.toggleAdhanNotification()
                                    },
                                    modifier = Modifier.testTag("adhan_notification_switch")
                                )
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission && uiState.isAdhanNotificationEnabled) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "يرجى منح إذن الإشعارات لتصلك تكبيرات الأذان",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                        Button(
                                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("منح الإذن", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // 10-Min Pre-Prayer Readiness Reminder Switch
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تنبيه الاستعداد قبل الأذان بـ 10 دقائق",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "تذكير لطيف للوضوء والاستعداد قبل دخول وقت الصلاة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                                Switch(
                                    checked = uiState.isPrePrayerReminderEnabled,
                                    onCheckedChange = {
                                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.togglePrePrayerReminder()
                                    },
                                    modifier = Modifier.testTag("pre_prayer_reminder_switch")
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // 1-Hour Post-Prayer Follow-Up Reminder Switch
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تذكير «هل صليت؟» بعد الأذان بساعة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "يسألك بعد كل صلاة بساعة مع زرّي (نعم، صليت / لا، الآن سوف أُصلي)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                                Switch(
                                    checked = uiState.isPostPrayerFollowupEnabled,
                                    onCheckedChange = {
                                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.togglePostPrayerFollowup()
                                    },
                                    modifier = Modifier.testTag("post_prayer_followup_switch")
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Live Ongoing Countdown Notification Switch
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "إشعار العد التنازلي الدائم في لوحة الإشعارات",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "يعرض الصلاة القادمة والوقت المتبقي في لوحة الإشعارات (اختياري — تعطيله يخفي الإشعار الدائم مع بقاء الأذان يعمل)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                                Switch(
                                    checked = uiState.isOngoingCountdownEnabled,
                                    onCheckedChange = {
                                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.toggleOngoingCountdown()
                                    },
                                    modifier = Modifier.testTag("ongoing_countdown_switch")
                                )
                            }
                        }
                    }

                    // Famous Imams Voice Selection List
                    if (uiState.isAdhanNotificationEnabled) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(glassBrush)
                                .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                                .testTag("imams_voices_selection_card"),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            contentColor = cardTextPrimary
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "اختر صوت الإمام العام للأذان",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = cardTextPrimary
                                        )
                                        Text(
                                            text = "المقاطع مسجلة حصرياً لافتتاحية الأذان (الله أكبر الله أكبر)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardTextSecondary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = EmeraldContainer
                                    ) {
                                        Text(
                                            text = "${uiState.availableAdhanVoices.size} أئمة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                uiState.availableAdhanVoices.forEach { voice ->
                                    val isSelected = uiState.selectedAdhanVoiceId == voice.id
                                    val isPreviewing = uiState.previewingVoiceId == voice.id

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable { viewModel.selectAdhanVoice(voice.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                        border = if (isSelected) BorderStroke(1.5.dp, GoldAccent) else null
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { viewModel.selectAdhanVoice(voice.id) },
                                                colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = voice.nameAr,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (isSelected) GoldLight else cardTextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (isSelected) GoldAccent.copy(alpha = 0.22f) else Color(0x28FFFFFF)
                                                    ) {
                                                        Text(
                                                            text = voice.placeAr,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) GoldLight else Color(0xFFE2E8F0),
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = voice.descriptionAr,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = cardTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            IconButton(
                                                onClick = { viewModel.previewAdhanVoice(voice) },
                                                modifier = Modifier.testTag("preview_voice_${voice.id}")
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isPreviewing) GoldAccent else EmeraldDark,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isPreviewing) GoldLight else GoldAccent.copy(alpha = 0.5f)
                                                    ),
                                                    modifier = Modifier.size(38.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isPreviewing) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                        contentDescription = "استماع لتكبيرات ${voice.nameAr}",
                                                        tint = if (isPreviewing) Color.Black else GoldLight,
                                                        modifier = Modifier.padding(8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        viewModel.triggerTestAdhanNotification()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("test_adhan_notification_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "تجربة إشعار وصوت الأذان الآن",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (uiState.adhanFeedbackMessage.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = uiState.adhanFeedbackMessage,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // NEW: Per-Prayer Adhan Voice / Mute Customization
                        PerPrayerAdhanVoiceCard(
                            prayerVoiceOverrides = uiState.prayerVoiceOverrides,
                            globalVoiceId = uiState.selectedAdhanVoiceId,
                            availableVoices = uiState.availableAdhanVoices,
                            glassBrush = glassBrush,
                            glassBorder = glassBorder,
                            onSelectOverride = { prayerType, voiceId ->
                                viewModel.setPrayerVoiceOverride(prayerType, voiceId)
                            }
                        )
                    }

                    // NEW: Suhoor/Imsak Alert + Friday Surah Al-Kahf Reminder + Ramadan Mode
                    SpecialAlertsAndRamadanCard(
                        isSuhoorAlertEnabled = uiState.isSuhoorAlertEnabled,
                        suhoorMinutesBeforeFajr = uiState.suhoorMinutesBeforeFajr,
                        isFridayKahfReminderEnabled = uiState.isFridayKahfReminderEnabled,
                        ramadanModePreference = uiState.ramadanModePreference,
                        glassBrush = glassBrush,
                        glassBorder = glassBorder,
                        onToggleSuhoor = {
                            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.toggleSuhoorAlert()
                        },
                        onSelectSuhoorMinutes = { viewModel.setSuhoorMinutesBeforeFajr(it) },
                        onToggleFridayKahf = {
                            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.toggleFridayKahfReminder()
                        },
                        onSelectRamadanMode = { viewModel.setRamadanModePreference(it) }
                    )

                    // NEW: Battery Optimization Helper Card (Play Policy Safe)
                    BatteryOptimizationHelperCard(
                        glassBrush = glassBrush,
                        glassBorder = glassBorder
                    )
                }
            }

            // =========================================================
            // 3. المظهر الزجاجي والمسبحة
            // =========================================================
            item {
                CollapsibleSettingsCategoryCard(
                    title = "المظهر الزجاجي والمسبحة",
                    subtitle = "شفافية ${(uiState.waterOpacity * 100).toInt()}% • ${uiState.selectedWallpaper.nameAr}",
                    icon = Icons.Default.Palette,
                    isExpanded = expandedAppearance,
                    onToggle = { expandedAppearance = !expandedAppearance },
                    glassBrush = glassBrush,
                    glassBorder = glassBorder,
                    testTag = "settings_category_appearance"
                ) {
                    // Water Glass Opacity Slider & Live Preview
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                            .testTag("settings_water_blur_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = EmeraldContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WaterDrop,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "درجة طمس وضبابية الزجاج المائي",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = cardTextPrimary
                                        )
                                        Text(
                                            text = "يتحكم في كثافة الطمس والضبابية للواجهة والبطاقات مع بقاء الخلفية واضحة",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardTextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldDark,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier.padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = "${(uiState.waterOpacity * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldLight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Slider(
                                value = uiState.waterOpacity,
                                onValueChange = { viewModel.setWaterOpacity(it) },
                                valueRange = 0.0f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldAccent,
                                    activeTrackColor = GoldAccent,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("water_opacity_slider")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "0% شفافية كاملة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardTextSecondary
                                )
                                Text(
                                    text = "100% أقصى طمس مائي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardTextSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF071913),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    val previewContainer = Glassmorphism.dynamicGlassCardGradient(uiState.waterOpacity)
                                    val previewBorder = Glassmorphism.dynamicGlassBorder(uiState.waterOpacity)

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .liquidGlass(
                                                cornerRadius = 12.dp,
                                                containerBrush = previewContainer,
                                                borderBrush = previewBorder
                                            )
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "معاينة حية للطمس المائي",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = if (uiState.waterOpacity < 0.25f) "كريستالي شفاف"
                                                else if (uiState.waterOpacity < 0.70f) "طمس متوازن"
                                                else "ضبابية عميقة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldLight
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Wallpaper Selection
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                            .testTag("settings_wallpaper_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "تغيير خلفية التطبيق",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "اختر الخلفية المناسبة (الكعبة، المسجد والنجوم، التموج المائي، أو الزخرفة)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                items(uiState.availableWallpapers, key = { it.id }) { wp ->
                                    WallpaperItemCard(
                                        wallpaper = wp,
                                        isSelected = wp.id == uiState.selectedWallpaper.id,
                                        onClick = { viewModel.selectWallpaper(wp) }
                                    )
                                }
                            }
                        }
                    }

                    // Tasbih Sound Toggle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (uiState.isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "المؤثر الصوتي للمسبحة",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "صوت نقرة خفيفة وهادئة مع كل تسبيحة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                            }

                            Switch(
                                checked = uiState.isSoundEnabled,
                                onCheckedChange = { viewModel.toggleSound() },
                                modifier = Modifier.testTag("settings_sound_switch")
                            )
                        }
                    }

                    // Tasbih Vibration Toggle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (uiState.isVibrationEnabled) Icons.Default.Vibration else Icons.Default.Smartphone,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "الاهتزاز التفاعلي (Haptic)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "اهتزاز دقيق مع كل عدة واهتزاز مزدوج عند اكتمال الدورة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                            }

                            Switch(
                                checked = uiState.isVibrationEnabled,
                                onCheckedChange = { viewModel.toggleVibration() },
                                modifier = Modifier.testTag("settings_vibration_switch")
                            )
                        }
                    }
                }
            }

            // =========================================================
            // 4. التحديثات وحول التطبيق
            // =========================================================
            item {
                CollapsibleSettingsCategoryCard(
                    title = "التحديثات وحول التطبيق",
                    subtitle = "الإصدار الحالي v${uiState.updateInfo.currentVersionName} • التحقق من التحديثات",
                    icon = Icons.Default.SystemUpdate,
                    isExpanded = expandedUpdates,
                    onToggle = { expandedUpdates = !expandedUpdates },
                    glassBrush = glassBrush,
                    glassBorder = glassBorder,
                    badgeText = if (uiState.updateInfo.isUpdateAvailable) "تحديث جديد" else null,
                    badgeColor = GoldAccent,
                    testTag = "settings_category_updates"
                ) {
                    // About Application Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "مواقيت الصلاة والتسبيح الذكي",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = cardTextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "يدعم التطبيق توقيت جميع دول العالم أوفلاين بحسابات فلكية دقيقة، وعند توفر اتصال بالإنترنت يقوم تلقائياً بالتحقق من الوقت وضبطه وتصحيحه بناءً على الشهر والسنة وموقع الدولة المعتمد.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cardTextSecondary
                            )
                        }
                    }

                    // App Updates & Version Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(glassBrush)
                            .border(1.dp, glassBorder, RoundedCornerShape(20.dp))
                            .testTag("app_update_settings_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        contentColor = cardTextPrimary
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldPrimary.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudSync,
                                            contentDescription = null,
                                            tint = EmeraldLight,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.clickable(
                                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            versionTapCount++
                                            if (versionTapCount >= 5) {
                                                versionTapCount = 0
                                                viewModel.toggleDeveloperMode()
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = "صلاتي وأذكاري",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = cardTextPrimary
                                        )
                                        Text(
                                            text = "الإصدار المثبت: v${uiState.updateInfo.currentVersionName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cardTextSecondary
                                        )
                                    }
                                }

                                val badgeColor = when {
                                    uiState.updateInfo.isUpdateAvailable -> GoldAccent
                                    uiState.updateInfo.isDevServerAuthLocked -> Color(0xFF64B5F6)
                                    uiState.updateInfo.isCheckFailed -> Color(0xFFFFB74D)
                                    else -> EmeraldLight
                                }
                                val badgeText = when {
                                    uiState.updateInfo.isUpdateAvailable -> "تحديث متوفر"
                                    uiState.updateInfo.isDevServerAuthLocked -> "عبر GitHub / تليجرام"
                                    uiState.updateInfo.isCheckFailed -> "تعذر التحقق"
                                    else -> "أحدث إصدار"
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = badgeColor.copy(alpha = 0.2f),
                                    modifier = if (uiState.updateInfo.isUpdateAvailable) {
                                        Modifier.clickable { viewModel.showAvailableUpdateDialog() }
                                    } else {
                                        Modifier
                                    }
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (uiState.developerModeFeedback.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldAccent.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, GoldAccent)
                                ) {
                                    Text(
                                        text = uiState.developerModeFeedback,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (uiState.updateCheckFeedback.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = uiState.updateCheckFeedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = when {
                                        uiState.updateInfo.isUpdateAvailable -> GoldAccent
                                        uiState.updateInfo.isDevServerAuthLocked -> Color(0xFF90CAF9)
                                        uiState.updateInfo.isCheckFailed -> Color(0xFFFFB74D)
                                        else -> EmeraldLight
                                    }
                                )
                            }

                            if (uiState.updateInfo.isUpdateAvailable && uiState.updateInfo.releaseNotesAr.isNotBlank()) {
                                val highlights = AppUpdateChecker.extractReleaseNoteItems(uiState.updateInfo.releaseNotesAr)
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.showAvailableUpdateDialog() }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "✨ ما الجديد في v${uiState.updateInfo.latestVersionName}:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccent
                                        )
                                        highlights.take(3).forEach { (emoji, text) ->
                                            Text(
                                                text = "$emoji $text",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = cardTextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "التحقق التلقائي من التحديثات",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cardTextPrimary
                                    )
                                    Text(
                                        text = "فحص وجود إصدارات جديدة في الخلفية تلقائياً عند فتح التطبيق",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cardTextSecondary
                                    )
                                }
                                Switch(
                                    checked = uiState.isAutoUpdateCheckEnabled,
                                    onCheckedChange = { viewModel.toggleAutoUpdateCheck() },
                                    modifier = Modifier.testTag("auto_update_check_switch")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { viewModel.checkForAppUpdate(isManualCheck = true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("check_update_button"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF38BDF8),
                                    contentColor = Color(0xFF05131E)
                                ),
                                enabled = !uiState.isCheckingForUpdate
                            ) {
                                if (uiState.isCheckingForUpdate) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF05131E),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("جارٍ التحقق...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "التحقق من التحديثات",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { viewModel.openUpdateInTelegram(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("telegram_updates_channel_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF2AABEE)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xFF2AABEE).copy(alpha = 0.08f)
                                )
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_social_telegram),
                                    contentDescription = null,
                                    tint = Color(0xFF2AABEE),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "قناة التحديثات على تليجرام (\u2066@AS3SA\u2069)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2AABEE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Developer Mode Panel (hidden until 5 taps on version)
                            if (uiState.isDeveloperModeEnabled) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = GoldAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = GoldLight,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "أدوات صاحب التطبيق (وضع المطور)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldLight
                                                )
                                            }

                                            TextButton(
                                                onClick = { viewModel.toggleDeveloperMode() },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "إخفاء ✕",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0x99FFFFFF)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Button(
                                            onClick = { viewModel.triggerPreviewUpdateDialog() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("preview_update_dialog_button"),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GoldAccent,
                                                contentColor = Color.Black
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Visibility,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "معاينة نافذة التحديث المنبثقة",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        var urlInput by remember(uiState.customUpdateUrl) { mutableStateOf(uiState.customUpdateUrl) }
                                        OutlinedTextField(
                                            value = urlInput,
                                            onValueChange = { urlInput = it },
                                            label = { Text("رابط GitHub أو ملف version.json الدائم") },
                                            placeholder = { Text("https://github.com/user/repo") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("custom_update_url_input"),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.saveCustomUpdateUrl(urlInput) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("save_custom_update_url_button"),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GoldAccent)
                                        ) {
                                            Text(
                                                text = "حفظ رابط التحديث الدائم",
                                                color = GoldLight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================
            // MANDATORY Contact Developer Card (Always Visible at Bottom)
            // =========================================================
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xD907111E),
                                    Color(0xEB050C17)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0x4D38BDF8),
                                    Color(0x22FFFFFF),
                                    Color(0x3D2DD4BF)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .testTag("developer_contact_bottom_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    contentColor = cardTextPrimary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "للتواصل مع المطور",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/9647746088000"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0x1F25D366),
                                    border = BorderStroke(1.5.dp, Color(0xB325D366)),
                                    shadowElevation = 10.dp,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .testTag("social_whatsapp_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_social_whatsapp),
                                            contentDescription = "واتساب المطور +9647746088000",
                                            tint = Color(0xFF25D366),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/0nusn"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0x1FEC4899),
                                    border = BorderStroke(
                                        1.5.dp,
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xCCEC4899), Color(0xCCA855F7))
                                        )
                                    ),
                                    shadowElevation = 10.dp,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .testTag("social_instagram_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_social_instagram),
                                            contentDescription = "إنستغرام المطور @0nusn",
                                            tint = Color(0xFFF472B6),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Calculation Method Dialog
        if (showCalcMethodDialog) {
            AlertDialog(
                onDismissRequest = { showCalcMethodDialog = false },
                containerColor = DarkSurface,
                titleContentColor = Color.White,
                textContentColor = Color.White,
                title = { Text("اختر طريقة الحساب", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        CalculationMethod.entries.forEach { method ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setCalculationMethod(method)
                                        showCalcMethodDialog = false
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.calculationMethod == method,
                                    onClick = {
                                        viewModel.setCalculationMethod(method)
                                        showCalcMethodDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = method.titleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = if (uiState.calculationMethod == method) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = "زاوية الفجر: ${method.fajrAngle}° • زاوية العشاء: ${method.ishaAngle}°",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xD8E2E8F0)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCalcMethodDialog = false }) {
                        Text("إغلاق", color = GoldLight, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Juristic Method Dialog
        if (showJuristicDialog) {
            AlertDialog(
                onDismissRequest = { showJuristicDialog = false },
                containerColor = DarkSurface,
                titleContentColor = Color.White,
                textContentColor = Color.White,
                title = { Text("مذهب وقت صلاة العصر", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        JuristicMethod.entries.forEach { juristic ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setJuristicMethod(juristic)
                                        showJuristicDialog = false
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.juristicMethod == juristic,
                                    onClick = {
                                        viewModel.setJuristicMethod(juristic)
                                        showJuristicDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = GoldAccent)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = juristic.titleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = if (uiState.juristicMethod == juristic) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showJuristicDialog = false }) {
                        Text("إغلاق", color = GoldLight, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = GoldLight,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun WallpaperItemCard(
    wallpaper: AppWallpaper,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(135.dp)
            .height(185.dp)
            .clickable(onClick = onClick)
            .testTag("wallpaper_item_${wallpaper.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 3.dp else 1.dp,
            color = if (isSelected) GoldAccent else Color(0x33FFFFFF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (wallpaper.isSolidColor || wallpaper.drawableRes == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF040A07))
                )
            } else {
                Image(
                    painter = painterResource(id = wallpaper.drawableRes),
                    contentDescription = wallpaper.nameAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x66000000),
                                Color(0xEE000000)
                            )
                        )
                    )
            )

            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = EmeraldPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "مختارة",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = wallpaper.nameAr,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isSelected) "الخلفية الحالية ✓" else "اضغط للاختيار",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) GoldAccent else Color(0xB3FFFFFF),
                    fontSize = 10.sp
                )
            }
        }
    }
}
