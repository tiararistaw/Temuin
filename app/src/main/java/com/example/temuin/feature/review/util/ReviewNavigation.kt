package com.example.temuin.feature.review.util

import com.example.temuin.feature.claim.data.model.Claim
import com.example.temuin.feature.review.data.model.ReviewRole
import com.example.temuin.navigation.Screen

fun createReviewRoute(
    claim: Claim,
    currentUserId: String
): Screen.ReviewForm? {

    if (
        currentUserId.isBlank() ||
        claim.status != "Selesai" ||
        !claim.handoverConfirmed
    ) {

        return null
    }

    val (id, name, role) = when (currentUserId) {

        // Jika pengguna yang login adalah pelapor
        claim.reportOwnerId -> Triple(
            claim.userId,
            claim.claimantName,
            ReviewRole.CLAIMANT
        )

        // Jika pengguna yang login adalah pengaju
        claim.userId -> Triple(
            claim.reportOwnerId,
            claim.reportOwnerName,
            ReviewRole.REPORTER
        )

        else -> return null
    }

    if (
        id.isBlank() ||
        id == currentUserId ||
        claim.id.isBlank() ||
        claim.itemId.isBlank()
    ) {

        return null
    }

    return Screen.ReviewForm(

        role = role.name,

        reportId = claim.itemId,

        itemName = claim.itemName,

        recipientId = id,

        recipientName = name.ifBlank {
            role.label
        },

        claimId = claim.id
    )
}