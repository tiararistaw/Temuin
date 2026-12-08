package com.example.temuin.feature.report.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.temuin.feature.claim.ui.viewmodel.ClaimViewModel
import com.example.temuin.feature.report.data.model.Report
import com.example.temuin.feature.report.data.model.ReportStatus
import com.example.temuin.feature.report.data.model.ReportType
import com.example.temuin.feature.report.ui.viewmodel.ReportViewModel
import com.example.temuin.feature.review.ui.components.*
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
@Composable
fun StatusPill(status: String) {

    val color = when (status) {

        "Menunggu" -> Color(0xFF9A5B00)

        "Diproses" -> Color(0xFF4569B0)

        "Selesai" -> TemuinTeal

        else -> Color(0xFFB54747)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = .12f)
    ) {

        Text(
            text = status.uppercase(),
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 5.dp
            )
        )
    }
}

@Composable
fun ReportProgressScreen(
    viewModel: ReportViewModel,
    claimViewModel: ClaimViewModel,
    reviewViewModel: ReviewViewModel,
    reportId: String,
    ownerId: String,
    onBack: () -> Unit,
    onRate: (Report) -> Unit
) {

    val state by viewModel.uiState.collectAsState()

    val context = LocalContext.current

    val report = state.reports.firstOrNull {
        it.id == reportId
    }

    val claims by claimViewModel.incomingClaims

    val reviewState by
    reviewViewModel.uiState.collectAsState()

    val completedClaim = claims.firstOrNull {
        it.itemId == reportId &&
                (it.status == "Selesai" || report?.status == ReportStatus.COMPLETED)
    }

    val alreadyReviewed =
        completedClaim != null &&
                reviewState.writtenReviews.any {
                    (it.claimId == completedClaim.id || it.reportId == reportId) &&
                            it.reviewerId == ownerId
                }

    var showRejectDialog by remember {
        mutableStateOf(false)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var rejectionNote by remember {
        mutableStateOf("")
    }

    LaunchedEffect(reportId, ownerId) {

        claimViewModel.loadIncomingClaims(ownerId)

        viewModel.load(ownerId)

        reviewViewModel.loadWrittenReviews(ownerId)
    }

    val incomingClaim =
        completedClaim ?: claims.firstOrNull {

            it.itemId == reportId
        }

    val status = report?.status

    val claimStatus = incomingClaim?.status

    val selectedClaim by
    claimViewModel.selectedClaim

    val claimLoading by
    claimViewModel.isLoading

    val claimError by
    claimViewModel.errorMessage

    // Refresh laporan setelah status klaim berubah
    LaunchedEffect(
        selectedClaim?.id,
        selectedClaim?.status,
        selectedClaim?.handoverConfirmed
    ) {

        if (selectedClaim?.itemId == reportId) {

            viewModel.load(ownerId)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(TemuinBackground)
    ) {

        TemuinTopBar(
            title = "Progres Laporan",
            onBack = onBack
        )

        if (report == null) {

            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                if (state.isLoading) {

                    CircularProgressIndicator(
                        color = TemuinTeal
                    )

                } else {

                    Text(
                        "Laporan tidak ditemukan",
                        color = TemuinMuted
                    )
                }
            }

            return@Column
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // STATUS TERKINI
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {

                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            "STATUS TERKINI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TemuinTeal
                        )

                        Box(
                            Modifier
                                .size(8.dp)
                                .background(
                                    TemuinTeal,
                                    CircleShape
                                )
                        )
                    }

                    Text(
                        status?.label ?: "Aktif",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TemuinDark
                    )

                    Text(
                        when (status) {

                            ReportStatus.COMPLETED ->
                                "Laporan selesai! Terima kasih telah membantu proses pengembalian barang."

                            ReportStatus.HANDOVER_PENDING ->
                                "Klaim telah disetujui. Lanjutkan serah terima barang dengan pengaju klaim."

                            ReportStatus.CLAIM_PENDING ->
                                "Ada pengajuan kepemilikan yang perlu kamu tinjau."

                            else ->
                                if (report.type == ReportType.LOST) {

                                    "Laporanmu aktif dan dapat dilihat komunitas."

                                } else {

                                    "Laporan barang temuanmu aktif dan menunggu pengajuan klaim."
                                }
                        },
                        fontSize = 12.sp,
                        color = TemuinMuted
                    )
                }
            }

            // PESAN KESALAHAN KLAIM
            if (!claimError.isNullOrBlank()) {

                Text(
                    text = claimError.orEmpty(),
                    color = Color(0xFFB54747),
                    fontSize = 12.sp
                )
            }

            // LOADING
            if (claimLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = TemuinTeal
                )
            }

            // PERJALANAN LAPORAN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {

                Column(
                    Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        "Perjalanan Laporan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TemuinDark
                    )

                    val steps =
                        if (report.type == ReportType.FOUND) {

                            listOf(

                                Triple(
                                    "Laporan Dipublikasikan",
                                    "Tersedia publik di Temuin",
                                    true
                                ),

                                Triple(
                                    "Pengajuan Klaim Masuk",
                                    if (claimStatus != null) {
                                        "Tersedia pengajuan klaim"
                                    } else {
                                        "Menunggu pengaju klaim"
                                    },
                                    claimStatus != null
                                ),

                                Triple(
                                    "Serah Terima Disepakati",
                                    if (
                                        status == ReportStatus.HANDOVER_PENDING ||
                                        status == ReportStatus.COMPLETED
                                    ) {
                                        "Disepakati"
                                    } else {
                                        "Menunggu tahap sebelumnya"
                                    },
                                    status == ReportStatus.HANDOVER_PENDING ||
                                            status == ReportStatus.COMPLETED
                                ),

                                Triple(
                                    "Selesai",
                                    if (status == ReportStatus.COMPLETED) {
                                        "Selesai"
                                    } else {
                                        "Menunggu tahap sebelumnya"
                                    },
                                    status == ReportStatus.COMPLETED
                                )
                            )

                        } else {

                            listOf(

                                Triple(
                                    "Laporan Dipublikasikan",
                                    "Tersedia publik di Temuin",
                                    true
                                ),

                                Triple(
                                    "Informasi Penemuan Masuk",
                                    if (
                                        status == ReportStatus.CLAIM_PENDING ||
                                        status == ReportStatus.HANDOVER_PENDING ||
                                        status == ReportStatus.COMPLETED ||
                                        claimStatus != null
                                    ) {
                                        "Tersedia informasi penemuan"
                                    } else {
                                        "Menunggu laporan penemuan"
                                    },
                                    status == ReportStatus.CLAIM_PENDING ||
                                            status == ReportStatus.HANDOVER_PENDING ||
                                            status == ReportStatus.COMPLETED ||
                                            claimStatus != null
                                ),

                                Triple(
                                    "Serah Terima Disepakati",
                                    if (
                                        status == ReportStatus.HANDOVER_PENDING ||
                                        status == ReportStatus.COMPLETED
                                    ) {
                                        "Disepakati"
                                    } else {
                                        "Menunggu tahap sebelumnya"
                                    },
                                    status == ReportStatus.HANDOVER_PENDING ||
                                            status == ReportStatus.COMPLETED
                                ),

                                Triple(
                                    "Selesai",
                                    if (status == ReportStatus.COMPLETED) {
                                        "Selesai"
                                    } else {
                                        "Menunggu tahap sebelumnya"
                                    },
                                    status == ReportStatus.COMPLETED
                                )
                            )
                        }

                    steps.forEachIndexed { index, step ->

                        Row(
                            verticalAlignment = Alignment.Top
                        ) {

                            Column(
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Surface(
                                    shape = CircleShape,
                                    color = if (step.third) {
                                        TemuinTeal
                                    } else {
                                        Color(0xFFE5E7EB)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {

                                    Box(
                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        if (step.third) {

                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier =
                                                    Modifier.size(16.dp)
                                            )

                                        } else {

                                            Text(
                                                "${index + 1}",
                                                fontSize = 11.sp,
                                                fontWeight =
                                                    FontWeight.Bold,
                                                color = TemuinMuted
                                            )
                                        }
                                    }
                                }

                                if (index != steps.lastIndex) {

                                    Box(
                                        Modifier
                                            .width(2.dp)
                                            .height(34.dp)
                                            .background(
                                                if (step.third) {
                                                    TemuinTeal
                                                } else {
                                                    Color(0xFFE5E7EB)
                                                }
                                            )
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier =
                                    Modifier.padding(top = 2.dp)
                            ) {

                                Text(
                                    text = step.first,
                                    fontWeight = if (step.third) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = if (step.third) {
                                        TemuinDark
                                    } else {
                                        TemuinMuted
                                    },
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = step.second,
                                    fontSize = 11.sp,
                                    color = TemuinMuted
                                )
                            }
                        }
                    }
                }
            }

            // PENGAJUAN KLAIM / PENEMUAN MASUK
            if (
                incomingClaim != null &&
                status != ReportStatus.COMPLETED
            ) {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        if (report.type == ReportType.LOST) "INFORMASI PENEMUAN MASUK" else "PENGAJUAN KLAIM MASUK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TemuinTeal
                    )

                    Text(
                        if (report.type == ReportType.LOST) "Tinjau laporan penemuan barangmu" else "Tinjau bukti kepemilikan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TemuinDark
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation =
                            CardDefaults.cardElevation(1.dp)
                    ) {

                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                InitialAvatar(
                                    incomingClaim.claimantName,
                                    42
                                )

                                Spacer(Modifier.width(10.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text =
                                            incomingClaim.claimantName,
                                        fontWeight =
                                            FontWeight.SemiBold,
                                        color = TemuinDark
                                    )

                                    Text(
                                        text =
                                            "${incomingClaim.claimDate} • #${incomingClaim.id}",
                                        fontSize = 11.sp,
                                        color = TemuinMuted
                                    )
                                }

                                StatusPill(
                                    claimStatus ?: "Menunggu"
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TemuinBackground,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Text(
                                    incomingClaim.claimDescription,
                                    modifier =
                                        Modifier.padding(12.dp),
                                    fontSize = 12.sp,
                                    color = TemuinDark
                                )
                            }

                            when (claimStatus) {

                                "Menunggu" -> {

                                    Row(
                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {

                                        OutlinedButton(
                                            onClick = {
                                                showRejectDialog = true
                                            },
                                            enabled = !claimLoading,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp),
                                            shape =
                                                RoundedCornerShape(14.dp),
                                            colors =
                                                ButtonDefaults.outlinedButtonColors(
                                                    contentColor =
                                                        Color(0xFFB54747)
                                                )
                                        ) {

                                            Text(
                                                "Tolak",
                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                        }

                                        Button(
                                            onClick = {

                                                claimViewModel.respondToClaim(
                                                    incomingClaim.id,
                                                    approved = true
                                                )
                                            },
                                            enabled = !claimLoading,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(46.dp),
                                            shape =
                                                RoundedCornerShape(14.dp),
                                            colors =
                                                ButtonDefaults.buttonColors(
                                                    containerColor =
                                                        TemuinTeal
                                                )
                                        ) {

                                            Text(
                                                "Setujui Klaim",
                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                "Diproses" -> {

                                    val isHandoverReady =
                                        incomingClaim.handoverConfirmed
                                    val isLostReport = report.type == ReportType.LOST

                                    Text(
                                        if (isLostReport) {
                                            if (isHandoverReady) {
                                                "Penemu telah mengonfirmasi penyerahan barang. Silakan konfirmasi bahwa barang telah kamu terima."
                                            } else {
                                                "Jika barang sudah kamu terima dari penemu, silakan selesaikan pengajuan ini."
                                            }
                                        } else {
                                            if (isHandoverReady) {
                                                "Pengaju klaim telah mengonfirmasi penerimaan barang. Silakan lakukan konfirmasi akhir serah terima."
                                            } else {
                                                "Jika barang sudah kamu serahkan ke pemilik, silakan selesaikan pengajuan ini."
                                            }
                                        },
                                        color = if (isHandoverReady) {
                                            TemuinDark
                                        } else {
                                            Color(0xFFB7791F)
                                        },
                                        fontSize = 12.sp,
                                        fontWeight =
                                            if (isHandoverReady) {
                                                FontWeight.Normal
                                            } else {
                                                FontWeight.Medium
                                            }
                                    )

                                    Button(
                                        onClick = {

                                            claimViewModel.confirmHandover(
                                                incomingClaim.id
                                            )
                                        },
                                        enabled = !claimLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape =
                                            RoundedCornerShape(14.dp),
                                        colors =
                                            ButtonDefaults.buttonColors(
                                                containerColor =
                                                    TemuinTeal
                                            )
                                    ) {

                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier =
                                                Modifier.size(18.dp)
                                        )

                                        Spacer(Modifier.width(6.dp))

                                        Text(
                                            if (isLostReport)
                                                "Konfirmasi Barang Diterima"
                                            else
                                                "Konfirmasi Barang Diserahkan",
                                            fontWeight =
                                                FontWeight.Bold
                                        )
                                    }
                                }

                                "Ditolak" -> {

                                    Text(
                                        "Pengajuan klaim ditolak. Alasan: ${
                                            incomingClaim.rejectionNote
                                                .orEmpty()
                                                .ifBlank {
                                                    "Bukti kepemilikan belum sesuai."
                                                }
                                        }",
                                        color = Color(0xFFB54747),
                                        fontSize = 12.sp
                                    )
                                }

                                "Selesai" -> {

                                    Text(
                                        "Serah terima telah dikonfirmasi.",
                                        color = TemuinTeal,
                                        fontWeight =
                                            FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

            } else if (
                report.type == ReportType.FOUND &&
                status != ReportStatus.COMPLETED
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            "Belum ada pengajuan klaim",
                            fontWeight = FontWeight.Bold,
                            color = TemuinDark
                        )

                        Text(
                            "Pengajuan dari pengguna lain akan muncul di halaman progres laporan ini.",
                            color = TemuinMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // LAPORAN BARANG HILANG TANPA PENEMU
            if (
                report.type == ReportType.LOST &&
                incomingClaim == null &&
                status != ReportStatus.COMPLETED
            ) {

                Button(
                    onClick = {
                        viewModel.markCompleted(
                            reportId = report.id,
                            onSuccess = {
                                claimViewModel.loadIncomingClaims(ownerId)
                                claimViewModel.loadClaims()

                                Toast.makeText(
                                    context,
                                    "Laporan dan pengembalian berhasil diselesaikan!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onError = { message ->
                                Toast.makeText(
                                    context,
                                    message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    },
                    enabled = !claimLoading && !state.isLoading &&
                            !state.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TemuinTeal
                    )
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Memperbarui...")
                    } else {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Tandai Barang Telah Ditemukan")
                    }
                }
            }

            // PROSES SELESAI DAN REVIEW
            if (
                status == ReportStatus.COMPLETED ||
                completedClaim != null
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation =
                        CardDefaults.cardElevation(1.dp)
                ) {

                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Surface(
                                shape = CircleShape,
                                color = TemuinTeal,
                                modifier = Modifier.size(32.dp)
                            ) {

                                Box(
                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier =
                                            Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column {

                                Text(
                                    "PROSES SELESAI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuinTeal
                                )

                                Text(
                                    "Laporan telah diselesaikan",
                                    fontWeight = FontWeight.Bold,
                                    color = TemuinDark
                                )
                            }
                        }

                        if (completedClaim != null) {

                            Text(
                                "Serah terima telah selesai. Kamu dapat memberikan ulasan kepada pengaju klaim.",
                                fontSize = 12.sp,
                                color = TemuinMuted
                            )

                            Text(
                                "Pengaju: ${completedClaim.claimantName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuinDark
                            )

                            if (alreadyReviewed) {

                                OutlinedButton(
                                    onClick = {
                                        onRate(report)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape =
                                        RoundedCornerShape(14.dp)
                                ) {

                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier =
                                            Modifier.size(18.dp)
                                    )

                                    Spacer(Modifier.width(6.dp))

                                    Text(
                                        "Lihat / Edit Ulasan",
                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }

                            } else {

                                Button(
                                    onClick = {
                                        onRate(report)
                                    },
                                    enabled = !reviewState.isSaving,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors =
                                        ButtonDefaults.buttonColors(
                                            containerColor =
                                                TemuinTeal
                                        ),
                                    shape =
                                        RoundedCornerShape(14.dp)
                                ) {

                                    Icon(
                                        Icons.Outlined.Star,
                                        contentDescription = null,
                                        modifier =
                                            Modifier.size(18.dp)
                                    )

                                    Spacer(Modifier.width(6.dp))

                                    Text(
                                        "Beri Rating",
                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }
                            }

                        } else {

                            Text(
                                "Tidak ada klaim selesai yang dapat diberikan ulasan.",
                                fontSize = 12.sp,
                                color = TemuinMuted
                            )
                        }
                    }
                }
            }

            // HAPUS LAPORAN
            if (
                status == ReportStatus.ACTIVE &&
                report.ownerId == ownerId
            ) {

                OutlinedButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        Color(0xFFB54747)
                    ),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor =
                                Color(0xFFB54747)
                        )
                ) {

                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        "Hapus Laporan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // DIALOG HAPUS LAPORAN
    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {

                Text(
                    "Hapus Laporan",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    "Apakah kamu yakin ingin menghapus laporan \"${report?.itemName ?: "ini"}\"? Tindakan ini tidak dapat dibatalkan."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        showDeleteDialog = false

                        viewModel.deleteReport(
                            reportId,
                            onSuccess = onBack
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFFB54747)
                    )
                ) {

                    Text(
                        "Hapus",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
    }

    // DIALOG PENOLAKAN KLAIM
    if (showRejectDialog) {

        AlertDialog(
            onDismissRequest = {
                showRejectDialog = false
            },

            title = {

                Text("Tolak Pengajuan Klaim")
            },

            text = {

                OutlinedTextField(
                    value = rejectionNote,
                    onValueChange = {
                        rejectionNote = it
                    },
                    label = {
                        Text("Alasan penolakan")
                    },
                    minLines = 2
                )
            },

            confirmButton = {

                TextButton(
                    enabled =
                        rejectionNote.isNotBlank() &&
                                incomingClaim != null,

                    onClick = {

                        incomingClaim?.let { claim ->

                            claimViewModel.respondToClaim(
                                claim.id,
                                approved = false,
                                rejectionNote =
                                    rejectionNote.trim()
                            )
                        }

                        showRejectDialog = false

                        rejectionNote = ""
                    }
                ) {

                    Text("Kirim Penolakan")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showRejectDialog = false
                    }
                ) {

                    Text("Batal")
                }
            }
        )
    }
}