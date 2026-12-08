package com.example.temuin.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.temuin.feature.auth.data.model.User
import com.example.temuin.feature.claim.data.model.Claim
import com.example.temuin.feature.claim.ui.viewmodel.ClaimViewModel
import com.example.temuin.feature.favorite.ui.screens.FavoriteDetailScreen
import com.example.temuin.feature.favorite.ui.screens.FavoriteScreen
import com.example.temuin.feature.favorite.ui.viewmodel.FavoriteViewModel
import com.example.temuin.feature.profile.ui.screens.EditProfileScreen
import com.example.temuin.feature.profile.ui.screens.ProfileScreen
import com.example.temuin.feature.profile.ui.viewmodel.ProfileViewModel
import com.example.temuin.feature.report.data.model.Report
import com.example.temuin.feature.report.ui.viewmodel.ReportViewModel
import com.example.temuin.feature.review.data.model.Review
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModel

fun NavGraphBuilder.profileFavoriteGraph(
    navController: NavController,
    profileViewModel: ProfileViewModel,
    favoriteViewModel: FavoriteViewModel,
    reportViewModel: ReportViewModel? = null,
    claimViewModel: ClaimViewModel? = null,
    reviewViewModel: ReviewViewModel? = null,
    userId: String,
    currentUser: User? = null,
    userReports: List<Report> = emptyList(),
    userClaims: List<Claim> = emptyList(),
    userReviews: List<Review> = emptyList(),
    onLogout: () -> Unit
) {
    composable<Screen.Profile> {
        val repState by (reportViewModel?.uiState?.collectAsState() ?: remember { mutableStateOf(null) })
        val revState by (reviewViewModel?.uiState?.collectAsState() ?: remember { mutableStateOf(null) })

        val reports = repState?.reports?.filter { it.ownerId == userId } ?: userReports
        val myClaims = claimViewModel?.claims?.value ?: emptyList()
        val incomingClaims = claimViewModel?.incomingClaims?.value ?: emptyList()
        val allClaims = (myClaims + incomingClaims + userClaims).distinctBy { it.id }
        val reviews = revState?.receivedReviews ?: userReviews

        LaunchedEffect(userId) {
            if (userId.isNotBlank()) {
                profileViewModel.load(userId, currentUser)
                reportViewModel?.load(userId)
                favoriteViewModel.load(userId)
                claimViewModel?.loadClaims(userId)
                claimViewModel?.loadIncomingClaims(userId)
                reviewViewModel?.loadWrittenReviews(userId)
                reviewViewModel?.loadReceivedReviews(userId)
            }
        }

        ProfileScreen(
            viewModel = profileViewModel,
            favoriteViewModel = favoriteViewModel,
            userId = userId,
            currentUser = currentUser,
            userReports = reports,
            userClaims = allClaims,
            userReviews = reviews,
            onClaimClick = { claimId -> navController.navigate(Screen.ClaimDetail(claimId)) },
            onEdit = { navController.navigate(Screen.ProfileEdit) },
            onOpenReports = { navController.navigate(Screen.History("Laporan")) },
            onOpenClaims = { navController.navigate(Screen.History("Klaim")) },
            onOpenFavorites = { navController.navigate(Screen.Favorites) },
            onOpenReviews = { navController.navigate(Screen.MyReceivedReviews) },
            onLogout = onLogout
        )
    }

    composable<Screen.ProfileEdit> {
        EditProfileScreen(
            viewModel = profileViewModel,
            userId = userId,
            onBack = { navController.popBackStack() },
            onDone = { navController.popBackStack() }
        )
    }

    composable<Screen.Favorites> {
        FavoriteScreen(
            viewModel = favoriteViewModel,
            userId = userId,
            onBack = { navController.popBackStack() },
            onItemClick = { reportId -> navController.navigate(Screen.ReportDetail(reportId)) }
        )
    }

    composable<Screen.FavoriteDetail> { entry ->
        val route: Screen.FavoriteDetail = entry.toRoute()
        FavoriteDetailScreen(
            viewModel = favoriteViewModel,
            userId = userId,
            reportId = route.reportId,
            onBack = { navController.popBackStack() }
        )
    }
}
