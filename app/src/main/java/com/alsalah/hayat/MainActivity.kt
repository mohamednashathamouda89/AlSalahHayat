package com.alsalah.hayat

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import com.alsalah.hayat.alarm.PrayerAlarmScheduler
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.ui.components.GlassBackdrop
import com.alsalah.hayat.ui.screens.AdhkarScreen
import com.alsalah.hayat.ui.screens.HadithScreen
import com.alsalah.hayat.ui.screens.HomeScreen
import com.alsalah.hayat.ui.screens.SettingsScreen
import com.alsalah.hayat.ui.theme.AlSalahHayatTheme
import com.alsalah.hayat.ui.theme.EmeraldAccent
import com.alsalah.hayat.ui.theme.TextSecondary
import com.alsalah.hayat.widget.ScreenUnlockService
import com.alsalah.hayat.widget.WidgetUpdater

class MainActivity : ComponentActivity() {
    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permissions are optional; prayer times & widgets work either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = AppPrefs(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        PrayerAlarmScheduler.scheduleAll(this)
        WidgetUpdater.updateAll(this)
        if (prefs.screenOffListenerEnabled) {
            ScreenUnlockService.start(this)
        }

        setContent {
            AlSalahHayatTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MainScaffold(prefs = prefs)
                }
            }
        }
    }
}

@Composable
private fun MainScaffold(prefs: AppPrefs) {
    var tab by remember { mutableIntStateOf(0) }
    var pendingAdhkarCat by remember { mutableStateOf<String?>(null) }
    var showWidgetEditor by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf(com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS) }

    if (showWidgetEditor) {
        com.alsalah.hayat.ui.screens.WidgetEditorScreen(
            prefs = prefs,
            initialTarget = editorTarget,
            onBack = { showWidgetEditor = false }
        )
        return
    }

    val items = listOf(
        Triple(0, "الرئيسية", Icons.Rounded.Home),
        Triple(1, "الأحاديث", Icons.Rounded.MenuBook),
        Triple(2, "الأذكار", Icons.Rounded.AutoStories),
        Triple(3, "الويدجت", Icons.Rounded.Widgets)
    )

    GlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xCC061618),
                    contentColor = TextSecondary
                ) {
                    items.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = tab == idx,
                            onClick = { tab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldAccent,
                                selectedTextColor = EmeraldAccent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = Color(0x2B17C691)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (tab) {
                    0 -> HomeScreen(
                        prefs = prefs,
                        onOpenAdhkarCategory = { catId ->
                            pendingAdhkarCat = catId
                            tab = 2
                        },
                        onOpenSettings = {
                            editorTarget = com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS
                            showWidgetEditor = true
                        }
                    )
                    1 -> HadithScreen(prefs = prefs)
                    2 -> AdhkarScreen(
                        prefs = prefs,
                        initialCategoryId = pendingAdhkarCat,
                        onConsumeInitialCategory = { pendingAdhkarCat = null }
                    )
                    3 -> SettingsScreen(
                        prefs = prefs,
                        onOpenWidgetEditor = { target ->
                            editorTarget = target
                            showWidgetEditor = true
                        }
                    )
                }
            }
        }
    }
}
