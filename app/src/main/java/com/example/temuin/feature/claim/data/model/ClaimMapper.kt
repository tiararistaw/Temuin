package com.example.temuin.feature.claim.data.model

import java.time.Instant

fun ClaimRow.toClaim(): Claim {
    return Claim(
        id = id,
        userId = claimantId,
        itemId = reportId,
        claimType = claimType,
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
        completedAtMillis = completedAt?.let { raw ->
            runCatching { Instant.parse(raw).toEpochMilli() }
                .getOrElse { com.example.temuin.feature.report.data.model.parseTimestampToMillis(raw) }
        }
    )
}
