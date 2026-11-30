package com.example.temuin.feature.profile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Model untuk tampilan (UI)
data class UserProfile(
    val id: String,
    val fullName: String,
    val nim: String,
    val studyProgram: String,
    val phone: String,
    val email: String = "",
    val avatarUrl: String? = null,
    val itemsReported: Int = 0,
    val claimsDone: Int = 0,
    val claimsOngoing: Int = 0,
    val rating: Double = 0.0,
    val reviewCount: Int = 0
)

// Model untuk satu baris tabel `profiles` di Supabase
@Serializable
data class ProfileRow(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    val nim: String? = null,
    @SerialName("study_program") val studyProgram: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
) {
    fun toUserProfile(email: String = "") = UserProfile(
        id = id,
        fullName = fullName.orEmpty(),
        nim = nim.orEmpty(),
        studyProgram = studyProgram.orEmpty(),
        phone = phone.orEmpty(),
        email = email,
        avatarUrl = avatarUrl
    )
}