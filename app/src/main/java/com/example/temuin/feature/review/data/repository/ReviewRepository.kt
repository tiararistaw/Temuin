package com.example.temuin.feature.review.data.repository

import com.example.temuin.feature.review.data.model.Review

interface ReviewRepository {

    suspend fun getReviewsForUser(
        userId: String
    ): List<Review>

    suspend fun getReviewsWrittenBy(
        userId: String
    ): List<Review>

    suspend fun addReview(
        review: Review
    )

    suspend fun updateReview(
        review: Review
    )

    suspend fun deleteReview(
        reviewId: String
    )
}