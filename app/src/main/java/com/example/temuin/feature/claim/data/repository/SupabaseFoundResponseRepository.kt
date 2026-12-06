
package com.example.temuin.feature.claim.data.repository

import com.example.temuin.SupabaseClient
import com.example.temuin.feature.claim.data.model.FoundResponseDto
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Returning
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseFoundResponseRepository {

    private val supabase = SupabaseClient.client

    private val table
        get() = supabase.from("found_responses")

    suspend fun submitFoundResponse(
        reportId: String,
        description: String,
        whatsapp: String,
        finderName: String? = null
    ): FoundResponseDto {

        val currentUser = supabase.auth.currentUserOrNull()
            ?: error("Silakan login terlebih dahulu.")

        val payload = buildJsonObject {
            put("report_id", reportId)
            put("finder_id", currentUser.id)
            put("description", description)
            put("whatsapp", whatsapp)
            finderName?.let {
                put("finder_name", it)
            }
        }

        return table.insert(payload) {
            select()
        }.decodeSingle<FoundResponseDto>()
    }

    suspend fun getMyFoundResponses(): List<FoundResponseDto> {

        val currentUser = supabase.auth.currentUserOrNull()
            ?: error("Sesi login tidak ditemukan.")

        return table.select {
            filter {
                eq("finder_id", currentUser.id)
            }
        }.decodeList<FoundResponseDto>()
    }


}
