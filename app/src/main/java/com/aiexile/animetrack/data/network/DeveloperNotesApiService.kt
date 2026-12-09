package com.aiexile.animetrack.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

private const val VISITOR_HEADER = "X-Developer-Note-Visitor"

internal interface DeveloperNotesApiService {
    @GET("api/developer-notes")
    suspend fun listNotes(
        @Header(VISITOR_HEADER) visitorToken: String?,
        @Query("limit") limit: Int
    ): DeveloperNotesResponse

    @PUT("api/developer-notes/{id}/like")
    suspend fun setLiked(
        @Header(VISITOR_HEADER) visitorToken: String,
        @Path("id") noteId: String,
        @Body request: DeveloperNoteLikeRequest
    ): DeveloperNoteLikeResponse
}

internal data class DeveloperNote(
    val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val liked: Boolean,
    val likeCount: Long
)

internal data class DeveloperNotesResponse(
    val notes: List<DeveloperNote>,
    val visitorToken: String?
)

internal data class DeveloperNoteLikeRequest(val liked: Boolean)

internal data class DeveloperNoteLikeResponse(
    val liked: Boolean,
    val likeCount: Long,
    val visitorToken: String?
)
