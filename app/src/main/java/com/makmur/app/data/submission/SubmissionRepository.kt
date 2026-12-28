package com.makmur.app.data.submission

import com.google.gson.annotations.SerializedName
import com.makmur.app.data.ApiClient
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Jenis pengajuan. Tulisannya harus sama dengan kolom type di database.
object SubmissionType {
    const val PLACE = "rekomendasi"
    const val FEEDBACK = "saran_kritik"
}

// Pengajuan yang dilihat Admin. Nama dan alamat warung hanya ada pada usulan warung.
data class Submission(
    @SerializedName("submission_id") val id: Long,
    val type: String,
    @SerializedName("place_name") val placeName: String?,
    @SerializedName("place_address") val placeAddress: String?,
    val message: String?,
    val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("sender_name") val senderName: String,
    @SerializedName("sender_email") val senderEmail: String
) {
    val isPlace get() = type == SubmissionType.PLACE
    val isReviewed get() = status == "reviewed"

    // Pencarian di daftar Admin: nama warung, alamat, isi pesan, dan nama pengirim.
    fun matches(query: String): Boolean {
        val keyword = query.trim()
        return listOfNotNull(placeName, placeAddress, message, senderName).any { it.contains(keyword, ignoreCase = true) }
    }
}

data class SubmissionInput(
    val type: String,
    @SerializedName("place_name") val placeName: String?,
    @SerializedName("place_address") val placeAddress: String?,
    val message: String?
)

internal data class StatusInput(val status: String)
internal data class SubmissionMessage(val message: String)
internal data class SubmissionResponse(val submission: Submission)
internal data class SubmissionListResponse(val submissions: List<Submission>)

internal interface SubmissionApi {
    @POST("submissions")
    suspend fun send(@Body input: SubmissionInput): SubmissionMessage

    @GET("admin/submissions")
    suspend fun list(): SubmissionListResponse

    @GET("admin/submissions/{id}")
    suspend fun detail(@Path("id") id: Long): SubmissionResponse

    @PUT("admin/submissions/{id}/status")
    suspend fun setStatus(@Path("id") id: Long, @Body input: StatusInput): SubmissionMessage

    @DELETE("admin/submissions/{id}")
    suspend fun delete(@Path("id") id: Long): SubmissionMessage
}

// Tidak ada ID pengirim yang dikirim. Server mengenali pengirimnya dari token.
internal class SubmissionRepository {
    private val api = ApiClient.authorized.create(SubmissionApi::class.java)

    suspend fun send(input: SubmissionInput): String = api.send(input).message

    // Empat fungsi di bawah hanya diizinkan server untuk Admin.
    suspend fun list(): List<Submission> = api.list().submissions
    suspend fun detail(id: Long): Submission = api.detail(id).submission
    suspend fun setReviewed(id: Long, reviewed: Boolean): String =
        api.setStatus(id, StatusInput(if (reviewed) "reviewed" else "pending")).message
    suspend fun delete(id: Long): String = api.delete(id).message
}
