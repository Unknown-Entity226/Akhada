package com.unknown.akhada.network

import android.content.Context
import com.unknown.akhada.data.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Thread-safe singleton for Retrofit initialization.
 * Enhanced with JWT Bearer Token injection.
 */
object RetrofitClient {

    private const val BASE_URL = "https://akhada-production.up.railway.app/"
    
    private var sessionManager: SessionManager? = null

    /**
     * Initializes the client with the application context to access SessionManager.
     */
    fun init(context: Context) {
        if (sessionManager == null) {
            sessionManager = SessionManager(context.applicationContext)
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                
                // Inject JWT token if available
                sessionManager?.getAccessToken()?.let { token ->
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                
                chain.proceed(requestBuilder.build())
            }
            .build()
    }

    val apiService: AkhadaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AkhadaApiService::class.java)
    }

    val discoveryApiService: GymDiscoveryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GymDiscoveryApiService::class.java)
    }
}
