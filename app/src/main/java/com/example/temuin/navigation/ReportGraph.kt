package com.example.temuin.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.temuin.feature.auth.ui.viewmodel.AuthViewModel
import com.example.temuin.feature.favorite.ui.viewmodel.FavoriteViewModel
import com.example.temuin.feature.report.data.model.Report
import com.example.temuin.feature.report.data.model.ReportType
import com.example.temuin.feature.report.ui.screens.ReportDetailScreen
import com.example.temuin.feature.report.ui.screens.ReportFormScreen
import com.example.temuin.feature.report.ui.screens.ReportSuccessScreen
import com.example.temuin.feature.report.ui.viewmodel.ReportViewModel
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModel

fun NavGraphBuilder.reportGraph(
    navController: NavController,
    reportViewModel: ReportViewModel,
    favoriteViewModel: FavoriteViewModel,
    reviewViewModel: ReviewViewModel? = null,
    authViewModel: AuthViewModel,
    onRate: (Report) -> Unit = {},
    onIncomingClaims: (Report) -> Unit = {}
) {

    // LAPOR BARANG DITEMUKAN
    composable<Screen.ReportAdd> {

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val userId = currentUser?.id.orEmpty()

        val userName = currentUser?.name.orEmpty()

        val defaultContact =
            currentUser?.phone.orEmpty()

        ReportFormScreen(
            viewModel = reportViewModel,
            userId = userId,
            userName = userName,
            defaultContact = defaultContact,
            reportId = null,
            initialType = ReportType.FOUND,

            onBack = {

                navController.navigate(Screen.Home) {

                    popUpTo(Screen.Home) {
                        inclusive = false
                    }

                    launchSingleTop = true
                }
            },

            onPublished = { newId ->

                navController.navigate(
                    Screen.ReportSuccess(newId)
                ) {

                    popUpTo<Screen.ReportAdd> {
                        inclusive = true
                    }
                }
            }
        )
    }

    // LAPOR BARANG HILANG
    composable<Screen.ReportLost> {

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val userId = currentUser?.id.orEmpty()

        val userName = currentUser?.name.orEmpty()

        val defaultContact =
            currentUser?.phone.orEmpty()

        ReportFormScreen(
            viewModel = reportViewModel,
            userId = userId,
            userName = userName,
            defaultContact = defaultContact,
            reportId = null,
            initialType = ReportType.LOST,

            onBack = {
                navController.popBackStack()
            },

            onPublished = { newId ->

                navController.navigate(
                    Screen.ReportSuccess(newId)
                ) {

                    popUpTo(Screen.Home) {
                        inclusive = false
                    }
                }
            }
        )
    }

    // EDIT LAPORAN
    composable<Screen.ReportEdit> { entry ->

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val route: Screen.ReportEdit =
            entry.toRoute()

        ReportFormScreen(

            viewModel = reportViewModel,

            userId =
                currentUser?.id.orEmpty(),

            userName =
                currentUser?.name.orEmpty(),

            defaultContact =
                currentUser?.phone.orEmpty(),

            reportId = route.reportId,

            onBack = {
                navController.popBackStack()
            },

            onPublished = {},

            onUpdated = {
                navController.popBackStack()
            }
        )
    }

    // LAPORAN BERHASIL DIBUAT
    composable<Screen.ReportSuccess> { entry ->

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val route: Screen.ReportSuccess =
            entry.toRoute()

        ReportSuccessScreen(

            viewModel = reportViewModel,

            userId =
                currentUser?.id.orEmpty(),

            reportId = route.reportId,

            onViewDetail = {

                navController.navigate(
                    Screen.ReportDetail(
                        route.reportId
                    )
                ) {

                    popUpTo(Screen.Home) {
                        inclusive = false
                    }
                }
            },

            onHome = {

                navController.navigate(
                    Screen.Home
                ) {

                    popUpTo(Screen.Home) {
                        inclusive = false
                    }

                    launchSingleTop = true
                }
            },

            onHistory = {

                navController.navigate(
                    Screen.History("Laporan")
                ) {

                    popUpTo(Screen.Home) {
                        inclusive = false
                    }
                }
            }
        )
    }

    // DETAIL LAPORAN
    composable<Screen.ReportDetail> { entry ->

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val userId =
            currentUser?.id.orEmpty()

        val route: Screen.ReportDetail =
            entry.toRoute()

        val favState by
        favoriteViewModel.uiState.collectAsState()

        val reviewState by (
                reviewViewModel?.uiState?.collectAsState()
                    ?: remember {
                        mutableStateOf(null)
                    }
                )

        val isReviewed =
            reviewState?.writtenReviews?.any {

                it.reportId == route.reportId &&
                        it.reviewerId == userId

            } == true

        ReportDetailScreen(

            viewModel = reportViewModel,

            userId = userId,

            reportId = route.reportId,

            onBack = {

                navController.popBackStack()
            },

            onEdit = { reportId ->

                navController.navigate(
                    Screen.ReportEdit(reportId)
                )
            },

            // MEMBUKA FORMULIR KLAIM
            onClaim = { report ->

                navController.navigate(

                    Screen.ClaimForm(

                        reportId = report.id,

                        itemName = report.itemName,

                        itemLocation = report.location
                    )
                ) {

                    launchSingleTop = true
                }
            },

            // MEMBUKA FORM REVIEW
            onRate = onRate,

            // MELIHAT KLAIM MASUK
            onIncomingClaims = onIncomingClaims,

            // FAVORIT
            isFavorite =
                route.reportId in favState.favoriteIds,

            onToggleFavorite = {

                if (userId.isNotBlank()) {

                    favoriteViewModel.toggle(
                        userId,
                        route.reportId
                    )
                }
            },

            alreadyReviewed = isReviewed,

            // MELIHAT ULASAN PELAPOR
            onViewReviews = { id, name ->

                navController.navigate(

                    Screen.UserReviews(

                        targetUserId = id,

                        targetUserName = name
                    )
                )
            }
        )
    }
}