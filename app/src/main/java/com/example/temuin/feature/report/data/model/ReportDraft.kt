package com.example.temuin.feature.report.data.model

/** Data isian form (dipakai untuk tambah maupun edit). */
data class ReportDraft(
    val type: ReportType,
    val itemName: String,
    val category: String,
    val location: String,
    val occurredAtMillis: Long,
    val description: String,
    val photoUrls: List<String>,
    val isAnonymous: Boolean,
    val contact: String
)