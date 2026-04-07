package com.example.bartery

import android.content.Context
import android.util.Log
import coil.ImageLoader
import com.example.bartery.core.auth.TokenStore
import com.example.bartery.core.network.AuthInterceptor
import com.example.bartery.data.auth.AuthRepository
import com.example.bartery.data.auth.api.AuthApi
import com.example.bartery.data.profile.ProfileRepository
import com.example.bartery.data.profile.api.CallApi
import com.example.bartery.data.profile.api.ProfileApi
import com.example.bartery.data.push.api.PushTokenApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.lang.reflect.Type
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppGraph {
    private lateinit var appContext: Context

    // Callback for when auth is required (401 received)
    var onAuthRequired: (() -> Unit)? = null

    private class LenientJsonAdapterFactory : JsonAdapter.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun create(
            type: Type?,
            annotations: Set<Annotation>?,
            moshi: Moshi
        ): JsonAdapter<*>? {
            if (type == null) return null
            val delegate = moshi.nextAdapter<Any>(this, type, annotations ?: emptySet())
            return object : JsonAdapter<Any>() {
                override fun fromJson(reader: JsonReader): Any? {
                    reader.isLenient = true
                    return delegate.fromJson(reader)
                }
                override fun toJson(writer: JsonWriter, value: Any?) {
                    delegate.toJson(writer, value)
                }
            }
        }
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(LenientJsonAdapterFactory())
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

    // ImageLoader for Coil with authentication support
    val imageLoader: ImageLoader by lazy {
        Log.d("Bartery-AppGraph", "Creating ImageLoader with AuthInterceptor")
        ImageLoader.Builder(appContext)
            .okHttpClient(okHttp)
            .crossfade(true)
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
    private val callApi: CallApi by lazy { retrofit.create(CallApi::class.java) }
    val pushTokenApi: PushTokenApi by lazy { retrofit.create(PushTokenApi::class.java) }

    val authRepository: AuthRepository by lazy { AuthRepository(authApi, moshi, tokenStore) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(profileApi, callApi, moshi, appContext) }

    // Base URL for resolving relative image paths
    val apiBaseUrl: String by lazy { BuildConfig.API_BASE_URL.trimEnd('/') + "/" }

    /**
     * Resolves a relative or absolute URL to a full URL using the base API URL.
     */
    fun resolveImageUrl(path: String?): String? {
        if (path.isNullOrBlank()) {
            android.util.Log.w("Bartery-AppGraph", "resolveImageUrl: path is null or blank")
            return null
        }
        if (path.startsWith("http://") || path.startsWith("https://")) {
            android.util.Log.d("Bartery-AppGraph", "resolveImageUrl: path is already absolute URL: $path")
            return path
        }
        // Ensure base URL ends with slash for proper concatenation
        val base = if (apiBaseUrl.endsWith("/")) apiBaseUrl else "$apiBaseUrl/"
        // Remove leading slash from path to avoid double slashes
        val cleanPath = path.trimStart('/')
        val resolved = base + cleanPath
        android.util.Log.d("Bartery-AppGraph", "resolveImageUrl: path=$path, base=$base, cleanPath=$cleanPath, resolved=$resolved")
        return resolved
    }
}

