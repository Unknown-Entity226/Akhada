package com.unknown.akhada.network

import com.unknown.akhada.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Thread-safe singleton for Retrofit initialization.
 */
object RetrofitClient {

    /**
     * Source of truth for BASE_URL. Sourced from local.properties via BuildConfig.
     * 
     * Local Development Tips:
     * - Android Emulator: use http://10.0.2.2:8000
     * - Physical Device: use http://<YOUR_LOCAL_IP>:8000 (e.g., 192.168.1.5)
     */
    private const val BASE_URL = "http://192.168.1.40:8000"

    val apiService: AkhadaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AkhadaApiService::class.java)
    }

    val discoveryApiService: GymDiscoveryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GymDiscoveryApiService::class.java)
    }
}
