package com.makmur.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.makmur.app.data.session.SessionStore
import okhttp3.OkHttpClient

// Dijalankan sekali saat aplikasi dibuka, sebelum layar pertama tampil.
class MakMurApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        SessionStore.init(this)
    }

    // Beberapa situs foto menolak permintaan tanpa nama aplikasi, jadi MakMur menyebutkan namanya.
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient {
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder().header("User-Agent", "MakMur/1.0 (Android)").build())
                }
                .build()
        }
        .crossfade(true)
        .build()
}
