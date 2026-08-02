package com.example.myfirstnativeapp.data.remote

import com.example.myfirstnativeapp.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Builds the network stack by hand.
 *
 * There is no dependency-injection framework here on purpose. Hilt is step 17, and
 * it only makes sense once wiring by hand has become annoying — adding it before
 * that teaches the tool without the problem it solves.
 *
 * Flutter: ≈ the place you configure `dio` — base url, interceptors, timeouts —
 * except the three layers are separable here: OkHttp does transport, Moshi does
 * JSON, Retrofit binds them to your interface.
 */
object NetworkModule {

    private val moshi: Moshi = Moshi.Builder()
        // Reflection-based Kotlin support. Without this, Moshi treats the DTOs as
        // Java classes: it will happily leave a non-null Kotlin field as null and
        // the crash surfaces far away from the cause. With it, a missing required
        // field fails immediately, at parse time, naming the field.
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Bodies in debug only. On release this would print user data into logcat,
        // and BuildConfig.DEBUG is what keeps that from shipping.
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    val pokeApi: PokeApi = Retrofit.Builder()
        .baseUrl(PokeApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(PokeApi::class.java)

    private const val TIMEOUT_SECONDS = 20L
}
