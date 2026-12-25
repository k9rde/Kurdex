package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.PrayerType
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.Glassmorphism
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalWaterOpacity

@Composable
fun PrayerStatsDialog(
    streakDays: Int,
    weeklyStats: List<Pair<String, Int>>,
    monthlyStats: List<Pair<String, Int>>,
    qadaCounts: Map<String, Int>,
    onAdjustQada: (PrayerType, Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var showMonthly by remember { mutableStateOf(false) }
    val activeStats = if (showMonthly) monthlyStats else weeklyStats
    val totalLogged = remember(activeStats) { activeStats.sumOf { it.second } }
    val maxPossible = activeStats.size * 5
    val percent = if (maxPossible > 0) (totalLogged * 100) / maxPossible else 0
    val totalQada = remember(qadaCounts) { qadaCounts.values.sum() }

    val waterOpacity = LocalWaterOpacity.current
    val glassBrush = remember(waterOpacity) { Glassmorphism.dynamicGlassCardGradient(waterOpacity) }
    val glassBorder = remember(waterOpacity) { Glassmorphism.dynamicGlassBorder(waterOpacity) }

    val trackablePrayers = remember {
        listOf(
            PrayerType.FAJR,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xDD071A13), Color(0xEE04100B))))
                .background(glassBrush)
                .border(1.2.dp, glassBorder, RoundedCornerShape(26.dp))
                .testTag("prayer_stats_dialog"),
            color = Color.Transparent,
            contentColor = Color.White,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPrimary.copy(alpha = 0.35f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "إحصائيات الصلوات وقضاء الفوائت",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "متابعة الالتزام الأسبوعي والشهري وسجل الفوائت",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xD8E2E8F0)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_prayer_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Summary Cards Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = GoldAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$streakDays يوم",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldLight
                                )
                                Text(
                                    text = "سلسلة الالتزام",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xD8E2E8F0)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = EmeraldPrimary.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, EmeraldLight.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldLight
                                )
                                Text(
                                    text = "$totalLogged / $maxPossible صلاة",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (showMonthly) "آخر 30 يوم" else "آخر 7 أيام",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xD8E2E8F0)
                                )
                            }
                        }
                    }

                    // Toggle: Weekly vs Monthly
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !showMonthly,
                            onClick = { showMonthly = false },
                            label = {
                                Text(
                                    "أسبوعي (7 أيام)",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0x22FFFFFF),
                                labelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("stats_weekly_chip")
                        )
                        FilterChip(
                            selected = showMonthly,
                            onClick = { showMonthly = true },
                            label = {
                                Text(
                                    "شهري (30 يوم)",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0x22FFFFFF),
                                labelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("stats_monthly_chip")
                        )
                    }

                    // Native Canvas Bar Chart
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x2A0B241B),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (showMonthly) "سجل الالتزام لآخر 30 يوماً" else "سجل الالتزام لآخر 7 أيام",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "اللون الذهبي يعني إتمام الصلوات الخمس كاملة في اليوم ✨",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xD8E2E8F0)
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            if (activeStats.isEmpty()) {
                                Text(
                                    text = "ابدأ بتسجيل صلواتك اليوم لتظهر الإحصائيات هنا.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xD8E2E8F0),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp)
                                )
                            } else {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                ) {
                                    val count = activeStats.size
                                    val slotWidth = size.width / count.toFloat()
                                    val barWidth = (slotWidth * (if (showMonthly) 0.56f else 0.44f)).coerceAtLeast(3f)
                                    val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

                                    // Guide lines (0, 2.5, 5)
                                    for (g in 1..5) {
                                        val y = size.height - (g / 5f) * size.height
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.08f),
                                            start = Offset(0f, y),
                                            end = Offset(size.width, y),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }

                                    activeStats.forEachIndexed { idx, (_, value) ->
                                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                        // Background track
                                        drawRoundRect(
                                            color = Color.White.copy(alpha = 0.10f),
                                            topLeft = Offset(left, 0f),
                                            size = Size(barWidth, size.height),
                                            cornerRadius = corner
                                        )
                                        // Filled bar
                                        val ratio = (value.coerceIn(0, 5)) / 5f
                                        if (ratio > 0f) {
                                            val barHeight = (size.height * ratio).coerceAtLeast(6.dp.toPx())
                                            val top = size.height - barHeight
                                            val barColor = if (value >= 5) GoldAccent else EmeraldLight
                                            drawRoundRect(
                                                color = barColor,
                                                topLeft = Offset(left, top),
                                                size = Size(barWidth, barHeight),
                                                cornerRadius = corner
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (!showMonthly) {
                                        activeStats.forEach { (label, cnt) ->
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "$cnt/5",
                                                    fontSize = 10.sp,
                                                    color = if (cnt >= 5) GoldLight else Color(0xCCFFFFFF)
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "بداية: ${activeStats.firstOrNull()?.first ?: ""}",
                                            fontSize = 11.sp,
                                            color = Color(0xD8E2E8F0)
                                        )
                                        Text(
                                            text = "المنتصف",
                                            fontSize = 11.sp,
                                            color = Color(0xD8E2E8F0)
                                        )
                                        Text(
                                            text = "اليوم: ${activeStats.lastOrNull()?.first ?: ""}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldLight
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Qada (Missed Prayers) Tracker
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qada_tracker_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x2A0B241B),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "سجل قضاء الفوائت",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight
                                    )
                                    Text(
                                        text = "اضغط + لتسجيل صلاة فائتة و − بعد قضائها",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xD8E2E8F0)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (totalQada > 0) GoldAccent.copy(alpha = 0.25f) else EmeraldPrimary.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, if (totalQada > 0) GoldAccent else EmeraldLight)
                                ) {
                                    Text(
                                        text = if (totalQada > 0) "المتبقي: $totalQada" else "لا توجد فوائت ✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (totalQada > 0) GoldLight else EmeraldLight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            trackablePrayers.forEachIndexed { idx, pType ->
                                val count = qadaCounts[pType.name] ?: 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "صلاة ${pType.titleAr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onAdjustQada(pType, -1) },
                                            enabled = count > 0,
                                            modifier = Modifier.testTag("qada_minus_${pType.name}")
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (count > 0) EmeraldPrimary.copy(alpha = 0.45f) else Color(0x18FFFFFF),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "قضاء ${pType.titleAr}",
                                                    tint = if (count > 0) Color.White else Color(0x55FFFFFF),
                                                    modifier = Modifier.padding(6.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (count > 0) GoldLight else Color(0xCCFFFFFF),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(38.dp)
                                        )

                                        IconButton(
                                            onClick = { onAdjustQada(pType, 1) },
                                            modifier = Modifier.testTag("qada_plus_${pType.name}")
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = GoldAccent.copy(alpha = 0.25f),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "إضافة فائتة ${pType.titleAr}",
                                                    tint = GoldLight,
                                                    modifier = Modifier.padding(6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (idx < trackablePrayers.lastIndex) {
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
