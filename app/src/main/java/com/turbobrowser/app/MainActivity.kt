package com.turbobrowser.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.turbobrowser.app.ui.TurboRoot
import com.turbobrowser.app.ui.theme.TurboTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TurboApp
        setContent {
            val settings by app.container.settings.flow.collectAsState(initial = com.turbobrowser.app.data.datastore.AppSettings())
            TurboTheme(darkTheme = settings.darkTheme) {
                TurboRoot(app = app)
            }
        }
    }
}
