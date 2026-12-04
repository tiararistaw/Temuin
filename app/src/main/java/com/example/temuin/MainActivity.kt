package com.example.temuin

import androidx.compose.runtime.rememberUpdatedState
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

// AUTH
import com.example.temuin.feature.auth.data.repository.AuthRepository
import com.example.temuin.feature.auth.ui.screens.LoginScreen
import com.example.temuin.feature.auth.ui.screens.RegisterScreen
import com.example.temuin.feature.auth.ui.viewmodel.AuthViewModel

// HISTORY & SEARCH
import com.example.temuin.feature.history.ui.screens.HistoryScreen
import com.example.temuin.feature.history.ui.screens.SearchScreen

// CLAIM
import com.example.temuin.feature.claim.data.model.Claim
import com.example.temuin.feature.claim.data.repository.ClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseClaimRepository
import com.example.temuin.feature.claim.data.repository.SupabaseFoundItemRepository
import com.example.temuin.feature.claim.ui.screens.ClaimDetailScreen
import com.example.temuin.feature.claim.ui.screens.ClaimFormScreen
import com.example.temuin.feature.claim.ui.screens.IncomingClaimsScreen
import com.example.temuin.feature.claim.ui.viewmodel.ClaimViewModel
import com.example.temuin.feature.claim.ui.viewmodel.ClaimViewModelFactory
import com.example.temuin.feature.report.data.model.ReportType
import com.example.temuin.feature.report.data.model.ReportStatus

// FAVORITE
import com.example.temuin.feature.favorite.data.repository.SupabaseFavoriteRepository
import com.example.temuin.feature.favorite.ui.viewmodel.FavoriteViewModel
import com.example.temuin.feature.favorite.ui.viewmodel.FavoriteViewModelFactory

// HOME
import com.example.temuin.feature.home.ui.screens.HomeScreen

// PROFILE
import com.example.temuin.feature.profile.data.repository.DummyProfileRepository
import com.example.temuin.feature.profile.ui.viewmodel.ProfileViewModel
import com.example.temuin.feature.profile.ui.viewmodel.ProfileViewModelFactory

// REPORT
import com.example.temuin.feature.report.data.model.Report
import com.example.temuin.feature.report.data.repository.SupabaseReportRepository
import com.example.temuin.feature.report.ui.screens.ReportProgressScreen
import com.example.temuin.feature.report.ui.viewmodel.ReportViewModel
import com.example.temuin.feature.report.ui.viewmodel.ReportViewModelFactory

// REVIEW
import com.example.temuin.feature.review.data.model.ReviewContext
import com.example.temuin.feature.review.data.model.ReviewRole
import com.example.temuin.feature.review.data.repository.SupabaseReviewRepository
import com.example.temuin.feature.review.util.createReviewRoute
import com.example.temuin.feature.review.ui.components.TemuinDark
import com.example.temuin.feature.review.ui.components.TemuinMuted
import com.example.temuin.feature.review.ui.components.TemuinPaleBlue
import com.example.temuin.feature.review.ui.components.TemuinTeal
import com.example.temuin.feature.review.ui.screens.MyReceivedReviewsScreen
import com.example.temuin.feature.review.ui.screens.MyWrittenReviewsScreen
import com.example.temuin.feature.review.ui.screens.ReviewFormScreen
import com.example.temuin.feature.review.ui.screens.UserReviewsScreen
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModel
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModelFactory

// NAVIGATION
import com.example.temuin.navigation.Screen
import com.example.temuin.navigation.TemuinBottomBar
import com.example.temuin.navigation.profileFavoriteGraph
import com.example.temuin.navigation.reportGraph


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {
            ReviewNavigation()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewNavigation() {

    val navController = rememberNavController()

    // AUTH VIEWMODEL
    val context =
        androidx.compose.ui.platform.LocalContext.current
            .applicationContext

    val authRepository = remember {
        AuthRepository(context)
    }

    val authViewModel: AuthViewModel = viewModel(

        factory = remember(authRepository) {

            object : ViewModelProvider.Factory {

                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    @Suppress("UNCHECKED_CAST")
                    return AuthViewModel(
                        authRepository
                    ) as T
                }
            }
        }
    )

    val currentUserState =
        authViewModel.currentUser.collectAsState()

    val currentUser by currentUserState

    val currentUserId by rememberUpdatedState(
        currentUser?.id.orEmpty()
    )

    val defaultUserName by rememberUpdatedState(
        currentUser?.name.orEmpty()
    )

    val currentNim by rememberUpdatedState(
        currentUser?.nim.orEmpty()
    )

    val currentStudy =
        "Sistem Informasi"

    // REPOSITORY & VIEWMODEL REVIEW
    val repository = remember {

        SupabaseReviewRepository()
    }

    val reviewViewModel: ReviewViewModel = viewModel(

        factory = remember(repository) {

            ReviewViewModelFactory(repository)
        }
    )

    // VIEWMODEL PROFILE
    val profileViewModel: ProfileViewModel = viewModel(

        factory = remember {

            ProfileViewModelFactory(
                DummyProfileRepository()
            )
        }
    )

    // VIEWMODEL FAVORITE
    val favoriteViewModel: FavoriteViewModel = viewModel(

        factory = remember {

            FavoriteViewModelFactory(
                SupabaseFavoriteRepository()
            )
        }
    )

    // VIEWMODEL REPORT
    val reportViewModel: ReportViewModel = viewModel(

        factory = remember {

            ReportViewModelFactory(
                SupabaseReportRepository()
            )
        }
    )

    val profileState by
    profileViewModel.uiState.collectAsState()

    val activeUserName by rememberUpdatedState(
        currentUser?.name
            ?: profileState.profile?.fullName
            ?: defaultUserName
    )

    val activeUserPhone by rememberUpdatedState(
        currentUser?.phone?.takeIf {
            it.isNotBlank()
        }
            ?: profileState.profile?.phone
            ?: ""
    )

    LaunchedEffect(currentUserId) {

        if (currentUserId.isNotBlank()) {

            profileViewModel.load(currentUserId)

            reportViewModel.load(currentUserId)

            favoriteViewModel.load(currentUserId)

            reviewViewModel.initialize(currentUserId)

        } else {

            reviewViewModel.clearState()
        }
    }

    // REPOSITORY & VIEWMODEL CLAIM
    val claimRepository = remember {

        ClaimRepository()
    }

    val supabaseClaimRepository = remember {

        SupabaseClaimRepository()
    }

    val supabaseFoundItemRepository = remember {

        SupabaseFoundItemRepository()
    }

    val claimViewModel: ClaimViewModel = viewModel(

        factory = remember(
            claimRepository,
            supabaseClaimRepository,
            supabaseFoundItemRepository
        ) {

            ClaimViewModelFactory(

                repository = claimRepository,

                supabaseRepository =
                    supabaseClaimRepository,

                foundItemRepository =
                    supabaseFoundItemRepository
            )
        }
    )

    LaunchedEffect(currentUserId) {

        if (currentUserId.isNotBlank()) {

            claimViewModel.loadFoundItems()

            claimViewModel.loadClaims(currentUserId)

            claimViewModel.loadIncomingClaims(
                currentUserId
            )
        }
    }

    // Membuka form review berdasarkan laporan
    fun openReviewForReport(report: Report) {

        val claim = (

                claimViewModel.claims.value +

                        claimViewModel.incomingClaims.value

                ).firstOrNull {

                it.itemId == report.id &&

                        it.status == "Selesai" &&

                        it.handoverConfirmed &&

                        (
                                it.userId == currentUserId ||

                                        it.reportOwnerId == currentUserId
                                )
            }

        val route = claim?.let {

            createReviewRoute(
                it,
                currentUserId
            )
        }

        if (route == null) {

            Toast.makeText(

                context,

                "Tidak ada klaim selesai yang dapat diulas.",

                Toast.LENGTH_SHORT

            ).show()

        } else {

            val existing = reviewViewModel

                .uiState.value.writtenReviews

                .firstOrNull {

                    it.claimId == route.claimId
                }

            navController.navigate(

                if (existing == null) {

                    route

                } else {

                    Screen.ReviewForm(
                        reviewId = existing.id
                    )
                }
            )
        }
    }

    var showReportChoice by remember {

        mutableStateOf(false)
    }

    val backStackEntry by

    navController.currentBackStackEntryAsState()

    val currentRoute =

        backStackEntry?.destination?.route

    val mainRoutes = setOf(

        Screen.Home::class.qualifiedName,

        Screen.Search::class.qualifiedName,

        Screen.History::class.qualifiedName,

        Screen.Profile::class.qualifiedName
    )

    val showBottomBar =

        currentUser != null &&

                (
                        currentRoute in mainRoutes ||

                                mainRoutes.any {

                                    it != null &&

                                            currentRoute?.startsWith(it) == true
                                }
                        )

    // Bottom sheet pilihan jenis laporan
    if (showReportChoice) {

        ModalBottomSheet(

            onDismissRequest = {

                showReportChoice = false
            },

            containerColor = Color.White,

            shape = RoundedCornerShape(

                topStart = 24.dp,

                topEnd = 24.dp
            )

        ) {

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)

            ) {

                Text(

                    text = "Pilih Jenis Laporan",

                    style =
                        MaterialTheme.typography.titleLarge,

                    fontWeight = FontWeight.Bold,

                    color = TemuinDark
                )

                Text(

                    text =
                        "Pilih jenis laporan yang ingin kamu buat untuk warga kampus.",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = TemuinMuted
                )

                // Lapor Barang Ditemukan
                Card(

                    onClick = {

                        showReportChoice = false

                        navController.navigate(
                            Screen.ReportAdd
                        )
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(

                        containerColor = TemuinPaleBlue
                    )

                ) {

                    Row(

                        modifier = Modifier.padding(16.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Surface(

                            shape = CircleShape,

                            color = TemuinTeal,

                            modifier = Modifier.size(44.dp)

                        ) {

                            Box(

                                contentAlignment =
                                    Alignment.Center

                            ) {

                                Icon(

                                    Icons.Outlined.CheckCircle,

                                    contentDescription = null,

                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(

                            modifier = Modifier.weight(1f)

                        ) {

                            Text(

                                "Lapor Barang Ditemukan",

                                fontWeight = FontWeight.Bold,

                                color = TemuinDark,

                                fontSize = 15.sp
                            )

                            Text(

                                "Saya menemukan barang milik orang lain di area kampus.",

                                fontSize = 12.sp,

                                color = TemuinMuted
                            )
                        }
                    }
                }

                // Lapor Barang Hilang
                Card(

                    onClick = {

                        showReportChoice = false

                        navController.navigate(
                            Screen.ReportLost
                        )
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(

                        containerColor =
                            Color(0xFFFFE8E7)
                    )

                ) {

                    Row(

                        modifier = Modifier.padding(16.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Surface(

                            shape = CircleShape,

                            color = Color(0xFFC62828),

                            modifier = Modifier.size(44.dp)

                        ) {

                            Box(

                                contentAlignment =
                                    Alignment.Center

                            ) {

                                Icon(

                                    Icons.Outlined.ErrorOutline,

                                    contentDescription = null,

                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(

                            modifier = Modifier.weight(1f)

                        ) {

                            Text(

                                "Lapor Barang Hilang",

                                fontWeight = FontWeight.Bold,

                                color = TemuinDark,

                                fontSize = 15.sp
                            )

                            Text(

                                "Barang milik saya hilang atau tertinggal di area kampus.",

                                fontSize = 12.sp,

                                color = TemuinMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }

    Scaffold(

        bottomBar = {

            if (showBottomBar) {

                TemuinBottomBar(navController) {

                    showReportChoice = true
                }
            }
        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = Screen.Login,

            modifier = Modifier.padding(innerPadding)

        ) {

            // LOGIN
            composable<Screen.Login> {

                LoginScreen(

                    viewModel = authViewModel,

                    onLoginSuccess = {

                        navController.navigate(
                            Screen.Home
                        ) {

                            popUpTo<Screen.Login> {

                                inclusive = true
                            }
                        }
                    },

                    onNavigateRegister = {

                        navController.navigate(
                            Screen.Register
                        )
                    }
                )
            }

            // REGISTER
            composable<Screen.Register> {

                RegisterScreen(

                    viewModel = authViewModel,

                    onRegisterSuccess = {

                        navController.navigate(
                            Screen.Home
                        ) {

                            popUpTo<Screen.Login> {

                                inclusive = true
                            }
                        }
                    },

                    onNavigateLogin = {

                        navController.popBackStack()
                    }
                )
            }

            // SEARCH
            composable<Screen.Search> {

                SearchScreen(

                    viewModel = reportViewModel,

                    userId = currentUserId,

                    onReportClick = { reportId ->

                        navController.navigate(

                            Screen.ReportDetail(
                                reportId
                            )
                        )
                    }
                )
            }

            // HISTORY
            composable<Screen.History> { historyEntry ->

                val route: Screen.History =
                    historyEntry.toRoute()

                HistoryScreen(

                    reportViewModel =
                        reportViewModel,

                    claimViewModel =
                        claimViewModel,

                    userId = currentUserId,

                    initialTab = route.tab,

                    onReportClick = { reportId ->

                        navController.navigate(

                            Screen.ReportProgress(
                                reportId
                            )
                        )
                    },

                    onClaimClick = { claimId ->

                        navController.navigate(

                            Screen.ClaimDetail(
                                claimId
                            )
                        )
                    }
                )
            }

            // REPORT PROGRESS
            composable<Screen.ReportProgress> { entry ->

                val route: Screen.ReportProgress =
                    entry.toRoute()

                ReportProgressScreen(

                    viewModel = reportViewModel,

                    claimViewModel = claimViewModel,

                    reviewViewModel = reviewViewModel,

                    reportId = route.reportId,

                    ownerId = currentUserId,

                    onBack = {

                        navController.popBackStack()
                    },

                    onRate = { report ->

                        openReviewForReport(report)
                    }
                )
            }

            // PROFILE & FAVORITE
            profileFavoriteGraph(

                navController = navController,

                profileViewModel = profileViewModel,

                favoriteViewModel = favoriteViewModel,

                authViewModel = authViewModel,

                onLogout = {

                    reviewViewModel.clearState()

                    authViewModel.logout()

                    navController.navigate(
                        Screen.Login
                    ) {

                        popUpTo(0) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                reviewViewModel = reviewViewModel
            )

            // REPORT GRAPH
            reportGraph(

                navController = navController,

                reportViewModel = reportViewModel,

                favoriteViewModel = favoriteViewModel,

                reviewViewModel = reviewViewModel,

                authViewModel = authViewModel,

                onIncomingClaims = { report ->

                    navController.navigate(
                        Screen.ReportProgress(
                            report.id
                        )
                    )
                },

                onRate = { report ->

                    openReviewForReport(report)
                }
            )

            // INCOMING CLAIMS
            composable<Screen.IncomingClaims> {

                IncomingClaimsScreen(

                    viewModel = claimViewModel,

                    ownerId = currentUserId,

                    onBack = {

                        navController.popBackStack()
                    }
                )
            }

            // CLAIM DETAIL
            composable<Screen.ClaimDetail> { entry ->

                val route: Screen.ClaimDetail =
                    entry.toRoute()

                val claims by claimViewModel.claims

                val incoming by
                claimViewModel.incomingClaims

                val selected by
                claimViewModel.selectedClaim

                val claim =

                    selected?.takeIf {

                        it.id == route.claimId
                    }

                        ?: (claims + incoming)

                            .firstOrNull {

                                it.id == route.claimId
                            }

                LaunchedEffect(route.claimId) {

                    claimViewModel.getClaimById(
                        route.claimId
                    )
                }

                LaunchedEffect(claim?.handoverConfirmed) {

                    if (claim?.handoverConfirmed == true) {

                        reportViewModel.load(
                            currentUserId
                        )
                    }
                }

                val reviewState by

                reviewViewModel.uiState.collectAsState()

                ClaimDetailScreen(

                    claim = claim,

                    alreadyReviewed =

                        reviewState.writtenReviews.any {

                            it.claimId == route.claimId
                        },

                    onConfirmReceipt = {

                        claimViewModel.confirmHandover(
                            route.claimId
                        )
                    },

                    onRate = {

                        val reviewRoute = claim?.let {

                            createReviewRoute(

                                it,

                                currentUserId
                            )
                        }

                        if (reviewRoute != null) {

                            navController.navigate(
                                reviewRoute
                            )

                        } else {

                            Toast.makeText(

                                context,

                                "Klaim belum selesai atau tidak valid.",

                                Toast.LENGTH_SHORT

                            ).show()
                        }
                    },

                    onBack = {

                        navController.popBackStack()
                    }
                )
            }

            // FORMULIR KLAIM KEPEMILIKAN
            composable<Screen.ClaimForm> { backStackEntry ->

                val route: Screen.ClaimForm =
                    backStackEntry.toRoute()

                // AMBIL PENGGUNA LANGSUNG DARI AUTH
                val loggedInUser by
                authViewModel.currentUser.collectAsState()

                val claimUserId =
                    loggedInUser?.id.orEmpty()

                val claimUserName =
                    loggedInUser?.name.orEmpty()

                val claimUserPhone =
                    loggedInUser?.phone.orEmpty()

                // STATE FORM
                val isSubmitting by
                claimViewModel.isSubmitting

                val submitError by
                claimViewModel.submitError

                val reportState by
                reportViewModel.uiState.collectAsState()

                val report =
                    reportState.reports.firstOrNull {

                        it.id == route.reportId
                    }

                // REFRESH DATA LAPORAN
                LaunchedEffect(
                    route.reportId,
                    claimUserId
                ) {

                    claimViewModel.clearSubmitError()

                    if (claimUserId.isNotBlank()) {

                        reportViewModel.load(
                            claimUserId
                        )
                    }
                }

                ClaimFormScreen(

                    itemName =

                        report?.itemName
                            ?: route.itemName,

                    itemLocation =

                        report?.location
                            ?: route.itemLocation,

                    defaultWhatsapp =
                        claimUserPhone,

                    isSubmitting =
                        isSubmitting,

                    errorMessage =
                        submitError,

                    onClearError = {

                        claimViewModel.clearSubmitError()
                    },

                    onSubmit = { description, whatsapp ->

                        // GUNAKAN IDENTITAS AKUN TERBARU
                        val user =
                            authViewModel.currentUser.value

                        val selectedReport =
                            reportViewModel.getById(
                                route.reportId
                            )

                        when {

                            user == null ||
                                    user.id.isBlank() -> {

                                Toast.makeText(

                                    context,

                                    "Silakan login terlebih dahulu.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            selectedReport == null -> {

                                Toast.makeText(

                                    context,

                                    "Laporan barang tidak ditemukan.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            selectedReport.ownerId ==
                                    user.id -> {

                                Toast.makeText(

                                    context,

                                    "Kamu tidak dapat mengklaim barang milik sendiri.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            selectedReport.type !=
                                    ReportType.FOUND -> {

                                Toast.makeText(

                                    context,

                                    "Hanya barang temuan yang dapat diklaim.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            selectedReport.status !in listOf(

                                ReportStatus.ACTIVE,

                                ReportStatus.CLAIM_PENDING

                            ) -> {

                                Toast.makeText(

                                    context,

                                    "Barang sudah tidak dapat diklaim.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            description.isBlank() -> {

                                Toast.makeText(

                                    context,

                                    "Bukti kepemilikan wajib diisi.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            whatsapp.isBlank() -> {

                                Toast.makeText(

                                    context,

                                    "Nomor WhatsApp wajib diisi.",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }

                            else -> {

                                claimViewModel.submitClaim(

                                    claim = Claim(

                                        id = "",

                                        userId =
                                            user.id,

                                        itemId =
                                            selectedReport.id,

                                        itemName =
                                            selectedReport.itemName,

                                        claimDescription =
                                            description.trim(),

                                        whatsapp =
                                            whatsapp.trim(),

                                        pickupLocation = "",

                                        evidenceUri = null,

                                        claimDate =
                                            java.time.LocalDate
                                                .now()
                                                .toString(),

                                        status =
                                            "Menunggu",

                                        reportOwnerId =
                                            selectedReport.ownerId,

                                        reportOwnerName =
                                            selectedReport.ownerName,

                                        claimantName =
                                            user.name
                                    ),

                                    onSuccess = {

                                        reportViewModel.load(
                                            user.id
                                        )

                                        claimViewModel.loadClaims(
                                            user.id
                                        )

                                        Toast.makeText(

                                            context,

                                            "Pengajuan klaim berhasil dikirim.",

                                            Toast.LENGTH_SHORT

                                        ).show()

                                        navController.navigate(

                                            Screen.History("Klaim")

                                        ) {

                                            popUpTo(Screen.Home) {

                                                inclusive = false
                                            }

                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    },

                    onBack = {

                        if (!isSubmitting) {

                            navController.popBackStack()
                        }
                    }
                )
            }

            // HOME
            composable<Screen.Home> {

                val favState by

                favoriteViewModel.uiState.collectAsState()

                val userClaims by claimViewModel.claims

                HomeScreen(

                    viewModel = reportViewModel,

                    userId = currentUserId,

                    userName = activeUserName,

                    avatarUrl =
                        profileState.profile?.avatarUrl,

                    onReportClick = { reportId ->

                        navController.navigate(

                            Screen.ReportDetail(
                                reportId
                            )
                        )
                    },

                    onEditClick = { reportId ->

                        navController.navigate(

                            Screen.ReportEdit(
                                reportId
                            )
                        )
                    },

                    onCreateClick = {

                        showReportChoice = true
                    },

                    onProgressClick = { reportId ->

                        navController.navigate(

                            Screen.ReportProgress(
                                reportId
                            )
                        )
                    },

                    onClaimClick = { claimId ->

                        navController.navigate(

                            Screen.ClaimDetail(
                                claimId
                            )
                        )
                    },

                    onProfileClick = {

                        navController.navigate(
                            Screen.Profile
                        )
                    },

                    claims = userClaims,

                    favoriteIds =
                        favState.favoriteIds,

                    onToggleFavorite = { reportId ->

                        favoriteViewModel.toggle(

                            currentUserId,

                            reportId
                        )
                    }
                )
            }

            // ULASAN PENGGUNA LAIN
            composable<Screen.UserReviews> { entry ->

                val route: Screen.UserReviews =
                    entry.toRoute()

                UserReviewsScreen(

                    viewModel = reviewViewModel,

                    currentUserId = currentUserId,

                    targetUserId = route.targetUserId,

                    targetUserName =
                        route.targetUserName.ifBlank {

                            "Pengguna Temuin"
                        },

                    targetNim = "-",

                    targetStudy = "-",

                    reviewContext = null,

                    canWriteReview = false,

                    onBack = {

                        navController.popBackStack()
                    },

                    onWriteReview = {},

                    onEditReview = { review ->

                        if (
                            review.reviewerId ==
                            currentUserId
                        ) {

                            navController.navigate(

                                Screen.ReviewForm(
                                    reviewId = review.id
                                )
                            )
                        }
                    }
                )
            }

            // ULASAN YANG DITERIMA
            composable<Screen.MyReceivedReviews> {

                MyReceivedReviewsScreen(

                    viewModel = reviewViewModel,

                    currentUserId = currentUserId,

                    currentUserName = activeUserName,

                    currentNim = currentNim,

                    currentStudy = currentStudy,

                    onBack = {

                        navController.popBackStack()
                    },

                    onEditReview = { review ->

                        navController.navigate(

                            Screen.ReviewForm(
                                reviewId = review.id
                            )
                        )
                    },

                    onViewWrittenReviews = {

                        navController.navigate(
                            Screen.MyWrittenReviews
                        )
                    }
                )
            }

            // ULASAN YANG DITULIS
            composable<Screen.MyWrittenReviews> {

                MyWrittenReviewsScreen(

                    viewModel = reviewViewModel,

                    currentUserId = currentUserId,

                    currentUserName = activeUserName,

                    onBack = {

                        navController.popBackStack()
                    },

                    onEditReview = { review ->

                        navController.navigate(

                            Screen.ReviewForm(
                                reviewId = review.id
                            )
                        )
                    }
                )
            }

            // FORM TAMBAH & EDIT REVIEW
            composable<Screen.ReviewForm> { entry ->

                val route: Screen.ReviewForm =
                    entry.toRoute()

                val state by

                reviewViewModel.uiState.collectAsState()

                val existing = route.reviewId?.let { id ->

                    state.writtenReviews.firstOrNull {

                        it.id == id
                    }
                }

                val role = existing?.targetRole

                    ?: runCatching {

                        ReviewRole.valueOf(route.role)

                    }.getOrNull()

                val recipientId =

                    existing?.reviewedUserId

                        ?: route.recipientId

                val reportId =

                    existing?.reportId

                        ?: route.reportId

                val claimId =

                    existing?.claimId

                        ?: route.claimId

                if (

                    role == null ||

                    currentUserId.isBlank() ||

                    recipientId.isBlank() ||

                    recipientId == currentUserId ||

                    reportId.isBlank() ||

                    (
                            route.reviewId != null &&

                                    existing == null
                            ) ||

                    (
                            route.reviewId == null &&

                                    claimId.isBlank()
                            )

                ) {

                    Column(

                        modifier = Modifier.fillMaxSize(),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center

                    ) {

                        Text(
                            "Data ulasan tidak ditemukan."
                        )

                        Spacer(
                            Modifier.height(12.dp)
                        )

                        androidx.compose.material3.Button(

                            onClick = {

                                navController.popBackStack()
                            }

                        ) {

                            Text("Kembali")
                        }
                    }

                } else {

                    ReviewFormScreen(

                        viewModel = reviewViewModel,

                        currentUserId = currentUserId,

                        currentUserName = activeUserName,

                        targetUserId = recipientId,

                        targetUserName =

                            existing?.reviewedUserName

                                ?: route.recipientName,

                        reviewContext = ReviewContext(

                            role = role,

                            reportId = reportId,

                            itemName =

                                existing?.itemName

                                    ?: route.itemName,

                            claimId = claimId
                        ),

                        existingReview = existing,

                        onBack = {

                            navController.popBackStack()
                        },

                        onSubmitted = {

                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}