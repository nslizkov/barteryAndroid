package com.example.bartery

import android.content.Context
import com.example.bartery.core.auth.TokenStore
import com.example.bartery.core.network.AuthInterceptor
import com.example.bartery.data.auth.AuthRepository
import com.example.bartery.data.auth.api.AuthApi
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.api.ProfileApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppGraph {
    private lateinit var appContext: Context

    // Callback for when auth is required (401 received)
    var onAuthRequired: (() -> Unit)? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    val tokenStore: TokenStore by lazy { TokenStore(appContext) }

    private val okHttp: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.BASIC
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore, onAuthRequired = { onAuthRequired?.invoke() }))
            .addInterceptor(logging)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    private val profileApi: ProfileApi by lazy { retrofit.create(ProfileApi::class.java) }

    val authRepository: AuthRepository by lazy { AuthRepository(authApi, moshi, tokenStore) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(profileApi, moshi) }
}

