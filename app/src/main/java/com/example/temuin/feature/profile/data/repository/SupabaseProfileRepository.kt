package com.example.temuin.feature.profile.data.repository

import com.example.temuin.SupabaseClient
import com.example.temuin.feature.profile.data.model.ProfileRow
import com.example.temuin.feature.profile.data.model.UserProfile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage

class SupabaseProfileRepository : ProfileRepository {

    private val supabase = SupabaseClient.client

    override suspend fun getProfile(userId: String): UserProfile {
        val row = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingle<ProfileRow>()
        val email = supabase.auth.currentUserOrNull()?.email.orEmpty()
        return row.toUserProfile(email)
    }

    override suspend fun updateProfile(profile: UserProfile) {
        supabase.from("profiles").update({
            set("full_name", profile.fullName)
            set("nim", profile.nim)
            set("study_program", profile.studyProgram)
            set("phone", profile.phone)
        }) {
            filter { eq("id", profile.id) }
        }
    }

    override suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val bucket = supabase.storage.from("avatars")
        val path = "$userId/avatar.jpg"
        bucket.upload(path, imageBytes) { upsert = true }

        // ?t=... supaya foto baru tidak tertahan cache foto lama
        val url = bucket.publicUrl(path) + "?t=${System.currentTimeMillis()}"

        supabase.from("profiles").update({
            set("avatar_url", url)
        }) {
            filter { eq("id", userId) }
        }
        return url
    }
}