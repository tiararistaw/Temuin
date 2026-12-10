
package com.example.temuin.feature.claim.data.repository

import com.example.temuin.SupabaseClient
import com.example.temuin.feature.claim.data.model.ClaimInsert
import com.example.temuin.feature.claim.data.model.ClaimRow
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


import com.example.temuin.feature.report.data.model.ReportRow

class SupabaseClaimRepository {

    private val supabase = SupabaseClient.client

    private val table
        get() = supabase.from("claims")

    /**
     * Mengirim pengajuan klaim baru.
     */
    suspend fun submitClaim(
        reportId: String,
        claimDescription: String,
        whatsapp: String,
        pickupLocation: String,
        evidenceUrl: String? = null,
        claimantName: String? = null,
        claimType: String = "CLAIM"
    ): ClaimRow {

        val currentUser = supabase.auth.currentUserOrNull()
            ?: error("Silakan login terlebih dahulu.")

        // Cek status laporan terlebih dahulu; jika sudah dalam proses serah terima atau selesai, tolak pengajuan baru
        val reportRow = runCatching {
            supabase.from("reports").select {
                filter { eq("id", reportId) }
            }.decodeSingleOrNull<ReportRow>()
        }.getOrNull()

        if (reportRow != null) {
            val status = reportRow.status.orEmpty()
            if (status == "HANDOVER_PENDING" || status == "COMPLETED") {
                error("Laporan ini sudah dalam proses serah terima atau telah selesai. Pengajuan baru tidak dapat diproses.")
            }
        }

        // Cek apakah pengguna ini sudah pernah mengajukan klaim/penemuan pada laporan ini (1 akun = 1 kali pengajuan per laporan)
        val existingClaim = runCatching {
            table.select {
                filter {
                    eq("report_id", reportId)
                    eq("claimant_id", currentUser.id)
                }
            }.decodeList<ClaimRow>()
        }.getOrNull().orEmpty()

        if (existingClaim.isNotEmpty()) {
            error("Kamu sudah pernah mengirim pengajuan untuk laporan ini.")
        }

        val payload = ClaimInsert(
            reportId = reportId,
            claimType = claimType,
            claimDescription = claimDescription,
            whatsapp = whatsapp,
            pickupLocation = pickupLocation,
            evidenceUrl = evidenceUrl,
            claimantName = claimantName
        )

        val createdClaim = table.insert(payload) {
            select()
        }.decodeSingle<ClaimRow>()

        // Update status laporan di Supabase menjadi CLAIM_PENDING jika masih ACTIVE
        runCatching {
            supabase.from("reports").update({
                set("status", "CLAIM_PENDING")
            }) {
                filter {
                    eq("id", reportId)
                    eq("status", "ACTIVE")
                }
            }
        }

        return createdClaim
    }

    /**
     * Mengambil riwayat klaim milik pengguna yang sedang login.
     */
    suspend fun getMyClaims(): List<ClaimRow> {

        val currentUser = supabase.auth.currentUserOrNull()
            ?: error("Sesi login tidak ditemukan.")

        return table.select {
            filter {
                eq("claimant_id", currentUser.id)
            }
        }.decodeList<ClaimRow>()
    }

    /**
     * Mengambil klaim yang masuk pada laporan milik pengguna.
     */
    suspend fun getIncomingClaims(): List<ClaimRow> {

        val currentUser = supabase.auth.currentUserOrNull()
            ?: error("Sesi login tidak ditemukan.")

        return table.select {
            filter {
                eq("report_owner_id", currentUser.id)
            }
        }.decodeList<ClaimRow>()
    }

    /**
     * Mengambil detail klaim berdasarkan ID.
     */
    suspend fun getClaimById(claimId: String): ClaimRow? {

        return table.select {
            filter {
                eq("id", claimId)
            }
        }.decodeSingleOrNull<ClaimRow>()
    }

    /**
     * Memperbarui status klaim.
     */

    suspend fun updateClaimStatus(
        claimId: String,
        status: String,
        rejectionNote: String? = null
    ): ClaimRow {

        when (status) {
            "Diproses" -> {
                // Persetujuan hanya melalui RPC
                supabase.postgrest.rpc(
                    "approve_claim",
                    parameters = buildJsonObject {
                        put("p_claim_id", claimId)
                    }
                )
            }

            "Ditolak" -> {
                // Penolakan hanya melalui RPC
                supabase.postgrest.rpc(
                    "reject_claim",
                    parameters = buildJsonObject {
                        put("p_claim_id", claimId)
                        put("p_reason", rejectionNote ?: "")
                    }
                )
            }

            "Selesai" -> {
                // Penyelesaian hanya melalui RPC confirm_handover
                return confirmHandover(claimId)
            }

            else -> error("Status klaim tidak valid.")
        }

        val updatedClaim = getClaimById(claimId)
            ?: error("Data klaim tidak ditemukan setelah diperbarui.")

        // Update status laporan di tabel reports menjadi HANDOVER_PENDING jika klaim disetujui
        if (status == "Diproses") {
            runCatching {
                supabase.from("reports").update({
                    set("status", "HANDOVER_PENDING")
                }) {
                    filter { eq("id", updatedClaim.reportId) }
                }
            }
        }

        return updatedClaim
    }


    suspend fun confirmHandover(claimId: String): ClaimRow {

        // Jalankan validasi dan penyelesaian melalui RPC Supabase
        supabase.postgrest.rpc(
            "confirm_handover",
            parameters = buildJsonObject {
                put("p_claim_id", claimId)
            }
        )

        // Ambil data terbaru setelah RPC berhasil
        val updatedClaim = getClaimById(claimId)
            ?: error("Data klaim tidak ditemukan setelah serah terima.")

        // Pastikan status laporan di tabel reports menjadi COMPLETED
        runCatching {
            supabase.from("reports").update({
                set("status", "COMPLETED")
            }) {
                filter { eq("id", updatedClaim.reportId) }
            }
        }

        return updatedClaim
    }
}