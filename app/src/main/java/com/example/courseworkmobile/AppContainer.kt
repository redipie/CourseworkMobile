package com.example.courseworkmobile

import android.content.Context
import androidx.room.Room
import com.example.courseworkmobile.data.datastore.UserPreferencesDataStore
import com.example.courseworkmobile.data.local.db.AppDatabase
import com.example.courseworkmobile.data.remote.api.GeoApiService
import com.example.courseworkmobile.data.remote.api.WeatherApiService
import com.example.courseworkmobile.data.repository.WeatherRepositoryImpl
import com.example.courseworkmobile.domain.repository.WeatherRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val gson: Gson = GsonBuilder().create()

    private val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "weather_coursework.db",
    ).build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .build()

    private val legacyTabletOkHttpClient: OkHttpClient = createLegacyTabletOkHttpClient()

    private val geoRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.api-ninjas.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val geoLegacyRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.api-ninjas.com/")
        .client(legacyTabletOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val weatherRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val weatherHttpRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("http://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val userPreferences = UserPreferencesDataStore(appContext)

    val weatherRepository: WeatherRepository = WeatherRepositoryImpl(
        cityDao = database.cityDao(),
        weatherCacheDao = database.weatherCacheDao(),
        geoApiService = geoRetrofit.create(GeoApiService::class.java),
        geoFallbackApiService = geoLegacyRetrofit.create(GeoApiService::class.java),
        weatherApiService = weatherRetrofit.create(WeatherApiService::class.java),
        weatherFallbackApiService = weatherHttpRetrofit.create(WeatherApiService::class.java),
        userPreferences = userPreferences,
        gson = gson,
        apiNinjasKey = BuildConfig.API_NINJAS_KEY,
    )

    private fun createLegacyTabletOkHttpClient(): OkHttpClient {
        val trustManager = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit

            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit

            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, arrayOf(trustManager), SecureRandom())
        }

        return okHttpClient.newBuilder()
            .sslSocketFactory(sslContext.socketFactory, trustManager)
            .hostnameVerifier { _, _ -> true }
            .build()
    }
}
