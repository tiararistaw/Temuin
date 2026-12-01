package com.example.temuin.feature.claim.data.model

import java.time.Instant

fun ClaimRow.toClaim(): Claim {
    return Claim(
        id = id,
        userId = claimantId,
        itemId = reportId,
        itemName = itemName,
        claimDescription = claimDescription,
        whatsapp = whatsapp ?: "",
        pickupLocation = pickupLocation ?: "",
        evidenceUri = evidenceUrl,
        claimDate = createdAt,
        status = status,
        reportOwnerId = reportOwnerId ?: "",
        reportOwnerName = reportOwnerName ?: "",
        claimantName = claimantName ?: "",
        rejectionNote = rejectionNote,
        handoverConfirmed = handoverConfirmed,
        completedAtMillis = completedAt?.let {
            Instant.parse(it).toEpochMilli()
        }
    )
}
