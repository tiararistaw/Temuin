
package com.example.temuin.feature.claim.ui.viewmodel
import com.example.temuin.feature.claim.data.model.FoundResponseDto
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.temuin.feature.claim.data.model.Claim
import com.example.temuin.feature.claim.data.model.FoundItem
import com.example.temuin.feature.claim.data.repository.ClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseFoundItemRepository
import com.example.temuin.feature.claim.data.repository.SupabaseFoundResponseRepository
import kotlinx.coroutines.launch

class ClaimViewModel(
    private val repository: ClaimRepository,
    private val supabaseRepository: SupabaseClaimRepository,
    private val foundItemRepository: SupabaseFoundItemRepository,
    private val foundResponseRepository: SupabaseFoundResponseRepository =
        SupabaseFoundResponseRepository()
) : ViewModel() {

    var foundItems = mutableStateOf<List<FoundItem>>(emptyList())
        private set

    var claims = mutableStateOf<List<Claim>>(emptyList())
        private set

    var foundResponses = mutableStateOf<List<FoundResponseDto>>(emptyList())
        private set

    var selectedClaim = mutableStateOf<Claim?>(null)
        private set

    var incomingClaims = mutableStateOf<List<Claim>>(emptyList())
        private set

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    // Mengambil daftar barang temuan
    fun loadFoundItems() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                foundItems.value = foundItemRepository.getFoundItems()
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    fun getFoundItemById(itemId: String): FoundItem? {
        return foundItems.value.find { it.id == itemId }
    }

    // Mengambil riwayat klaim milik pengguna
    fun loadClaims(userId: String = "") {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                claims.value = supabaseRepository.getMyClaims()
                    .map { it.toClaim() }
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    // Mengambil riwayat informasi penemuan milik pengguna
    fun loadMyFoundResponses() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                foundResponses.value = foundResponseRepository.getMyFoundResponses()
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    // Mengajukan klaim kepemilikan barang FOUND

    fun submitClaim(
        claim: Claim,
        claimType: String = "CLAIM",
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                val createdRow = supabaseRepository.submitClaim(
                    reportId = claim.itemId,
                    claimDescription = claim.claimDescription,
                    whatsapp = claim.whatsapp,
                    pickupLocation = claim.pickupLocation,
                    evidenceUrl = claim.evidenceUri,
                    claimantName = claim.claimantName,
                    claimType = claimType
                )

                val createdClaim = createdRow.toClaim()

                claims.value = listOf(createdClaim) +
                        claims.value.filter { it.id != createdClaim.id }

                onSuccess()

            } catch (e: Exception) {
                val message = e.message
                    ?: "Gagal mengirim pengajuan."

                errorMessage.value = message
                onError(message)

            } finally {
                isLoading.value = false
            }
        }
    }

    // Mengirim informasi penemuan untuk laporan LOST
    // Mengirim informasi penemuan untuk laporan LOST
    fun submitFoundResponse(
        reportId: String,
        description: String,
        whatsapp: String,
        finderName: String? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                val createdResponse = foundResponseRepository.submitFoundResponse(
                    reportId = reportId,
                    description = description,
                    whatsapp = whatsapp,
                    finderName = finderName
                )

                // Memperbarui riwayat secara langsung
                foundResponses.value = listOf(createdResponse) +
                        foundResponses.value.filter { it.id != createdResponse.id }

                onSuccess()

            } catch (e: Exception) {
                val message = e.message
                    ?: "Gagal mengirim informasi penemuan."

                errorMessage.value = message
                onError(message)

            } finally {
                isLoading.value = false
            }
        }
    }

    // Mengambil detail klaim berdasarkan ID
    fun getClaimById(claimId: String) {
        viewModelScope.launch {
            try {
                selectedClaim.value =
                    supabaseRepository.getClaimById(claimId)?.toClaim()
            } catch (e: Exception) {
                errorMessage.value = e.message
            }
        }
    }

    // Mengambil klaim yang masuk pada laporan milik pengguna
    fun loadIncomingClaims(reportOwnerId: String = "") {
        viewModelScope.launch {
            isLoading.value = true

            try {
                incomingClaims.value =
                    supabaseRepository.getIncomingClaims()
                        .map { it.toClaim() }
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }

    // Pemilik barang menerima atau menolak klaim
    fun respondToClaim(
        claimId: String,
        approved: Boolean,
        rejectionNote: String? = null
    ) {
        viewModelScope.launch {
            try {
                selectedClaim.value = supabaseRepository.updateClaimStatus(
                    claimId = claimId,
                    status = if (approved) "Diproses" else "Ditolak",
                    rejectionNote = if (approved) null else rejectionNote
                ).toClaim()

                loadIncomingClaims()

            } catch (e: Exception) {
                errorMessage.value = e.message
            }
        }
    }

    // Konfirmasi serah terima barang
    fun confirmHandover(
        claimId: String,
        onSuccess: (Claim) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                isLoading.value = true
                errorMessage.value = null

                // Update data di Supabase
                val updatedRow = supabaseRepository.confirmHandover(claimId)

                // Konversi ke model Claim
                val updatedClaim = updatedRow.toClaim()

                // Perbarui state lokal secara menyeluruh
                selectedClaim.value = updatedClaim

                claims.value = if (claims.value.any { it.id == claimId }) {
                    claims.value.map { if (it.id == claimId) updatedClaim else it }
                } else {
                    listOf(updatedClaim) + claims.value
                }

                incomingClaims.value = if (incomingClaims.value.any { it.id == claimId }) {
                    incomingClaims.value.map { if (it.id == claimId) updatedClaim else it }
                } else {
                    listOf(updatedClaim) + incomingClaims.value
                }

                // Jalankan callback setelah update berhasil
                onSuccess(updatedClaim)

            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Gagal mengonfirmasi penerimaan barang."
            } finally {
                isLoading.value = false
            }
        }
    }
}

// Mengubah ClaimRow dari Supabase menjadi model Claim
private fun com.example.temuin.feature.claim.data.model.ClaimRow.toClaim(): Claim {
    return Claim(
        id = id,
        userId = claimantId,
        itemId = reportId,
        claimType = claimType,
        itemName = itemName,
        claimDescription = claimDescription,
        whatsapp = whatsapp.orEmpty(),
        pickupLocation = pickupLocation.orEmpty(),
        evidenceUri = evidenceUrl,
        claimDate = createdAt,
        status = status,
        reportOwnerId = reportOwnerId.orEmpty(),
        reportOwnerName = reportOwnerName.orEmpty(),
        claimantName = claimantName.orEmpty(),
        rejectionNote = rejectionNote,
        handoverConfirmed = handoverConfirmed
    )
}
