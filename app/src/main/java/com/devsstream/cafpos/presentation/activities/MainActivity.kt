package com.devsstream.cafpos.presentation.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.devsstream.cafpos.presentation.navigation.CafPosNavHost
import com.devsstream.cafpos.presentation.theme.CafPosTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CafPosTheme {
                CafPosNavHost()
            }
        }
    }
}
