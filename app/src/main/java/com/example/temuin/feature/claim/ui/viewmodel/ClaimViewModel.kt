package com.example.temuin.feature.claim.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.temuin.feature.claim.data.model.Claim
import com.example.temuin.feature.claim.data.model.FoundItem
import com.example.temuin.feature.claim.data.model.toClaim
import com.example.temuin.feature.claim.data.repository.ClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseFoundItemRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ClaimViewModel(
    private val repository: ClaimRepository,
    private val supabaseRepository: SupabaseClaimRepository,
    private val foundItemRepository: SupabaseFoundItemRepository
) : ViewModel() {

    var foundItems =
        mutableStateOf<List<FoundItem>>(emptyList())
        private set

    var claims =
        mutableStateOf<List<Claim>>(emptyList())
        private set

    var selectedClaim =
        mutableStateOf<Claim?>(null)
        private set

    var incomingClaims =
        mutableStateOf<List<Claim>>(emptyList())
        private set

    var isLoading =
        mutableStateOf(false)
        private set

    var isSubmitting =
        mutableStateOf(false)
        private set

    var errorMessage =
        mutableStateOf<String?>(null)
        private set

    var submitError =
        mutableStateOf<String?>(null)
        private set

    // MEMUAT BARANG TEMUAN
    fun loadFoundItems() {

        viewModelScope.launch {

            isLoading.value = true
            errorMessage.value = null

            try {

                foundItems.value =
                    foundItemRepository.getFoundItems()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Gagal memuat barang temuan."

            } finally {

                isLoading.value = false
            }
        }
    }

    // MENCARI BARANG TEMUAN
    fun getFoundItemById(
        itemId: String
    ): FoundItem? {

        return foundItems.value.firstOrNull {
            it.id == itemId
        }
    }

    // MEMUAT KLAIM PENGGUNA
    fun loadClaims(userId: String = "") {

        viewModelScope.launch {

            isLoading.value = true
            errorMessage.value = null

            try {

                claims.value =
                    supabaseRepository
                        .getMyClaims()
                        .map {
                            it.toClaim()
                        }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Gagal memuat riwayat klaim."

            } finally {

                isLoading.value = false
            }
        }
    }

    // MENGIRIM KLAIM BARU
    fun submitClaim(
        claim: Claim,
        onSuccess: () -> Unit = {}
    ) {

        if (isSubmitting.value) return

        if (claim.userId.isBlank()) {

            submitError.value =
                "Silakan login terlebih dahulu."

            return
        }

        if (claim.itemId.isBlank()) {

            submitError.value =
                "ID laporan tidak ditemukan."

            return
        }

        if (claim.reportOwnerId == claim.userId) {

            submitError.value =
                "Kamu tidak dapat mengklaim laporan milik sendiri."

            return
        }

        if (claim.claimDescription.isBlank()) {

            submitError.value =
                "Bukti kepemilikan wajib diisi."

            return
        }

        if (claim.whatsapp.isBlank()) {

            submitError.value =
                "Nomor WhatsApp wajib diisi."

            return
        }

        viewModelScope.launch {

            isSubmitting.value = true
            submitError.value = null

            val createdClaim = try {

                // Mengambil data klaim terbaru
                val latestClaims =
                    supabaseRepository
                        .getMyClaims()
                        .map {
                            it.toClaim()
                        }

                claims.value = latestClaims

                // Mencegah pengajuan aktif ganda
                val alreadySubmitted =
                    latestClaims.any {

                        it.itemId == claim.itemId &&
                                it.userId == claim.userId &&
                                it.status != "Ditolak"
                    }

                if (alreadySubmitted) {

                    error(
                        "Kamu sudah mengajukan klaim untuk barang ini."
                    )
                }

                // Memastikan status laporan terbaru
                val foundItem =
                    foundItemRepository
                        .getFoundItemById(claim.itemId)
                        ?: error(
                            "Laporan barang tidak ditemukan."
                        )

                if (foundItem.ownerId == claim.userId) {

                    error(
                        "Kamu tidak dapat mengklaim laporan milik sendiri."
                    )
                }

                if (
                    foundItem.status !in listOf(
                        "Tersedia",
                        "ACTIVE",
                        "CLAIM_PENDING"
                    )
                ) {

                    error(
                        "Barang sudah tidak dapat diklaim."
                    )
                }

                // INSERT KE SUPABASE
                supabaseRepository.submitClaim(
                    reportId = claim.itemId,

                    claimDescription =
                        claim.claimDescription.trim(),

                    whatsapp =
                        claim.whatsapp.trim(),

                    pickupLocation =
                        claim.pickupLocation,

                    evidenceUrl =
                        claim.evidenceUri,

                    claimantName =
                        claim.claimantName
                ).toClaim()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                submitError.value =
                    e.message
                        ?: "Pengajuan klaim gagal."

                null

            } finally {

                isSubmitting.value = false
            }

            // Jika INSERT gagal, tetap di halaman form
            if (createdClaim == null) {
                return@launch
            }

            // Memperbarui state dengan hasil INSERT
            selectedClaim.value = createdClaim

            claims.value = listOf(createdClaim) +
                    claims.value.filterNot {
                        it.id == createdClaim.id
                    }

            // Navigasi hanya setelah berhasil
            onSuccess()
        }
    }

    // MEMUAT DETAIL KLAIM
    fun getClaimById(claimId: String) {

        viewModelScope.launch {

            try {

                selectedClaim.value =
                    supabaseRepository
                        .getClaimById(claimId)
                        ?.toClaim()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Gagal memuat detail klaim."
            }
        }
    }

    // MEMUAT PENGAJUAN KLAIM MASUK
    fun loadIncomingClaims(
        reportOwnerId: String = ""
    ) {

        viewModelScope.launch {

            isLoading.value = true

            try {

                incomingClaims.value =
                    supabaseRepository
                        .getIncomingClaims()
                        .map {
                            it.toClaim()
                        }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Gagal memuat klaim masuk."

            } finally {

                isLoading.value = false
            }
        }
    }

    // MENYETUJUI ATAU MENOLAK KLAIM
    fun respondToClaim(
        claimId: String,
        approved: Boolean,
        rejectionNote: String? = null
    ) {

        viewModelScope.launch {

            isLoading.value = true
            errorMessage.value = null

            try {

                val updatedClaim =
                    supabaseRepository
                        .updateClaimStatus(
                            claimId = claimId,

                            status = if (approved) {
                                "Diproses"
                            } else {
                                "Ditolak"
                            },

                            rejectionNote =
                                if (approved) {
                                    null
                                } else {
                                    rejectionNote
                                }
                        )
                        .toClaim()

                selectedClaim.value =
                    updatedClaim

                incomingClaims.value =
                    incomingClaims.value.map {

                        if (it.id == updatedClaim.id) {
                            updatedClaim
                        } else {
                            it
                        }
                    }

                loadIncomingClaims()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Gagal memperbarui klaim."

            } finally {

                isLoading.value = false
            }
        }
    }

    // KONFIRMASI SERAH TERIMA
    fun confirmHandover(claimId: String) {

        viewModelScope.launch {

            isLoading.value = true
            errorMessage.value = null

            try {

                val updatedClaim =
                    supabaseRepository
                        .confirmHandover(claimId)
                        .toClaim()

                selectedClaim.value =
                    updatedClaim

                claims.value =
                    claims.value.map {

                        if (it.id == updatedClaim.id) {
                            updatedClaim
                        } else {
                            it
                        }
                    }

                incomingClaims.value =
                    incomingClaims.value.map {

                        if (it.id == updatedClaim.id) {
                            updatedClaim
                        } else {
                            it
                        }
                    }

                // Penting untuk integrasi review
                loadClaims()

                loadIncomingClaims()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage.value =
                    e.message
                        ?: "Konfirmasi serah terima gagal."

            } finally {

                isLoading.value = false
            }
        }
    }

    // MEMBERSIHKAN ERROR FORM
    fun clearSubmitError() {

        submitError.value = null
    }

    // MEMBERSIHKAN ERROR UMUM
    fun clearError() {

        errorMessage.value = null
    }
}