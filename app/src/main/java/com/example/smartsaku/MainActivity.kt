package com.example.smartsaku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.smartsaku.ui.navigation.NavigationGraph
import com.example.smartsaku.ui.theme.SmartsakuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartsakuTheme {
                NavigationGraph()
            }
        }
    }
}