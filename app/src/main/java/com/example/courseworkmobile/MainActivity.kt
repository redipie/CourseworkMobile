package com.example.courseworkmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.courseworkmobile.ui.navigation.WeatherNavHost
import com.example.courseworkmobile.ui.theme.CourseworkMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as WeatherApplication).container
        enableEdgeToEdge()
        setContent {
            CourseworkMobileTheme {
                WeatherNavHost(repository = appContainer.weatherRepository)
            }
        }
    }
}
