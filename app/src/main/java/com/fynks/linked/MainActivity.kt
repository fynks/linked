package com.fynks.linked

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.fynks.linked.ui.LinkedApp
import com.fynks.linked.ui.LinkedViewModel

/** One activity hosts the library, search, tools and all share intents. */
class MainActivity : ComponentActivity() {
    private val viewModel: LinkedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.onIntent(intent)
        }
        setContent {
            LinkedApp(viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.onIntent(intent)
    }
}
