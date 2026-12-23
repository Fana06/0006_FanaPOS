package com.fana06.fanapos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fana06.fanapos.ui.navigation.FanaPosRoot
import com.fana06.fanapos.ui.theme.FanaPOSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as FanaPosApp).container
        setContent {
            FanaPOSTheme {
                FanaPosRoot(container = appContainer)
            }
        }
    }
}
