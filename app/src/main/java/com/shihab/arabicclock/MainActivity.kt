package com.shihab.arabicclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.shihab.arabicclock.data.SettingsRepository
import com.shihab.arabicclock.ui.ArabicClockApp
import com.shihab.arabicclock.widget.refreshWidgets
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository by lazy { SettingsRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ArabicClockApp(repository) }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { refreshWidgets(applicationContext) }
    }
}
