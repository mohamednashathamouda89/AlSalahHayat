package com.alsalah.hayat.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.alsalah.hayat.alarm.PrayerAlarmScheduler
import com.alsalah.hayat.data.model.*
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.widget.HadithGlassRenderer
import com.alsalah.hayat.widget.ScreenUnlockService
import com.alsalah.hayat.widget.WidgetUpdater

private val EditorBg = Color(0xFF0E0E10)
private val EditorCard = Color(0xFF1A1A1D)
private val EditorDivider = Color(0xFF28282C)
private val OneUiBlue = Color(0xFF0A84FF)
private val EditorTextPrimary = Color(0xFFF5F5F7)
private val EditorTextSecondary = Color(0xFF9A9AA0)

private val ColorSwatches = listOf(
    0xFFFFFFFF.toInt(),
    0xFF0D2B27.toInt(),
    0xFF102A71.toInt(),
    0xFF2E1E6B.toInt(),
    0xFFD4AF37.toInt(),
    0xFF17C691.toInt(),
    0xFF000000.toInt()
)

@Composable
fun WidgetEditorScreen(
    prefs: AppPrefs,
    initialTarget: WidgetTarget = WidgetTarget.HADITH_GLASS,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTarget by remember { mutableStateOf(initialTarget) }
    var config by remember(selectedTarget) { mutableStateOf(prefs.loadWidgetDesign(selectedTarget)) }
    var rotationMode by remember { mutableStateOf(prefs.rotationMode) }
    var screenOffEnabled by remember { mutableStateOf(prefs.screenOffListenerEnabled) }
    var showCustomizePage by remember { mutableStateOf(false) }

    var showFillDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showHAlignDialog by remember { mutableStateOf(false) }
    var showVAlignDialog by remember { mutableStateOf(false) }
    var showIntervalDialog by remember { mutableStateOf(false) }
    var showShapeDialog by remember { mutableStateOf(false) }
    var showTapDialog by remember { mutableStateOf(false) }
    var showLiquidStyleDialog by remember { mutableStateOf(false) }
    var colorPickerTarget by remember { mutableStateOf<String?>(null) } // "bg" or "hl"

    var previewHadith by remember { mutableStateOf(ContentRepository.getCurrentHadith(context)) }

    // Detect which Hadith widgets are currently active on the user's screen
    val activeTargets = remember {
        val mgr = android.appwidget.AppWidgetManager.getInstance(context)
        val map = mapOf(
            WidgetTarget.HADITH_GLASS to com.alsalah.hayat.widget.HadithGlassWidgetProvider::class.java,
            WidgetTarget.HADITH_TALL to com.alsalah.hayat.widget.HadithTallWidgetProvider::class.java,
            WidgetTarget.HADITH_SQUARE to com.alsalah.hayat.widget.HadithSquareWidgetProvider::class.java,
            WidgetTarget.HADITH_LOCK to com.alsalah.hayat.widget.HadithLockWidgetProvider::class.java,
            WidgetTarget.HADITH_PILL to com.alsalah.hayat.widget.HadithPillWidgetProvider::class.java
        )
        map.filterValues { cls ->
            mgr.getAppWidgetIds(android.content.ComponentName(context, cls)).isNotEmpty()
        }.keys
    }

    fun applyAndSave(newConfig: WidgetDesignConfig) {
        config = newConfig
        prefs.saveWidgetDesign(newConfig, selectedTarget)
        WidgetUpdater.updateTarget(context, selectedTarget)
    }

    val isLockTarget = selectedTarget.isCompactDefault
    val previewW = when (selectedTarget) {
        WidgetTarget.HADITH_SQUARE -> 720
        WidgetTarget.HADITH_TALL -> 900
        WidgetTarget.HADITH_PILL -> 780
        WidgetTarget.HADITH_LOCK -> 980
        WidgetTarget.HADITH_GLASS -> 980
    }
    val previewH = when (selectedTarget) {
        WidgetTarget.HADITH_SQUARE -> 720
        WidgetTarget.HADITH_TALL -> 760
        WidgetTarget.HADITH_PILL -> 300
        WidgetTarget.HADITH_LOCK -> 360
        WidgetTarget.HADITH_GLASS -> 620
    }

    val previewBitmap = remember(config, previewHadith.id, selectedTarget) {
        HadithGlassRenderer.renderWidgetBitmap(
            hadith = previewHadith,
            config = config,
            widthPx = previewW,
            heightPx = previewH,
            includePreviewBackdrop = true,
            compactLockMode = isLockTarget,
            context = context
        ).asImageBitmap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EditorBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top App Bar showing clearly which widget is being edited
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = {
                        if (showCustomizePage) showCustomizePage = false else onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "رجوع",
                        tint = EditorTextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column {
                    Text(
                        text = if (showCustomizePage) "تخصيص • ${selectedTarget.shortLabelAr}" else selectedTarget.shortLabelAr,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditorTextPrimary
                    )
                    Text(
                        text = "أنت تعدّل: ${selectedTarget.fullLabelAr}",
                        fontSize = 11.sp,
                        color = OneUiBlue
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        previewHadith = ContentRepository.advanceHadith(context)
                        WidgetUpdater.updateAll(context)
                    }
                ) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "حديث آخر", tint = EditorTextPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(OneUiBlue)
                        .clickable {
                            prefs.saveWidgetDesign(config, selectedTarget)
                            WidgetUpdater.updateAll(context)
                            Toast.makeText(
                                context,
                                "تم حفظ «${selectedTarget.shortLabelAr}» وتحديث الويدجت ✓",
                                Toast.LENGTH_SHORT
                            ).show()
                            if (showCustomizePage) {
                                showCustomizePage = false
                            } else {
                                onBack()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "حفظ ورجوع",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Scrollable 5-Widget Target Switcher Strip (active widgets show a green dot!)
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(WidgetTarget.entries.size) { idx ->
                val target = WidgetTarget.entries[idx]
                val active = selectedTarget == target
                val isPlaced = activeTargets.contains(target)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) OneUiBlue else EditorCard)
                        .clickable { selectedTarget = target }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isPlaced) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color(0xFF17D39A))
                        )
                    }
                    Text(
                        text = target.shortLabelAr,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else EditorTextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Fixed Live Preview Hero Box matching the selected widget's real shape
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .padding(horizontal = 16.dp)
                .aspectRatio(previewW.toFloat() / previewH.toFloat(), matchHeightConstraintsFirst = true)
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(24.dp))
        ) {
            Image(
                bitmap = previewBitmap,
                contentDescription = "معاينة حية للويدجت",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(Modifier.height(12.dp))

        if (!showCustomizePage) {
            // === MAIN EDITOR PAGE (Screenshots 1, 2, 5, 6) ===
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Section: الخلفية
                item { SectionHeader("الخلفية") }
                item {
                    SettingsGroupCard {
                        SwitchRow("تفعيل", config.bgEnabled) {
                            applyAndSave(config.copy(bgEnabled = it))
                        }
                        GroupDivider()
                        DropdownValueRow("التعبئة", config.fillMode.labelAr) {
                            showFillDialog = true
                        }
                        GroupDivider()
                        ChevronRow("تخصيص") {
                            showCustomizePage = true
                        }
                    }
                }

                // Section: المحتوى
                item { SectionHeader("المحتوى") }
                item {
                    SettingsGroupCard {
                        DropdownValueRow("الخط", config.fontChoice.labelAr) {
                            showFontDialog = true
                        }
                        GroupDivider()
                        StepperRow(
                            label = "حجم الخط (%)",
                            value = config.fontSizePercent,
                            onDec = { applyAndSave(config.copy(fontSizePercent = (config.fontSizePercent - 5).coerceAtLeast(30))) },
                            onInc = { applyAndSave(config.copy(fontSizePercent = (config.fontSizePercent + 5).coerceAtMost(200))) }
                        )
                        GroupDivider()
                        DropdownValueRow("المحاذاة الأفقية", config.textHAlign.labelAr) {
                            showHAlignDialog = true
                        }
                        GroupDivider()
                        DropdownValueRow("المحاذاة العمودية", config.textVAlign.labelAr) {
                            showVAlignDialog = true
                        }
                        GroupDivider()
                        SwitchRow("إظهار «قَالَ رَسُولُ اللَّهِ ﷺ»", config.showProphetPrefix) {
                            applyAndSave(config.copy(showProphetPrefix = it))
                        }
                        GroupDivider()
                        SwitchRow("إظهار المصدر", config.showSource) {
                            applyAndSave(config.copy(showSource = it))
                        }
                        if (config.showSource) {
                            GroupDivider()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "مكان المصدر (أفقي: ${config.sourcePosX}%)",
                                        color = EditorTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "إعادة ضبط",
                                        color = OneUiBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable {
                                            applyAndSave(config.copy(sourcePosX = 6, sourcePosY = 82))
                                        }
                                    )
                                }
                                Slider(
                                    value = config.sourcePosX.toFloat(),
                                    onValueChange = {
                                        config = config.copy(sourcePosX = it.toInt())
                                    },
                                    onValueChangeFinished = {
                                        applyAndSave(config)
                                    },
                                    valueRange = 0f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = OneUiBlue,
                                        activeTrackColor = OneUiBlue,
                                        inactiveTrackColor = Color(0xFF3A3A40)
                                    )
                                )
                                Text(
                                    text = "مكان المصدر (رأسي: ${config.sourcePosY}%)",
                                    color = EditorTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Slider(
                                    value = config.sourcePosY.toFloat(),
                                    onValueChange = {
                                        config = config.copy(sourcePosY = it.toInt())
                                    },
                                    onValueChangeFinished = {
                                        applyAndSave(config)
                                    },
                                    valueRange = 0f..100f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = OneUiBlue,
                                        activeTrackColor = OneUiBlue,
                                        inactiveTrackColor = Color(0xFF3A3A40)
                                    )
                                )
                            }
                        }
                        GroupDivider()
                        DropdownValueRow("الفترة الزمنية", rotationMode.labelAr) {
                            showIntervalDialog = true
                        }
                        GroupDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("المكتبة الكاملة", color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    "متاحة مجاناً بالكامل بدون إعلانات أو اشتراك",
                                    color = EditorTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = true,
                                onCheckedChange = {},
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = OneUiBlue,
                                    checkedThumbColor = Color.White
                                )
                            )
                        }
                        GroupDivider()
                        ChevronRow("تخصيص") {
                            showCustomizePage = true
                        }
                    }
                }

                // Section: متقدم
                item { SectionHeader("متقدم") }
                item {
                    SettingsGroupCard {
                        SwitchRow("تفعيل", config.advancedEnabled) {
                            applyAndSave(config.copy(advancedEnabled = it))
                        }
                        GroupDivider()
                        StepperRow(
                            label = "الحشو الداخلي",
                            value = config.paddingPercent,
                            onDec = { applyAndSave(config.copy(paddingPercent = (config.paddingPercent - 1).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(paddingPercent = (config.paddingPercent + 1).coerceAtMost(25))) }
                        )
                        GroupDivider()
                        StepperRow(
                            label = "الزوايا",
                            value = config.cornersPercent,
                            onDec = { applyAndSave(config.copy(cornersPercent = (config.cornersPercent - 5).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(cornersPercent = (config.cornersPercent + 5).coerceAtMost(100))) }
                        )
                        GroupDivider()
                        DropdownValueRow("الشكل", config.shape.labelAr) {
                            showShapeDialog = true
                        }
                        GroupDivider()
                        DropdownValueRow("عند الضغط", config.tapAction.labelAr) {
                            showTapDialog = true
                        }
                    }
                }
            }
        } else {
            // === CUSTOMIZE SUB-PAGE (Screenshots 3, 4, 7) ===
            val ornamentThumbs = remember {
                (0..4).map { HadithGlassRenderer.renderOrnamentThumbnail(it, 130).asImageBitmap() }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Blur / Fill controls
                item { SectionHeader("التضبيب والخلفية") }
                item {
                    SettingsGroupCard {
                        ColorSwatchRow("اللون", config.bgColor) {
                            colorPickerTarget = "bg"
                        }
                        GroupDivider()
                        StepperRow(
                            label = "الشفافية",
                            value = config.blurOpacity,
                            onDec = { applyAndSave(config.copy(blurOpacity = (config.blurOpacity - 5).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(blurOpacity = (config.blurOpacity + 5).coerceAtMost(100))) }
                        )
                    }
                }

                // Ornament controls (5 selectable rosettes!)
                item { SectionHeader("الزخرفة") }
                item {
                    SettingsGroupCard {
                        SwitchRow("تفعيل", config.ornamentEnabled) {
                            applyAndSave(config.copy(ornamentEnabled = it))
                        }
                        GroupDivider()
                        DropdownValueRow("الشكل", "وردة إسلامية ${config.ornamentStyle + 1}") {
                            applyAndSave(config.copy(ornamentStyle = (config.ornamentStyle + 1) % 5))
                        }
                        GroupDivider()
                        StepperRow(
                            label = "الشفافية",
                            value = config.ornamentOpacity,
                            onDec = { applyAndSave(config.copy(ornamentOpacity = (config.ornamentOpacity - 5).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(ornamentOpacity = (config.ornamentOpacity + 5).coerceAtMost(100))) }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ornamentThumbs.forEachIndexed { idx, thumb ->
                                val selected = config.ornamentStyle == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF2B2B30))
                                        .border(
                                            width = if (selected) 2.dp else 0.5.dp,
                                            color = if (selected) Color.White else Color(0x33FFFFFF),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            applyAndSave(config.copy(ornamentStyle = idx, ornamentEnabled = true))
                                        }
                                ) {
                                    Image(
                                        bitmap = thumb,
                                        contentDescription = "زخرفة ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // Liquid Glass controls
                item { SectionHeader("الزجاج السائل (Liquid Glass)") }
                item {
                    SettingsGroupCard {
                        SwitchRow("تفعيل", config.glassEnabled) {
                            applyAndSave(config.copy(glassEnabled = it))
                        }
                        GroupDivider()
                        DropdownValueRow("النمط", config.liquidMode.labelAr) {
                            showLiquidStyleDialog = true
                        }
                        GroupDivider()
                        StepperRow(
                            label = "الشفافية",
                            value = config.glassOpacity,
                            onDec = { applyAndSave(config.copy(glassOpacity = (config.glassOpacity - 10).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(glassOpacity = (config.glassOpacity + 10).coerceAtMost(100))) }
                        )
                        GroupDivider()
                        ColorSwatchRow("لون اللمعة", config.highlightColor) {
                            colorPickerTarget = "hl"
                        }
                        GroupDivider()
                        StepperRow(
                            label = "قوة اللمعة",
                            value = config.highlightStrength,
                            onDec = { applyAndSave(config.copy(highlightStrength = (config.highlightStrength - 10).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(highlightStrength = (config.highlightStrength + 10).coerceAtMost(100))) }
                        )
                        GroupDivider()
                        StepperRow(
                            label = "سمك الإطار",
                            value = config.highlightThickness,
                            onDec = { applyAndSave(config.copy(highlightThickness = (config.highlightThickness - 10).coerceAtLeast(0))) },
                            onInc = { applyAndSave(config.copy(highlightThickness = (config.highlightThickness + 10).coerceAtMost(100))) }
                        )
                    }
                }
            }
        }
    }

    // === FROSTED FILL DROPDOWN MODAL (Screenshot 8!) ===
    if (showFillDialog) {
        FrostedOptionDialog(
            title = null,
            options = WidgetFillMode.entries.map { it.labelAr to (config.fillMode == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(fillMode = WidgetFillMode.entries[idx]))
                showFillDialog = false
            },
            onDismiss = { showFillDialog = false }
        )
    }

    if (showFontDialog) {
        Dialog(onDismissRequest = { showFontDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color(0x38FFFFFF))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xF515224A), Color(0xF7121318))
                            )
                        )
                ) {
                    Text(
                        text = "اختر الخط العربي (${ArabicFontChoice.entries.size} خط)",
                        color = EditorTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                    HorizontalDivider(color = Color(0x1FFFFFFF))
                    LazyColumn {
                        items(ArabicFontChoice.entries.size) { idx ->
                            val choice = ArabicFontChoice.entries[idx]
                            val selected = config.fontChoice == choice
                            val sampleFamily = remember(choice.key) {
                                FontFamily(HadithGlassRenderer.loadTypeface(context, choice))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        applyAndSave(config.copy(fontChoice = choice))
                                        showFontDialog = false
                                    }
                                    .padding(horizontal = 20.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = choice.labelAr,
                                        color = if (selected) OneUiBlue else Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = "قَالَ رَسُولُ اللَّهِ ﷺ",
                                        fontFamily = sampleFamily,
                                        color = Color(0xFFDCE6FF),
                                        fontSize = 18.sp
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = OneUiBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (idx < ArabicFontChoice.entries.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    thickness = 0.6.dp,
                                    color = Color(0x1AFFFFFF)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHAlignDialog) {
        FrostedOptionDialog(
            title = "المحاذاة الأفقية للنص",
            options = TextHAlign.entries.map { it.labelAr to (config.textHAlign == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(textHAlign = TextHAlign.entries[idx]))
                showHAlignDialog = false
            },
            onDismiss = { showHAlignDialog = false }
        )
    }

    if (showVAlignDialog) {
        FrostedOptionDialog(
            title = "المحاذاة العمودية للنص",
            options = TextVAlign.entries.map { it.labelAr to (config.textVAlign == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(textVAlign = TextVAlign.entries[idx]))
                showVAlignDialog = false
            },
            onDismiss = { showVAlignDialog = false }
        )
    }

    if (showIntervalDialog) {
        FrostedOptionDialog(
            title = "معدل تغيير الحديث",
            options = RotationMode.entries.map { it.labelAr to (rotationMode == it) },
            onSelect = { idx ->
                val mode = RotationMode.entries[idx]
                rotationMode = mode
                prefs.rotationMode = mode
                val enableUnlock = mode == RotationMode.ON_UNLOCK
                screenOffEnabled = enableUnlock
                prefs.screenOffListenerEnabled = enableUnlock
                if (enableUnlock) ScreenUnlockService.start(context) else ScreenUnlockService.stop(context)
                PrayerAlarmScheduler.scheduleHadithRotation(context)
                showIntervalDialog = false
            },
            onDismiss = { showIntervalDialog = false }
        )
    }

    if (showShapeDialog) {
        FrostedOptionDialog(
            title = "شكل الإطار",
            options = WidgetShape.entries.map { it.labelAr to (config.shape == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(shape = WidgetShape.entries[idx]))
                showShapeDialog = false
            },
            onDismiss = { showShapeDialog = false }
        )
    }

    if (showTapDialog) {
        FrostedOptionDialog(
            title = "الإجراء عند الضغط",
            options = WidgetTapAction.entries.map { it.labelAr to (config.tapAction == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(tapAction = WidgetTapAction.entries[idx]))
                showTapDialog = false
            },
            onDismiss = { showTapDialog = false }
        )
    }

    if (showLiquidStyleDialog) {
        FrostedOptionDialog(
            title = "نمط الزجاج السائل",
            options = LiquidGlassMode.entries.map { it.labelAr to (config.liquidMode == it) },
            onSelect = { idx ->
                applyAndSave(config.copy(liquidMode = LiquidGlassMode.entries[idx]))
                showLiquidStyleDialog = false
            },
            onDismiss = { showLiquidStyleDialog = false }
        )
    }

    val target = colorPickerTarget
    if (target != null) {
        Dialog(onDismissRequest = { colorPickerTarget = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xEE181B26),
                border = BorderStroke(1.dp, Color(0x33FFFFFF))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (target == "bg") "اختر لون الخلفية" else "اختر لون اللمعة",
                        color = EditorTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ColorSwatches.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(c))
                                    .border(2.dp, Color.White, CircleShape)
                                    .clickable {
                                        if (target == "bg") {
                                            applyAndSave(config.copy(bgColor = c))
                                        } else {
                                            applyAndSave(config.copy(highlightColor = c))
                                        }
                                        colorPickerTarget = null
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = EditorTextSecondary,
        modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = EditorCard,
        content = { Column(content = content) }
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.7.dp,
        color = EditorDivider
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = OneUiBlue,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF3A3A40),
                uncheckedThumbColor = Color(0xFFDADAE0)
            )
        )
    }
}

@Composable
private fun DropdownValueRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = OneUiBlue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = OneUiBlue, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ChevronRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = EditorTextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StepperRow(label: String, value: Int, onDec: () -> Unit, onInc: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B2B30))
                    .clickable(onClick = onDec),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "نقص", tint = EditorTextPrimary, modifier = Modifier.size(16.dp))
            }
            Text(
                text = value.toString(),
                color = EditorTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B2B30))
                    .clickable(onClick = onInc),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "زيادة", tint = EditorTextPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(label: String, colorInt: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = EditorTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(colorInt))
                .border(2.dp, Color.White, CircleShape)
        )
    }
}

@Composable
private fun FrostedOptionDialog(
    title: String?,
    options: List<Pair<String, Boolean>>,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Color(0x38FFFFFF))
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xF015224A), Color(0xF2121318))
                        )
                    )
                    .padding(vertical = 8.dp)
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        color = EditorTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                    HorizontalDivider(color = Color(0x1FFFFFFF))
                }
                options.forEachIndexed { idx, (label, selected) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(idx) }
                            .padding(horizontal = 22.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (idx < options.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            thickness = 0.6.dp,
                            color = Color(0x1AFFFFFF)
                        )
                    }
                }
            }
        }
    }
}
