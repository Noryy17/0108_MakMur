package com.makmur.app.data

import android.os.Build
import com.makmur.app.data.session.SessionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Satu-satunya tempat alamat server ditulis.
// Emulator melihat laptop sebagai 10.0.2.2. HP fisik memakai 127.0.0.1 miliknya sendiri,
// yang diteruskan ke laptop dengan perintah "adb reverse" (langkahnya ada di README).
internal fun serverAddress(hardware: String?): String =
    if (hardware == "ranchu" || hardware == "goldfish") "http://10.0.2.2:3007" else "http://127.0.0.1:3007"

internal object ApiClient {
    private val server = serverAddress(Build.HARDWARE)

    // Untuk data publik, login, dan daftar. Tidak membawa token.
    val retrofit: Retrofit by lazy { build(OkHttpClient()) }

    // Untuk fitur yang wajib login. Token ditambahkan otomatis ke setiap permintaan.
    val authorized: Retrofit by lazy {
        build(
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val token = SessionStore.session.value?.accessToken
                    val request = chain.request().newBuilder()
                    if (token != null) request.header("Authorization", "Bearer $token")
                    chain.proceed(request.build())
                }
                .authenticator(TokenRefresher)
                .build()
        )
    }

    // Foto hasil upload disimpan sebagai path, misalnya /uploads/abc.jpg. Alamat lain dibiarkan apa adanya.
    fun photoAddress(photo: String): String = if (photo.startsWith("/")) server + photo else photo

    private fun build(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("$server/api/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
