package com.makmur.app.data

import com.makmur.app.data.session.SessionStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Satu-satunya tempat alamat server ditulis.
// 10.0.2.2 adalah alamat laptop kalau dilihat dari emulator.
internal object ApiClient {
    private const val SERVER = "http://10.0.2.2:3007"
    private const val BASE_URL = "$SERVER/api/"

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
    fun photoAddress(photo: String): String = if (photo.startsWith("/")) SERVER + photo else photo

    private fun build(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
