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
    val reportId: String,

    @SerialName("reviewer_id")
    val reviewerId: String,

    @SerialName("reviewer_name")
    val reviewerName: String,

    @SerialName("reviewed_user_id")
    val reviewedUserId: String,

    @SerialName("reviewed_user_name")
    val reviewedUserName: String,

    @SerialName("item_name")
    val itemName: String,

    @SerialName("target_role")
    val targetRole: String,

    val rating: Int,

    val comment: String,

    val tags: List<String> = emptyList(),

    @SerialName("is_anonymous")
    val isAnonymous: Boolean = false,

    @SerialName("created_at")
    val createdAt: String

) {

    fun toReview(): Review {

        val formattedDate = runCatching {

            OffsetDateTime.parse(createdAt)
                .format(
                    DateTimeFormatter.ofPattern(
                        "dd MMM yyyy",
                        Locale.forLanguageTag("id-ID")
                    )
                )

        }.getOrDefault(createdAt)

        return Review(
            id = id,
            claimId = claimId.orEmpty(),
            reportId = reportId,
            reviewerId = reviewerId,
            reviewerName = reviewerName,
            reviewedUserId = reviewedUserId,
            reviewedUserName = reviewedUserName,
            itemName = itemName,
            targetRole = ReviewRole.valueOf(targetRole),
            rating = rating,
            comment = comment,
            tags = tags,
            createdAt = formattedDate,
            isAnonymous = isAnonymous,
            helpfulCount = 0
        )
    }
}

@Serializable
data class ReviewInsert(

    @SerialName("claim_id")
    val claimId: String,

    val rating: Int,

    val comment: String,

    val tags: List<String>
)

@Serializable
data class ReviewUpdate(

    val rating: Int,

    val comment: String,

    val tags: List<String>
)