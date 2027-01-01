package com.alsalah.hayat.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alsalah.hayat.data.model.AdhkarCategory
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.ui.components.GlassCard
import com.alsalah.hayat.ui.theme.*

@Composable
fun AdhkarScreen(
    prefs: AppPrefs,
    initialCategoryId: String? = null,
    onConsumeInitialCategory: () -> Unit = {}
) {
    val context = LocalContext.current
    val categories = remember { ContentRepository.getAdhkarCategories(context) }
    var selectedCategory by remember { mutableStateOf<AdhkarCategory?>(null) }

    LaunchedEffect(initialCategoryId) {
        if (initialCategoryId != null) {
            selectedCategory = categories.firstOrNull { it.id == initialCategoryId }
            onConsumeInitialCategory()
        }
    }

    val active = selectedCategory
    if (active == null) {
        AdhkarCategoryList(
            categories = categories,
            onSelect = { selectedCategory = it }
        )
    } else {
        AdhkarReaderView(
            category = active,
            prefs = prefs,
            onBack = { selectedCategory = null }
        )
    }
}

@Composable
private fun AdhkarCategoryList(
    categories: List<AdhkarCategory>,
    onSelect: (AdhkarCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "أذكار المسلم",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "حصن المسلم الكامل • عداد تفاعلي أوفلاين",
            fontSize = 12.sp,
            color = GoldAccent
        )
        Spacer(Modifier.height(14.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(categories) { _, cat ->
                GlassCard(
                    modifier = Modifier.clickable { onSelect(cat) },
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x2617C691)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat.id),
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = cat.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${cat.subtitle} • ${cat.items.size} أذكار",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = GoldAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdhkarReaderView(
    category: AdhkarCategory,
    prefs: AppPrefs,
    onBack: () -> Unit
) {
    val view = LocalView.current
    var fontSizeSp by remember { mutableFloatStateOf(prefs.readerFontSizeSp) }
    val remainingCounts = remember(category.id) {
        mutableStateListOf(*category.items.map { it.count }.toTypedArray())
    }
    val completedCount = remainingCounts.count { it == 0 }
    val progress = if (category.items.isNotEmpty()) completedCount.toFloat() / category.items.size else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = TextPrimary
                    )
                }
                Column {
                    Text(
                        text = category.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "$completedCount / ${category.items.size} مكتمل",
                        fontSize = 12.sp,
                        color = EmeraldAccent
                    )
                }
            }
            Row {
                IconButton(onClick = {
                    fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(16f)
                    prefs.readerFontSizeSp = fontSizeSp
                }) {
                    Text("أ-", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    fontSizeSp = (fontSizeSp + 2f).coerceAtMost(32f)
                    prefs.readerFontSizeSp = fontSizeSp
                }) {
                    Text("أ+", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    category.items.forEachIndexed { i, item -> remainingCounts[i] = item.count }
                }) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "إعادة", tint = GoldAccent)
                }
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = EmeraldAccent,
            trackColor = GlassSurface
        )

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(category.items) { index, item ->
                val remaining = remainingCounts[index]
                val done = remaining == 0
                GlassCard(
                    modifier = Modifier.clickable {
                        if (remaining > 0) {
                            remainingCounts[index] = remaining - 1
                            view.performHapticFeedback(
                                if (remaining - 1 == 0) HapticFeedbackConstants.LONG_PRESS
                                else HapticFeedbackConstants.CLOCK_TICK
                            )
                        }
                    },
                    fillColor = if (done) Color(0x1E17C691) else GlassSurface,
                    borderColor = if (done) Color(0x6617C691) else GlassBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.text,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.6f).sp,
                            color = if (done) TextSecondary else TextPrimary
                        )
                        if (item.virtue.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.virtue,
                                fontSize = 12.sp,
                                color = GoldAccent
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (done) "اكتمل الذكر ✓" else "اضغط على البطاقة للعدّ",
                                fontSize = 11.sp,
                                color = if (done) EmeraldAccent else TextMuted
                            )
                            Surface(
                                color = if (done) Color(0x3317C691) else Color(0x2ED4AF37),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (done) "تم (${item.count})" else "$remaining / ${item.count}",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (done) EmeraldAccent else GoldAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun categoryIcon(id: String) = when (id) {
    "morning" -> Icons.Rounded.WbSunny
    "evening" -> Icons.Rounded.NightsStay
    "after_prayer" -> Icons.Rounded.Mosque
    "sleep" -> Icons.Rounded.Bedtime
    "wakeup" -> Icons.Rounded.Alarm
    "mosque" -> Icons.Rounded.AccountBalance
    "home" -> Icons.Rounded.Home
    "food" -> Icons.Rounded.Restaurant
    "travel" -> Icons.Rounded.Flight
    "distress" -> Icons.Rounded.Spa
    else -> Icons.Rounded.AutoAwesome
}
