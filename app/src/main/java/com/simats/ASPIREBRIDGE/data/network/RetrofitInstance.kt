package com.simats.ASPIREBRIDGE.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.content.Context
import java.util.concurrent.TimeUnit

object RetrofitInstance {
    private val BASE_URL = com.simats.ASPIREBRIDGE.utils.AppConfig.BASE_URL
    private var client: OkHttpClient? = null
    private var contextRef: Context? = null

    // Interceptor to bypass localtunnel reminder page
    private val tunnelBypassInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("bypass-tunnel-reminder", "true")
            .build()
        chain.proceed(request)
    }

    fun getClient(context: Context): ApiService {
        if (client == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            client = OkHttpClient.Builder()
                .addInterceptor(tunnelBypassInterceptor)
                .addInterceptor(AuthInterceptor(context))
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        }

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client!!)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Keep the old 'api' for backward compatibility if context is hard to pass everywhere
    // but ideally we should migrate to getClient(context). 
    // For now, I'll provide a way to 'init' it.
    private var _api: ApiService? = null
    val api: ApiService
        get() {
            if (_api == null) {
                // Try to use stored context if available
                val ctx = contextRef
                if (ctx != null) {
                    init(ctx)
                } else {
                    throw IllegalStateException(
                        "RetrofitInstance.api accessed before init() was called. " +
                        "Please call RetrofitInstance.init(context) first."
                    )
                }
            }
            return _api!!
        }

    fun init(context: Context) {
        contextRef = context.applicationContext  // Store application context to avoid leaks
        
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(tunnelBypassInterceptor)
            .addInterceptor(AuthInterceptor(context))
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        
        client = okHttpClient
        _api = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

