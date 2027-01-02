package com.alsalah.hayat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alsalah.hayat.alarm.PrayerAlarmScheduler
import com.alsalah.hayat.data.model.CalculationMethod
import com.alsalah.hayat.data.model.GlassStyle
import com.alsalah.hayat.data.model.RotationMode
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.ui.components.GlassCard
import com.alsalah.hayat.ui.theme.*
import com.alsalah.hayat.widget.ScreenUnlockService
import com.alsalah.hayat.widget.WidgetUpdater

@Composable
fun SettingsScreen(
    prefs: AppPrefs,
    onOpenWidgetEditor: (com.alsalah.hayat.data.model.WidgetTarget) -> Unit = {}
) {
    val context = LocalContext.current
    val cities = remember { ContentRepository.getCities(context) }

    var glassStyle by remember { mutableStateOf(prefs.glassStyle) }
    var rotationMode by remember { mutableStateOf(prefs.rotationMode) }
    var screenOffEnabled by remember { mutableStateOf(prefs.screenOffListenerEnabled) }
    var cityName by remember { mutableStateOf(prefs.cityName) }
    var calcMethod by remember { mutableStateOf(prefs.calcMethod) }
    var adhanEnabled by remember { mutableStateOf(prefs.adhanEnabled) }
    var adhkarReminders by remember { mutableStateOf(prefs.adhkarRemindersEnabled) }

    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    val previewHadith = remember { ContentRepository.getCurrentHadith(context) }

    // Detect currently placed Hadith widgets on the user's Home Screen / Lock Screen
    val activeWidgets = remember {
        val mgr = android.appwidget.AppWidgetManager.getInstance(context)
        val mappings = listOf(
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS to com.alsalah.hayat.widget.HadithGlassWidgetProvider::class.java,
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_TALL to com.alsalah.hayat.widget.HadithTallWidgetProvider::class.java,
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_SQUARE to com.alsalah.hayat.widget.HadithSquareWidgetProvider::class.java,
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_LOCK to com.alsalah.hayat.widget.HadithLockWidgetProvider::class.java,
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_PILL to com.alsalah.hayat.widget.HadithPillWidgetProvider::class.java
        )
        mappings.mapNotNull { (target, cls) ->
            val ids = mgr.getAppWidgetIds(android.content.ComponentName(context, cls))
            if (ids.isEmpty()) null else {
                val opts = mgr.getAppWidgetOptions(ids.first())
                val w = opts.getInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, target.defaultWDp)
                val h = opts.getInt(android.appwidget.AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, target.defaultHDp)
                Triple(target, ids.size, "${w}×${h} dp")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الويدجت والإعدادات",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "مخصص لـ Samsung S24 Ultra (OneUI) باستهلاك بطارية شبه صفر",
                fontSize = 12.sp,
                color = GoldAccent
            )
        }

        // Active Placed Widgets Section
        item {
            GlassCard(
                fillColor = Color(0x1E0A84FF),
                borderColor = Color(0x4D0A84FF)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (activeWidgets.isNotEmpty())
                            "الويدجت المفعّلة حالياً على شاشتك (${activeWidgets.size})"
                        else
                            "اختر ويدجت لتعديله",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (activeWidgets.isNotEmpty()) {
                        activeWidgets.forEach { (target, count, sizeLabel) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                                    .clickable { onOpenWidgetEditor(target) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = target.shortLabelAr + if (count > 1) " ($count)" else "",
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "مفعّل • المقاس الحالي: $sizeLabel",
                                        color = EmeraldAccent,
                                        fontSize = 11.sp
                                    )
                                }
                                Surface(
                                    color = Color(0xFF0A84FF),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "تعديل",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "أضف أي ويدجت من قائمة الويدجت على شاشة موبايلك، أو اضغط الزر بالأسفل لفتح المحرر.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Open Full Liquid Glass Widget Editor Button
        item {
            Button(
                onClick = {
                    onOpenWidgetEditor(activeWidgets.firstOrNull()?.first ?: com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF))
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "محرر الزجاج السائل وزخارف الويدجت",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Live Glass Widget Preview
        item {
            val previewFill = when (glassStyle) {
                GlassStyle.DARK -> Color(0xC40A2226)
                GlassStyle.EMERALD -> Color(0xCC0D3830)
                GlassStyle.LIGHT -> Color(0xD8F4F8F7)
                GlassStyle.TRANSPARENT -> Color(0x66000000)
            }
            val previewBorder = if (glassStyle == GlassStyle.EMERALD) Color(0x66D4AF37) else GlassBorder
            val previewText = if (glassStyle == GlassStyle.LIGHT) Color(0xFF0D1D1F) else TextPrimary
            val previewSub = if (glassStyle == GlassStyle.LIGHT) Color(0xFF3B5250) else TextSecondary

            GlassCard(fillColor = previewFill, borderColor = previewBorder) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0x2E17C691),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "معاينة الويدجت • ${previewHadith.category}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                color = EmeraldAccent
                            )
                        }
                        Text("الصلاة حياة", fontSize = 11.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = previewHadith.text,
                        fontSize = 15.sp,
                        lineHeight = 25.sp,
                        color = previewText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = previewHadith.source,
                        fontSize = 11.sp,
                        color = previewSub
                    )
                }
            }
        }

        // Glass Style Picker
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("شكل الزجاج للويدجت", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassStyle.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { style ->
                                    FilterChip(
                                        selected = glassStyle == style,
                                        onClick = {
                                            glassStyle = style
                                            prefs.glassStyle = style
                                            WidgetUpdater.updateAll(context)
                                        },
                                        label = { Text(style.labelAr, fontSize = 12.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0x3317C691),
                                            selectedLabelColor = EmeraldAccent,
                                            containerColor = Color(0x14FFFFFF),
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Battery-Friendly Rotation Settings
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.BatterySaver, contentDescription = null, tint = EmeraldAccent)
                        Text("تغيير الحديث التلقائي (موفّر للبطارية)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تبديل مع كل قفل للشاشة (خدمة خلفية)", fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                            Text(
                                "اتركه مغلقاً لأقل استهلاك للبطارية (~0%) واستخدم التحديث اليدوي أو كل ساعة/يوم",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = screenOffEnabled,
                            onCheckedChange = { enabled ->
                                screenOffEnabled = enabled
                                prefs.screenOffListenerEnabled = enabled
                                if (enabled) ScreenUnlockService.start(context)
                                else ScreenUnlockService.stop(context)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent)
                        )
                    }
                    HorizontalDivider(color = GlassBorder)
                    Text("مؤقت احتياطي إضافي (اختياري):", fontSize = 12.sp, color = TextSecondary)
                    RotationMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    rotationMode = mode
                                    prefs.rotationMode = mode
                                    PrayerAlarmScheduler.scheduleHadithRotation(context)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = rotationMode == mode,
                                onClick = {
                                    rotationMode = mode
                                    prefs.rotationMode = mode
                                    PrayerAlarmScheduler.scheduleHadithRotation(context)
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldAccent)
                            )
                            Text(mode.labelAr, fontSize = 13.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Prayer Times & Notifications Settings
        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("مواقيت الصلاة والتنبيهات", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCityDialog = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("المدينة", fontSize = 14.sp, color = TextPrimary)
                            Text(cityName, fontSize = 12.sp, color = GoldAccent)
                        }
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = TextSecondary)
                    }

                    HorizontalDivider(color = GlassBorder)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMethodDialog = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("طريقة الحساب", fontSize = 14.sp, color = TextPrimary)
                            Text(calcMethod.labelAr, fontSize = 12.sp, color = GoldAccent)
                        }
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = TextSecondary)
                    }

                    HorizontalDivider(color = GlassBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("تنبيهات الأذان الدقيقة", fontSize = 14.sp, color = TextPrimary)
                        Switch(
                            checked = adhanEnabled,
                            onCheckedChange = {
                                adhanEnabled = it
                                prefs.adhanEnabled = it
                                PrayerAlarmScheduler.scheduleAll(context)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("تذكير أذكار الصباح والمساء", fontSize = 14.sp, color = TextPrimary)
                        Switch(
                            checked = adhkarReminders,
                            onCheckedChange = {
                                adhkarReminders = it
                                prefs.adhkarRemindersEnabled = it
                                PrayerAlarmScheduler.scheduleAll(context)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldAccent)
                        )
                    }
                }
            }
        }

        // Samsung S24 Ultra OneUI Guide
        item {
            GlassCard(
                fillColor = Color(0x1FD4AF37),
                borderColor = Color(0x4DD4AF37)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "طريقة إضافة الويدجت على شاشة القفل (S24 Ultra)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = "1. اضغط مطوّلاً على شاشة القفل → اضغط أسفل الساعة (Widgets) → اختر «حديث شاشة القفل (OneUI)».",
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "2. للبطاقة الزجاجية الكبيرة: افتح تطبيق Samsung Good Lock → LockStar → أضف ويدجت «حديث زجاجي» وحرّكه في أي مكان.",
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "3. لضمان عدم إيقاف التبديل: إعدادات الهاتف ← التطبيقات ← الصلاة حياة ← البطارية ← غير مقيّد (Unrestricted).",
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = Color(0xFF0B2124),
            title = { Text("اختر المدينة", color = TextPrimary) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(cities.size) { i ->
                        val c = cities[i]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    cityName = c.name
                                    prefs.cityName = c.name
                                    prefs.cityLat = c.lat
                                    prefs.cityLon = c.lon
                                    prefs.cityTz = c.tz
                                    val m = CalculationMethod.fromKey(c.method)
                                    calcMethod = m
                                    prefs.calcMethod = m
                                    PrayerAlarmScheduler.scheduleAll(context)
                                    WidgetUpdater.updateAll(context)
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(c.name, color = TextPrimary, fontSize = 15.sp)
                            Text(c.country, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("إغلاق", color = EmeraldAccent)
                }
            }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            containerColor = Color(0xFF0B2124),
            title = { Text("طريقة حساب مواقيت الصلاة", color = TextPrimary) },
            text = {
                Column {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    calcMethod = method
                                    prefs.calcMethod = method
                                    PrayerAlarmScheduler.scheduleAll(context)
                                    WidgetUpdater.updateAll(context)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = calcMethod == method,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldAccent)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(method.labelAr, color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) {
                    Text("إغلاق", color = EmeraldAccent)
                }
            }
        )
    }
}
