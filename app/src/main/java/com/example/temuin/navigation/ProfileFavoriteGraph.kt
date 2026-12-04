package com.example.temuin.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.temuin.feature.auth.ui.viewmodel.AuthViewModel
import com.example.temuin.feature.favorite.ui.screens.FavoriteDetailScreen
import com.example.temuin.feature.favorite.ui.screens.FavoriteScreen
import com.example.temuin.feature.favorite.ui.viewmodel.FavoriteViewModel
import com.example.temuin.feature.profile.ui.screens.EditProfileScreen
import com.example.temuin.feature.profile.ui.screens.ProfileScreen
import com.example.temuin.feature.profile.ui.viewmodel.ProfileViewModel
import com.example.temuin.feature.review.ui.viewmodel.ReviewViewModel

fun NavGraphBuilder.profileFavoriteGraph(

    navController: NavController,

    profileViewModel: ProfileViewModel,

    favoriteViewModel: FavoriteViewModel,

    authViewModel: AuthViewModel,

    onLogout: () -> Unit,

    reviewViewModel: ReviewViewModel

) {

    // PROFIL
    composable<Screen.Profile> {

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val userId =
            currentUser?.id.orEmpty()

        val state by
        reviewViewModel.uiState.collectAsState()

        LaunchedEffect(userId) {

            if (userId.isNotBlank()) {

                reviewViewModel.loadReceivedReviews(
                    userId
                )
            }
        }

        ProfileScreen(

            viewModel = profileViewModel,

            favoriteViewModel = favoriteViewModel,

            userId = userId,

            currentUser = currentUser,

            onEdit = {

                navController.navigate(
                    Screen.ProfileEdit
                )
            },

            onOpenClaims = {

                navController.navigate(
                    Screen.History("Klaim")
                )
            },

            onOpenFavorites = {

                navController.navigate(
                    Screen.Favorites
                )
            },

            onOpenReviews = {

                navController.navigate(
                    Screen.MyReceivedReviews
                )
            },

            onLogout = onLogout,

            averageRating = state.averageRating,

            reviewCount = state.reviewCount
        )
    }

    // EDIT PROFIL
    composable<Screen.ProfileEdit> {

        val currentUser by
        authViewModel.currentUser.collectAsState()

        EditProfileScreen(

            viewModel = profileViewModel,

            userId =
                currentUser?.id.orEmpty(),

            onBack = {

                navController.popBackStack()
            },

            onDone = {

                navController.popBackStack()
            }
        )
    }

    // DAFTAR FAVORIT
    composable<Screen.Favorites> {

        val currentUser by
        authViewModel.currentUser.collectAsState()

        FavoriteScreen(

            viewModel = favoriteViewModel,

            userId =
                currentUser?.id.orEmpty(),

            onBack = {

                navController.popBackStack()
            },

            onItemClick = { reportId ->

                navController.navigate(

                    Screen.FavoriteDetail(
                        reportId
                    )
                )
            }
        )
    }

    // DETAIL FAVORIT
    composable<Screen.FavoriteDetail> { entry ->

        val currentUser by
        authViewModel.currentUser.collectAsState()

        val route: Screen.FavoriteDetail =
            entry.toRoute()

        FavoriteDetailScreen(

            viewModel = favoriteViewModel,

            userId =
                currentUser?.id.orEmpty(),

            reportId = route.reportId,

            onBack = {

                navController.popBackStack()
            },

            onOpenReport = { reportId ->

                navController.navigate(

                    Screen.ReportDetail(
                        reportId
                    )
                )
            },

            onClaim = { reportId ->

                navController.navigate(

                    Screen.ReportDetail(
                        reportId
                    )
                )
            }
        )
    }
}