package com.makmur.app.data.favorite

import com.makmur.app.data.ApiClient
import com.makmur.app.data.catalog.FoodPlace
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

internal data class FavoriteListResponse(val places: List<FoodPlace>)
internal data class FavoriteMessage(val message: String)
internal data class NoteInput(val note: String)

internal interface FavoriteApi {
    // Parameter bernilai null tidak dikirim oleh Retrofit, artinya filter tidak aktif.
    @GET("favorites")
    suspend fun list(@Query("q") query: String?, @Query("maxPrice") maxPrice: Int?): FavoriteListResponse

    @PUT("favorites/{id}")
    suspend fun add(@Path("id") placeId: Long): FavoriteMessage

    @DELETE("favorites/{id}")
    suspend fun remove(@Path("id") placeId: Long): FavoriteMessage

    @PUT("favorites/{id}/note")
    suspend fun saveNote(@Path("id") placeId: Long, @Body input: NoteInput): FavoriteMessage
}

// Tidak ada ID akun yang dikirim. Server mengenali pemilik favorit dari token.
internal class FavoriteRepository {
    private val api = ApiClient.authorized.create(FavoriteApi::class.java)

    suspend fun list(query: String? = null, maxPrice: Int? = null): List<FoodPlace> = api.list(query, maxPrice).places
    suspend fun add(placeId: Long): String = api.add(placeId).message
    suspend fun remove(placeId: Long): String = api.remove(placeId).message
    suspend fun saveNote(placeId: Long, note: String): String = api.saveNote(placeId, NoteInput(note)).message
}
