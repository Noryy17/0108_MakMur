package com.makmur.app.data.favorite

import com.makmur.app.data.ApiClient
import com.makmur.app.data.catalog.FoodPlace
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

internal data class FavoriteListResponse(val places: List<FoodPlace>)
internal data class FavoriteMessage(val message: String)

internal interface FavoriteApi {
    @GET("favorites")
    suspend fun list(): FavoriteListResponse

    @PUT("favorites/{id}")
    suspend fun add(@Path("id") placeId: Long): FavoriteMessage

    @DELETE("favorites/{id}")
    suspend fun remove(@Path("id") placeId: Long): FavoriteMessage
}

// Tidak ada ID akun yang dikirim. Server mengenali pemilik favorit dari token.
internal class FavoriteRepository {
    private val api = ApiClient.authorized.create(FavoriteApi::class.java)

    suspend fun list(): List<FoodPlace> = api.list().places
    suspend fun add(placeId: Long): String = api.add(placeId).message
    suspend fun remove(placeId: Long): String = api.remove(placeId).message
}
