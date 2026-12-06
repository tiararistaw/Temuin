
package com.example.temuin.feature.claim.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoundResponseDto(
    val id: String? = null,

    @SerialName("report_id")
    val reportId: String,

    @SerialName("finder_id")
    val finderId: String? = null,

    @SerialName("finder_name")
    val finderName: String? = null,

    val description: String,

    val whatsapp: String? = null,

    val status: String? = "Menunggu",

    @SerialName("created_at")
    val createdAt: String? = null
)
