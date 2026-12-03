package com.example.temuin.navigation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.temuin.feature.auth.data.model.User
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

    userId: String,

    currentUser: User? = null,

    onLogout: () -> Unit,

    reviewViewModel: ReviewViewModel

) {

    composable<Screen.Profile> {

        val state by
        reviewViewModel.uiState.collectAsState()

        LaunchedEffect(userId) {

            reviewViewModel.loadReceivedReviews(userId)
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
                    Screen.History()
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

    composable<Screen.ProfileEdit> {

        EditProfileScreen(

            viewModel = profileViewModel,

            userId = userId,

            onBack = {

                navController.popBackStack()
            },

            onDone = {

                navController.popBackStack()
            }
        )
    }

    composable<Screen.Favorites> {

        FavoriteScreen(

            viewModel = favoriteViewModel,

            userId = userId,

            onBack = {

                navController.popBackStack()
            },

            onItemClick = { reportId ->

                navController.navigate(

                    Screen.FavoriteDetail(reportId)
                )
            }
        )
    }

    composable<Screen.FavoriteDetail> { entry ->

        val route: Screen.FavoriteDetail =
            entry.toRoute()

        FavoriteDetailScreen(

            viewModel = favoriteViewModel,

            userId = userId,

            reportId = route.reportId,

            onBack = {

                navController.popBackStack()
            },

            onOpenReport = { reportId ->

                navController.navigate(

                    Screen.ReportDetail(reportId)
                )
            },

            onClaim = { reportId ->

                navController.navigate(

                    Screen.ReportDetail(reportId)
                )
            }
        )
    }
}