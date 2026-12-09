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

    val isLostReport = claim.claimType == "RETURN"

    val (id, name, role) = when (currentUserId) {

        // Jika pengguna yang login adalah pemilik laporan
        claim.reportOwnerId -> {
            val targetRole = if (isLostReport) ReviewRole.REPORTER else ReviewRole.CLAIMANT
            Triple(
                claim.userId,
                claim.claimantName,
                targetRole
            )
        }

        // Jika pengguna yang login adalah pengaju/pembuat klaim
        claim.userId -> {
            val targetRole = if (isLostReport) ReviewRole.CLAIMANT else ReviewRole.REPORTER
            Triple(
                claim.reportOwnerId,
                claim.reportOwnerName,
                targetRole
            )
        }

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