package com.example.temuin.feature.review.data.repository

import com.example.temuin.SupabaseClient
import com.example.temuin.feature.review.data.model.Review
import com.example.temuin.feature.review.data.model.ReviewInsert
import com.example.temuin.feature.review.data.model.ReviewRow
import com.example.temuin.feature.review.data.model.ReviewUpdate
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseReviewRepository : ReviewRepository {

    private val supabase = SupabaseClient.client

    private val table
        get() = supabase.from("reviews")

    private fun requireUserId(): String {

        return supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan login terlebih dahulu.")
    }

    private suspend fun fetchReviews(
        userId: String,
        written: Boolean
    ): List<Review> {

        requireUserId()

        val params = buildJsonObject {
            put("p_user_id", userId)
            put("p_written", written)
        }

        return supabase.postgrest
            .rpc(
                "temuin_get_reviews",
                params
            )
            .decodeList<ReviewRow>()
            .map { it.toReview() }
    }

    // READ: Ulasan yang diterima
    override suspend fun getReviewsForUser(
        userId: String
    ): List<Review> {

        return fetchReviews(
            userId = userId,
            written = false
        )
    }

    // READ: Ulasan yang ditulis
    override suspend fun getReviewsWrittenBy(
        userId: String
    ): List<Review> {

        val currentUserId = requireUserId()

        require(userId == currentUserId) {
            "Identitas pengguna tidak valid."
        }

        return fetchReviews(
            userId = currentUserId,
            written = true
        )
    }

    // READ: Mengambil satu ulasan berdasarkan ID
    override suspend fun getReviewById(
        userId: String,
        reviewId: String
    ): Review? {

        if (reviewId.isBlank()) return null

        return getReviewsWrittenBy(userId)
            .firstOrNull { it.id == reviewId }
    }

    // CREATE
    override suspend fun addReview(
        review: Review
    ) {

        val currentUserId = requireUserId()

        require(review.reviewerId == currentUserId) {
            "Identitas pemberi ulasan tidak valid."
        }

        validateReview(review)

        val payload = ReviewInsert(
            claimId = review.claimId.takeIf { it.isNotBlank() },
            rating = review.rating,
            comment = review.comment.trim(),
            tags = review.tags,
            isAnonymous = review.isAnonymous
        )

        table.insert(payload)
    }

    // UPDATE
    override suspend fun updateReview(
        review: Review
    ) {

        val currentUserId = requireUserId()

        require(review.reviewerId == currentUserId) {
            "Anda hanya dapat mengedit ulasan sendiri."
        }

        validateReview(review)

        val payload = ReviewUpdate(
            rating = review.rating,
            comment = review.comment.trim(),
            tags = review.tags
        )

        val result = table.update(payload) {

            filter {
                eq("id", review.id)
                eq("reviewer_id", currentUserId)
            }

            select(Columns.list("id"))

        }.decodeList<ReviewMutationResult>()

        check(result.isNotEmpty()) {
            "Ulasan tidak ditemukan atau akses ditolak."
        }
    }

    // DELETE
    override suspend fun deleteReview(
        reviewId: String
    ) {

        val currentUserId = requireUserId()

        val result = table.delete {

            filter {
                eq("id", reviewId)
                eq("reviewer_id", currentUserId)
            }

            select(Columns.list("id"))

        }.decodeList<ReviewMutationResult>()

        check(result.isNotEmpty()) {
            "Ulasan tidak ditemukan atau akses ditolak."
        }
    }

    private fun validateReview(review: Review) {
        require(review.rating in 1..5) {
            "Rating harus antara 1 sampai 5."
        }

        require(review.comment.trim().length <= 2000) {
            "Komentar maksimal 2000 karakter."
        }
    }
}

@Serializable
data class ReviewMutationResult(
    val id: String
)