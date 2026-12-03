package com.khatirdaricafe.pos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.khatirdaricafe.pos.ui.navigation.AppNavigation
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.KhatirdariCafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhatirdariCafeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CreamSurface
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
