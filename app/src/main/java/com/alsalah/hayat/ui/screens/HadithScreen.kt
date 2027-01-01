package com.alsalah.hayat.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.ui.components.GlassCard
import com.alsalah.hayat.ui.components.shareText
import com.alsalah.hayat.ui.theme.*
import com.alsalah.hayat.widget.WidgetUpdater

@Composable
fun HadithScreen(prefs: AppPrefs) {
    val context = LocalContext.current
    val allHadiths = remember { ContentRepository.getHadiths(context) }
    val categories = remember { listOf("المفضلة") + ContentRepository.getHadithCategories(context) }

    var selectedCat by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var favIds by remember { mutableStateOf(prefs.favoriteHadithIds) }
    var activeWidgetCat by remember { mutableStateOf(prefs.selectedHadithCategory) }

    val filtered = remember(selectedCat, searchQuery, favIds) {
        allHadiths.filter { h ->
            val catMatch = when (selectedCat) {
                "الكل" -> true
                "المفضلة" -> favIds.contains(h.id)
                else -> h.category == selectedCat
            }
            val queryMatch = searchQuery.isBlank() ||
                h.text.contains(searchQuery, ignoreCase = true) ||
                h.source.contains(searchQuery, ignoreCase = true) ||
                h.category.contains(searchQuery, ignoreCase = true)
            catMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "مكتبة الأحاديث",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${allHadiths.size} حديث صحيح أوفلاين بدون إعلانات",
                    fontSize = 12.sp,
                    color = GoldAccent
                )
            }
            if (selectedCat != "المفضلة") {
                AssistChip(
                    onClick = {
                        prefs.selectedHadithCategory = selectedCat
                        prefs.currentHadithIndex = 0
                        activeWidgetCat = selectedCat
                        WidgetUpdater.updateAll(context)
                    },
                    label = {
                        Text(
                            if (activeWidgetCat == selectedCat) "مفعّل بالويدجت" else "اعرض بالويدجت",
                            fontSize = 11.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (activeWidgetCat == selectedCat) Icons.Rounded.CheckCircle else Icons.Rounded.Widgets,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = if (activeWidgetCat == selectedCat) EmeraldAccent else TextPrimary,
                        leadingIconContentColor = if (activeWidgetCat == selectedCat) EmeraldAccent else GoldAccent
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث في الأحاديث أو المصدر...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldAccent,
                unfocusedBorderColor = GlassBorder,
                focusedContainerColor = GlassSurface,
                unfocusedContainerColor = GlassSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    label = { Text(cat, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0x3317C691),
                        selectedLabelColor = EmeraldAccent,
                        containerColor = GlassSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (selectedCat == "المفضلة") "لا توجد أحاديث في المفضلة بعد" else "لا توجد نتائج مطابقة للبحث",
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { hadith ->
                    val isFav = favIds.contains(hadith.id)
                    GlassCard(cornerRadius = 18.dp) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = Color(0x2217C691),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = hadith.category,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        fontSize = 11.sp,
                                        color = EmeraldAccent
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            prefs.toggleFavoriteHadith(hadith.id)
                                            favIds = prefs.favoriteHadithIds
                                            WidgetUpdater.updateAll(context)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "مفضلة",
                                            tint = if (isFav) GoldAccent else TextSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { shareText(context, "«${hadith.text}»\n(${hadith.source})") },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Share,
                                            contentDescription = "مشاركة",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "«${hadith.text}»",
                                fontSize = 17.sp,
                                lineHeight = 29.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${hadith.source} • ${hadith.narrator}",
                                fontSize = 12.sp,
                                color = GoldAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
