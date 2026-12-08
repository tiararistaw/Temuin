package com.example.temuin.feature.report.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.OffsetDateTime

/** Baris tabel `reports` di Supabase (hasil SELECT). */
@Serializable
data class ReportRow(
    val id: String,
    val type: String = "FOUND",
    @SerialName("item_name") val itemName: String = "",
    val category: String = "",
    val location: String = "",
    @SerialName("occurred_at") val occurredAt: String? = null,
    val description: String = "",
    @SerialName("photo_urls") val photoUrls: List<String>? = emptyList(),
    @SerialName("is_anonymous") val isAnonymous: Boolean? = false,
    val contact: String? = "",
    @SerialName("owner_id") val ownerId: String = "",
    @SerialName("owner_name") val ownerName: String = "",
    val status: String? = "ACTIVE",
    @SerialName("created_at") val createdAt: String? = null
) {
    fun toReport() = Report(
        id = id,
        type = runCatching { ReportType.valueOf(type) }.getOrDefault(ReportType.FOUND),
        itemName = itemName,
        category = category,
        location = location,
        occurredAtMillis = parseTimestampToMillis(occurredAt),
        description = description,
        photoUrls = photoUrls.orEmpty(),
        isAnonymous = isAnonymous ?: false,
        contact = contact.orEmpty(),
        ownerId = ownerId,
        ownerName = ownerName,
        status = runCatching { ReportStatus.valueOf(status.orEmpty()) }.getOrDefault(ReportStatus.ACTIVE),
        createdAtMillis = parseTimestampToMillis(createdAt)
    )
}

/** Payload INSERT. id, status, dan created_at diisi otomatis oleh database. */
@Serializable
data class ReportInsert(
    val type: String,
    @SerialName("item_name") val itemName: String,
    val category: String,
    val location: String,
    @SerialName("occurred_at") val occurredAt: String,
    val description: String,
    @SerialName("photo_urls") val photoUrls: List<String>,
    @SerialName("is_anonymous") val isAnonymous: Boolean,
    val contact: String,
    @SerialName("owner_id") val ownerId: String,
    @SerialName("owner_name") val ownerName: String
)

/** Payload UPDATE isi laporan (owner_id dan status tidak ikut diubah). */
@Serializable
data class ReportUpdate(
    val type: String,
    @SerialName("item_name") val itemName: String,
    val category: String,
    val location: String,
    @SerialName("occurred_at") val occurredAt: String,
    val description: String,
    @SerialName("photo_urls") val photoUrls: List<String>,
    @SerialName("is_anonymous") val isAnonymous: Boolean,
    val contact: String
)

internal fun Long.toIsoString(): String = Instant.ofEpochMilli(this).toString()

internal fun parseTimestampToMillis(raw: String?): Long {
    if (raw.isNullOrBlank()) return System.currentTimeMillis()
    return runCatching {
        OffsetDateTime.parse(raw).toInstant().toEpochMilli()
    }.recoverCatching {
        Instant.parse(raw).toEpochMilli()
    }.recoverCatching {
        val iso = raw.trim().replace(" ", "T")
        val withZone = if (iso.contains("+") || iso.endsWith("Z")) iso else "${iso}Z"
        OffsetDateTime.parse(withZone).toInstant().toEpochMilli()
    }.getOrDefault(System.currentTimeMillis())
}