package com.example.myfirstnativeapp.data.remote

import com.example.myfirstnativeapp.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.Inet4Address
import java.net.InetAddress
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

    /**
     * Prefer IPv4, and only fall back to IPv6 when there is no IPv4 at all.
     *
     * Found by reading the interceptor's own output: every request died with
     * `ConnectException: Failed to connect to pokeapi.co/[2606:4700:…]:443`. DNS was
     * fine — `ping` from the device resolved the same host to 104.21.76.139 and a
     * raw TCP connect to :443 on that address succeeded. The emulator's NAT simply
     * does not route IPv6, so the v6 address was a dead end.
     *
     * Sorting IPv4 first was the obvious fix and did **not** work: OkHttp's
     * fast-fallback (Happy Eyeballs) deliberately re-interleaves the address
     * families, so a caller's ordering is advisory at best. Filtering is decisive.
     * The `ifEmpty` keeps genuinely IPv6-only networks working.
     *
     * Worth knowing: this was necessary but not sufficient on the machine it was
     * written on. With IPv6 out of the way the failure changed from
     * `ConnectException` to `SocketException: Connection reset` — a raw TCP connect
     * to the same IP on :443 succeeds, but the TLS handshake is reset, which is the
     * signature of SNI-based filtering somewhere on that network. Images from
     * raw.githubusercontent.com load on the same device, so it is specific to this
     * host, not general connectivity. Nothing in the app can route around that.
     */
    private val ipv4FirstDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val all = Dns.SYSTEM.lookup(hostname)
            return all.filterIsInstance<Inet4Address>().ifEmpty { all }
        }
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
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
