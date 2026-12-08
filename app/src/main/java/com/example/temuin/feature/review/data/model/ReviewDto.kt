package com.example.temuin.feature.review.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
data class ReviewRow(

    val id: String,

    @SerialName("claim_id")
    val claimId: String? = null,

    @SerialName("report_id")
    val reportId: String = "",

    @SerialName("reviewer_id")
    val reviewerId: String = "",

    @SerialName("reviewer_name")
    val reviewerName: String = "",

    @SerialName("reviewed_user_id")
    val reviewedUserId: String = "",

    @SerialName("reviewed_user_name")
    val reviewedUserName: String = "",

    @SerialName("item_name")
    val itemName: String = "",

    @SerialName("target_role")
    val targetRole: String? = null,

    val rating: Int = 5,

    val comment: String = "",

    val tags: List<String>? = emptyList(),

    @SerialName("is_anonymous")
    val isAnonymous: Boolean? = false,

    @SerialName("created_at")
    val createdAt: String? = null

) {

    fun toReview(): Review {

        val rawDate = createdAt.orEmpty()
        val formattedDate = runCatching {

            OffsetDateTime.parse(rawDate)
                .format(
                    DateTimeFormatter.ofPattern(
                        "dd MMM yyyy",
                        Locale.forLanguageTag("id-ID")
                    )
                )

        }.getOrDefault(rawDate)

        val role = runCatching {
            ReviewRole.valueOf(targetRole.orEmpty())
        }.getOrDefault(ReviewRole.REPORTER)

        return Review(
            id = id,
            claimId = claimId.orEmpty(),
            reportId = reportId,
            reviewerId = reviewerId,
            reviewerName = if (isAnonymous == true) {
                "Anonim"
            } else {
                reviewerName
            },
            reviewedUserId = reviewedUserId,
            reviewedUserName = reviewedUserName,
            itemName = itemName,
            targetRole = role,
            rating = rating,
            comment = comment,
            tags = tags.orEmpty(),
            createdAt = formattedDate,
            isAnonymous = isAnonymous ?: false,
            helpfulCount = 0
        )
    }
}

@Serializable
data class ReviewInsert(

    @SerialName("claim_id")
    val claimId: String? = null,

    val rating: Int,

    val comment: String,

    val tags: List<String>,

    @SerialName("is_anonymous")
    val isAnonymous: Boolean
)

@Serializable
data class ReviewUpdate(

    val rating: Int,

    val comment: String,

    val tags: List<String>
)