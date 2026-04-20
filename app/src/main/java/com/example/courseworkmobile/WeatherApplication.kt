package com.example.courseworkmobile

import android.app.Application

class WeatherApplication : Application() {
    val container: AppContainer by lazy {
        AppContainer(this)
    }
}
