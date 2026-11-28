package io.github.pau1fitz.irishradio

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.Inet6Address

class IrishRadioApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    // Try IPv4 addresses first: networks with broken IPv6 otherwise
                    // stall ~10s per IPv6 address before falling back.
                    .dns(object : Dns {
                        override fun lookup(hostname: String) =
                            Dns.SYSTEM.lookup(hostname)
                                .sortedBy { it is Inet6Address }
                    })
                    .addInterceptor { chain ->
                        chain.proceed(
                            chain.request().newBuilder()
                                .header(
                                    "User-Agent",
                                    "IrishRadio/1.0 (+https://github.com/pau1fitz/irish-radio)"
                                )
                                .build()
                        )
                    }
                    .build()
            }
            .build()
}