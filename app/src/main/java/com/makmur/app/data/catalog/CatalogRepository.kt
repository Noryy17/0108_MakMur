package com.makmur.app.data.catalog

import com.google.gson.annotations.SerializedName
import com.makmur.app.data.ApiClient
import retrofit2.http.GET
import retrofit2.http.Path

data class MenuPreview(
    val name: String,
    val price: Long,
    @SerializedName("photo_url") val photoUrl: String?
)

// Foto rumah makan boleh kosong. menuCount, verifiedAt, dan preview hanya dikirim untuk kartu di Home dan Favorit.
// note hanya dikirim di Favorit, isinya catatan pribadi User.
data class FoodPlace(
    @SerializedName("place_id") val id: Long,
    val name: String,
    val address: String,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("menu_count") val menuCount: Int = 0,
    @SerializedName("verified_at") val verifiedAt: String? = null,
    val preview: List<MenuPreview>? = null,
    val note: String? = null
)

data class FoodCategory(
    @SerializedName("category_id") val id: Long,
    val name: String,
    val type: String
)

data class FoodMenu(
    @SerializedName("menu_id") val id: Long,
    val name: String,
    val price: Long,
    @SerializedName("photo_url") val photoUrl: String?,
    val available: Boolean?,
    @SerializedName("verified_at") val verifiedAt: String,
    val categories: List<FoodCategory>
)

data class PlaceDetail(val place: FoodPlace, val menus: List<FoodMenu>)
internal data class PlaceListResponse(val places: List<FoodPlace>)

internal interface CatalogApi {
    @GET("places")
    suspend fun places(): PlaceListResponse

    @GET("places/{id}")
    suspend fun place(@Path("id") id: Long): PlaceDetail
}

internal class CatalogRepository {
    private val api = ApiClient.retrofit.create(CatalogApi::class.java)

    suspend fun places(): List<FoodPlace> = api.places().places
    suspend fun place(id: Long): PlaceDetail = api.place(id)
}
