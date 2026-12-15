package com.shihab.arabicclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.shihab.arabicclock.ui.SettingsScreen
import com.shihab.arabicclock.ui.theme.ArabicClockTheme
import com.shihab.arabicclock.widget.TickScheduler

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        TickScheduler.scheduleIfNeeded(this)
        setContent {
            ArabicClockTheme {
                SettingsScreen()
            }
        }
    }
}
