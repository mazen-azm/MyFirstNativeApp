package com.example.myfirstnativeapp.data.remote

import com.example.myfirstnativeapp.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Dns
import okhttp3.Interceptor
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
     * Necessary but not sufficient on the machine it was written on: with IPv6 out
     * of the way the failure became `SocketException: Connection reset`. What is
     * established about that second failure, as opposed to guessed:
     *
     * - a raw TCP connect to the same IPv4 address on :443 succeeds
     * - Chrome on the same emulator loads the same URL and renders the JSON
     * - images from raw.githubusercontent.com load in this app, over OkHttp
     * - a browser-identifying `User-Agent` changes nothing
     *
     * So it is specific to this host, from this client, on this network. The
     * leading explanation is something inspecting the TLS SNI and resetting, which
     * Chrome sidesteps because it encrypts it — but that is a hypothesis, not a
     * measurement, and no app-side change has moved it.
     */
    private val ipv4FirstDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val all = Dns.SYSTEM.lookup(hostname)
            return all.filterIsInstance<Inet4Address>().ifEmpty { all }
        }
    }

    /**
     * Identify the app rather than shipping OkHttp's default `User-Agent`, which is
     * literally "okhttp/5.4.0".
     *
     * Added while chasing the connection reset above, on the theory that Cloudflare
     * was rejecting an unrecognised client. It made no difference — the reset
     * happens during the handshake, before any header is sent, so it could not have.
     * Kept anyway: naming your client is the courteous thing to do against a free
     * public API, and it makes your traffic identifiable in their logs.
     */
    private val userAgentInterceptor = Interceptor { chain ->
        chain.proceed(
            chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build(),
        )
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .dns(ipv4FirstDns)
        .addInterceptor(userAgentInterceptor)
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
    private const val USER_AGENT = "MyFirstNativeApp/1.0 (Android; Pokedex learning project)"
}
