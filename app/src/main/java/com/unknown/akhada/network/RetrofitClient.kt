package com.unknown.akhada.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Thread-safe singleton for Retrofit initialization.
 */
object RetrofitClient {

    /**
     * Placeholder BASE_URL for local development.
     * TODO: Replace with your actual physical Wi-Fi network interface IPv4 address (e.g., 192.168.1.10).
     */
    private const val BASE_URL = "http://10.0.2.2:8000" // Use 10.0.2.2 for Android Emulator to localhost

    val apiService: AkhadaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AkhadaApiService::class.java)
    }
}
