package com.example.temuin.feature.review.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.temuin.feature.review.data.model.Review
import com.example.temuin.feature.review.data.repository.ReviewRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(

    val reviews: List<Review> = emptyList(),

    val writtenReviews: List<Review> = emptyList(),

    val receivedReviews: List<Review> = emptyList(),

    val isLoading: Boolean = false,

    val isSaving: Boolean = false,

    val error: String? = null

) {

    val averageRating: Double
        get() = receivedReviews
            .map { it.rating }
            .average()
            .takeUnless { it.isNaN() } ?: 0.0

    val reviewCount: Int
        get() = receivedReviews.size
}

class ReviewViewModel(
    private val repository: ReviewRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ReviewUiState())

    val uiState = _uiState.asStateFlow()

    private var currentUserId = ""

    private var viewedUserId = ""

    private var reviewsJob: Job? = null

    private var writtenJob: Job? = null

    private var receivedJob: Job? = null

    private var mutationJob: Job? = null

    fun initialize(userId: String) {

        if (currentUserId != userId) {

            clearState()

            currentUserId = userId
        }

        if (userId.isBlank()) return

        loadWrittenReviews(userId)

        loadReceivedReviews(userId)
    }

    // Memuat ulasan pengguna lain
    fun loadReviews(userId: String) {

        if (userId.isBlank()) return

        viewedUserId = userId

        reviewsJob?.cancel()

        reviewsJob = viewModelScope.launch {

            _uiState.update {

                it.copy(
                    reviews = emptyList(),
                    isLoading = true,
                    error = null
                )
            }

            try {

                val rows =
                    repository.getReviewsForUser(userId)

                _uiState.update {

                    it.copy(
                        reviews = rows,
                        isLoading = false
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {

                    it.copy(
                        isLoading = false,
                        error = e.message
                            ?: "Gagal memuat ulasan"
                    )
                }
            }
        }
    }

    // Memuat ulasan yang ditulis sendiri
    fun loadWrittenReviews(userId: String) {

        if (userId.isBlank()) return

        writtenJob?.cancel()

        writtenJob = viewModelScope.launch {

            try {

                val rows =
                    repository.getReviewsWrittenBy(userId)

                _uiState.update {

                    it.copy(
                        writtenReviews = rows
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                setError(e)
            }
        }
    }

    // Memuat ulasan yang diterima sendiri
    fun loadReceivedReviews(userId: String) {

        if (userId.isBlank()) return

        receivedJob?.cancel()

        receivedJob = viewModelScope.launch {

            try {

                val rows =
                    repository.getReviewsForUser(userId)

                _uiState.update {

                    it.copy(
                        receivedReviews = rows
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                setError(e)
            }
        }
    }

    // Mencari ulasan dari data yang sudah tersedia di memori
    fun getReviewById(id: String): Review? {
        return _uiState.value.writtenReviews
            .firstOrNull { it.id == id }
    }

    // Mengambil ulasan berdasarkan ID langsung dari repository
    fun loadReviewById(
        userId: String,
        reviewId: String,
        onResult: (Review?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val review = repository.getReviewById(
                    userId = userId,
                    reviewId = reviewId
                )

                onResult(review)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                setError(e)
                onResult(null)
            }
        }
    }

    // CREATE
    fun addReview(
        review: Review,
        onComplete: () -> Unit
    ) {

        mutate(onComplete) {

            repository.addReview(review)
        }
    }

    // UPDATE
    fun updateReview(
        review: Review,
        onComplete: () -> Unit
    ) {

        mutate(onComplete) {

            repository.updateReview(review)
        }
    }

    // DELETE
    fun deleteReview(
        review: Review,
        onComplete: () -> Unit = {}
    ) {
        mutate(onComplete) {
            repository.deleteReview(review.id)
        }
    }

    private fun mutate(
        onComplete: () -> Unit = {},
        action: suspend () -> Unit
    ) {

        if (_uiState.value.isSaving) return

        mutationJob = viewModelScope.launch {

            _uiState.update {

                it.copy(
                    isSaving = true,
                    error = null
                )
            }

            try {

                action()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.update {

                    it.copy(
                        isSaving = false,
                        error = e.message
                            ?: "Gagal menyimpan ulasan"
                    )
                }

                return@launch
            }

            // Refresh riwayat sebelum kembali ke halaman
            // sebelumnya agar tombol rating ikut diperbarui
            if (currentUserId.isNotBlank()) {

                writtenJob?.cancel()

                try {

                    val rows =
                        repository.getReviewsWrittenBy(
                            currentUserId
                        )

                    _uiState.update {

                        it.copy(
                            writtenReviews = rows
                        )
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    setError(e)
                }

                loadReceivedReviews(currentUserId)
            }

            if (viewedUserId.isNotBlank()) {

                loadReviews(viewedUserId)
            }

            _uiState.update {

                it.copy(isSaving = false)
            }

            onComplete()
        }
    }

    private fun setError(e: Exception) {

        _uiState.update {

            it.copy(
                error = e.message
                    ?: "Terjadi kesalahan"
            )
        }
    }

    fun clearError() {

        _uiState.update {

            it.copy(error = null)
        }
    }

    fun clearState() {

        reviewsJob?.cancel()

        writtenJob?.cancel()

        receivedJob?.cancel()

        mutationJob?.cancel()

        currentUserId = ""

        viewedUserId = ""

        _uiState.value = ReviewUiState()
    }
}