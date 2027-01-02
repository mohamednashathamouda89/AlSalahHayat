package com.alsalah.hayat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alsalah.hayat.data.model.DayPrayerSchedule
import com.alsalah.hayat.data.model.Hadith
import com.alsalah.hayat.data.prayer.PrayerTimesCalculator
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.ui.components.GlassCard
import com.alsalah.hayat.ui.components.shareText
import com.alsalah.hayat.ui.theme.*
import com.alsalah.hayat.widget.WidgetUpdater
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    prefs: AppPrefs,
    onOpenAdhkarCategory: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var currentHadith by remember { mutableStateOf(ContentRepository.getCurrentHadith(context)) }
    var isFav by remember { mutableStateOf(prefs.favoriteHadithIds.contains(currentHadith.id)) }
    var isResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            isResumed = event == androidx.lifecycle.Lifecycle.Event.ON_RESUME ||
                event == androidx.lifecycle.Lifecycle.Event.ON_START
            if (isResumed) now = System.currentTimeMillis()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Ticks ONLY while the screen is actually visible & resumed (0% CPU in background!)
    LaunchedEffect(isResumed) {
        while (isResumed) {
            delay(1000L)
            now = System.currentTimeMillis()
        }
    }

    // Recalculate astronomical prayer schedule once per minute (not every second)
    val currentMinute = now / 60_000L
    val baseSchedule: DayPrayerSchedule = remember(currentMinute, prefs.cityName, prefs.calcMethod) {
        PrayerTimesCalculator.calculateDay(
            lat = prefs.cityLat,
            lon = prefs.cityLon,
            tzId = prefs.cityTz,
            method = prefs.calcMethod,
            cityName = prefs.cityName,
            offsets = prefs.getAllOffsets(),
            nowMillis = now
        )
    }
    val remainingMillis = (baseSchedule.nextPrayer.epochMillis - now).coerceAtLeast(0L)
    val schedule = baseSchedule.copy(remainingMillis = remainingMillis)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "الصلاة حياة",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${schedule.cityName} • ${schedule.hijriDate}",
                        fontSize = 13.sp,
                        color = GoldAccent
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GlassSurface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "الإعدادات",
                        tint = TextPrimary
                    )
                }
            }
        }

        // Next Prayer Hero Glass Card
        item {
            GlassCard(
                fillColor = Color(0x2217C691),
                borderColor = Color(0x4D17C691)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "الصلاة القادمة",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = schedule.nextPrayer.nameAr,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Surface(
                            color = Color(0x33D4AF37),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = schedule.nextPrayer.timeFormatted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoldAccent
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "متبقي ${PrayerTimesCalculator.formatCountdown(schedule.remainingMillis)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = EmeraldAccent
                    )
                    Spacer(Modifier.height(14.dp))

                    // Prayer times row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        schedule.entries.forEach { entry ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (entry.isNext) Color(0x3317C691) else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = entry.nameAr,
                                    fontSize = 11.sp,
                                    color = if (entry.isNext) EmeraldAccent else TextSecondary,
                                    fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = entry.timeFormatted.replace(" ص", "").replace(" م", ""),
                                    fontSize = 12.sp,
                                    color = if (entry.isNext) TextPrimary else TextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Hadith Glass Card
        item {
            FeaturedHadithCard(
                hadith = currentHadith,
                isFav = isFav,
                onNext = {
                    val next = ContentRepository.advanceHadith(context)
                    currentHadith = next
                    isFav = prefs.favoriteHadithIds.contains(next.id)
                    WidgetUpdater.updateAll(context)
                },
                onToggleFav = {
                    isFav = prefs.toggleFavoriteHadith(currentHadith.id)
                    WidgetUpdater.updateAll(context)
                },
                onShare = {
                    shareText(context, "«${currentHadith.text}»\n(${currentHadith.source})")
                }
            )
        }

        // Quick Adhkar Shortcuts
        item {
            Text(
                text = "أذكار سريعة",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAdhkarTile(
                        title = "أذكار الصباح",
                        subtitle = "تحصين وبركة",
                        icon = Icons.Rounded.WbSunny,
                        tint = GoldAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarCategory("morning") }
                    )
                    QuickAdhkarTile(
                        title = "أذكار المساء",
                        subtitle = "سكينة وحفظ",
                        icon = Icons.Rounded.NightsStay,
                        tint = EmeraldAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarCategory("evening") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAdhkarTile(
                        title = "بعد الصلاة",
                        subtitle = "تسبيح واستغفار",
                        icon = Icons.Rounded.Mosque,
                        tint = EmeraldAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarCategory("after_prayer") }
                    )
                    QuickAdhkarTile(
                        title = "أذكار النوم",
                        subtitle = "طمأنينة الليل",
                        icon = Icons.Rounded.Bedtime,
                        tint = GoldAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenAdhkarCategory("sleep") }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedHadithCard(
    hadith: Hadith,
    isFav: Boolean,
    onNext: () -> Unit,
    onToggleFav: () -> Unit,
    onShare: () -> Unit
) {
    GlassCard {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0x2B17C691),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "حديث • ${hadith.category}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldAccent
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onToggleFav, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "مفضلة",
                            tint = if (isFav) GoldAccent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "مشاركة",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "حديث آخر",
                            tint = EmeraldAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "«${hadith.text}»",
                fontSize = 19.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Start
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${hadith.source} • ${hadith.narrator}",
                fontSize = 12.sp,
                color = GoldAccent
            )
        }
    }
}

@Composable
private fun QuickAdhkarTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(subtitle, fontSize = 11.sp, color = TextSecondary)
            }
        }
    }
}
