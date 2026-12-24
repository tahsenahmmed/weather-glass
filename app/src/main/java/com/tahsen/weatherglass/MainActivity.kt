package com.tahsen.weatherglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tahsen.weatherglass.ui.WeatherGlassApp
import com.tahsen.weatherglass.ui.theme.WeatherGlassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherGlassTheme {
                WeatherGlassApp()
            }
        }
    }
}
