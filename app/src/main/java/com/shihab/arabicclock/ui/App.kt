package com.shihab.arabicclock.ui

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.SettingsRepository
import com.shihab.arabicclock.ui.screens.CalendarScreen
import com.shihab.arabicclock.ui.screens.CustomizeScreen
import com.shihab.arabicclock.ui.screens.HomeScreen
import com.shihab.arabicclock.ui.screens.SettingsScreen
import com.shihab.arabicclock.ui.screens.WidgetsScreen
import com.shihab.arabicclock.ui.theme.ArabicClockTheme
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.ui.theme.isDarkTheme
import com.shihab.arabicclock.widget.refreshWidgets
import com.shihab.arabicclock.widget.requestPinWidget
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

enum class Tab { Home, Widgets, Customize, Calendar, Settings }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArabicClockApp(repository: SettingsRepository) {
    val settings by repository.settings.collectAsStateWithLifecycle(initialValue = ClockSettings())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }

    // One ticker for the whole app: every second when seconds are shown, otherwise every five
    // seconds so the minute flips close to the real minute without waking the CPU constantly.
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(settings.showSeconds) {
        while (true) {
            now = LocalDateTime.now()
            val wait = if (settings.showSeconds) {
                1000L - System.currentTimeMillis() % 1000L
            } else {
                5000L
            }
            delay(wait)
        }
    }

    val update: (ClockSettings) -> Unit = { next ->
        scope.launch {
            repository.save(next)
            refreshWidgets(context)
        }
    }

    ArabicClockTheme(settings = settings) {
        val strings = LocalStrings.current
        val view = LocalView.current
        val dark = isDarkTheme(settings)
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                ShortNavigationBar {
                    ShortNavigationBarItem(
                        selected = tab == Tab.Home,
                        onClick = { tab = Tab.Home },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        label = { Text(strings.tabHome) },
                    )
                    ShortNavigationBarItem(
                        selected = tab == Tab.Widgets,
                        onClick = { tab = Tab.Widgets },
                        icon = { Icon(Icons.Rounded.Widgets, contentDescription = null) },
                        label = { Text(strings.tabWidgets) },
                    )
                    ShortNavigationBarItem(
                        selected = tab == Tab.Customize,
                        onClick = { tab = Tab.Customize },
                        icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                        label = { Text(strings.tabCustomize) },
                    )
                    ShortNavigationBarItem(
                        selected = tab == Tab.Calendar,
                        onClick = { tab = Tab.Calendar },
                        icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        label = { Text(strings.tabCalendar) },
                    )
                    ShortNavigationBarItem(
                        selected = tab == Tab.Settings,
                        onClick = { tab = Tab.Settings },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text(strings.tabSettings) },
                    )
                }
            },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                // Keep the reading column comfortable on tablets and foldables.
                val contentWidth = if (maxWidth > 840.dp) 720.dp else maxWidth
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Box(modifier = Modifier.widthIn(max = contentWidth).fillMaxHeight()) {
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val forward = targetState.ordinal > initialState.ordinal
                                val direction = if (forward) 1 else -1
                                (
                                    fadeIn(tween(220)) +
                                        slideInHorizontally(tween(260)) { width -> direction * width / 12 }
                                    ).togetherWith(
                                    fadeOut(tween(160)) +
                                        slideOutHorizontally(tween(220)) { width -> -direction * width / 12 },
                                )
                            },
                            label = "tabContent",
                        ) { current ->
                            when (current) {
                                Tab.Home -> HomeScreen(
                                    settings = settings,
                                    now = now,
                                    onOpenCustomize = { tab = Tab.Customize },
                                    onOpenWidgets = { tab = Tab.Widgets },
                                    onAddWidget = {
                                        val added = requestPinWidget(context, settings.widgetFace)
                                        Toast.makeText(
                                            context,
                                            if (added) strings.widgetAdded else strings.widgetPinUnsupported,
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    },
                                )
                                Tab.Widgets -> WidgetsScreen(
                                    settings = settings,
                                    now = now,
                                    onSelectFace = { update(settings.copy(widgetFace = it)) },
                                )
                                Tab.Customize -> CustomizeScreen(
                                    settings = settings,
                                    now = now,
                                    onUpdate = update,
                                )
                                Tab.Calendar -> CalendarScreen(settings = settings)
                                Tab.Settings -> SettingsScreen(
                                    settings = settings,
                                    onUpdate = update,
                                    onRefreshWidgets = {
                                        scope.launch { refreshWidgets(context) }
                                        Toast.makeText(context, strings.widgetAdded, Toast.LENGTH_SHORT).show()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
