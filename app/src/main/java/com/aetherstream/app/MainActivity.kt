package com.aetherstream.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.aetherstream.app.ui.AetherRoot
import com.aetherstream.app.ui.AetherViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AetherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFEAEFF8),
                    secondary = Color(0xFF2F9BFF),
                    background = Color(0xFF0C111E),
                    surface = Color(0xFF171E2E),
                ),
            ) {
                AetherRoot(vm = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshWatchProgress()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            AetherApp.instance.cacheManager.enforceStreamCachePolicyAsync()
        }
    }
}
