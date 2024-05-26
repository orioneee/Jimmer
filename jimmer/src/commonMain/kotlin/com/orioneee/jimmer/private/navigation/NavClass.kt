package com.orioneee.jimmer.private.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.orioneee.jimmer.private.screens.DetailsScreen
import com.orioneee.jimmer.private.screens.JimmerScreen

class NavClass {
    @Composable
    fun Nav(navHostController: NavHostController) {
        NavHost(
            navController = navHostController,
            startDestination = Routes.MainScreen.route,
            exitTransition = { fadeOut(tween(300)) },
            popEnterTransition = { fadeIn(tween(300)) },
            enterTransition = {
                fadeIn(tween(300)) + slideInHorizontally(
                    initialOffsetX = { 500 },
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                fadeOut(tween(300)) + slideOutHorizontally(
                    targetOffsetX = { 500 },
                    animationSpec = tween(300)
                )
            },
        ) {
            composable(Routes.MainScreen.route) {
                JimmerScreen(navHostController)
            }
            composable(Routes.DeatilScreen.route + "/{id}") {
                val id = it.arguments?.getString("id")?.toLongOrNull() ?: 0
                DetailsScreen(id, navHostController)
            }
        }
    }
}
