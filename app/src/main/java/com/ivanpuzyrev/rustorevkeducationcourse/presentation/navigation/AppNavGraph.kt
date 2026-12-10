package com.ivanpuzyrev.rustorevkeducationcourse.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen.AppListScreen
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.AppDetailsScreen

@Composable
fun AppNavGraph(modifier: Modifier = Modifier) {

    val navController = rememberNavController()
    val activity = LocalActivity.current

    SharedTransitionLayout {
        NavHost(
            modifier = modifier,
            navController = navController,
            startDestination = AppListDestination.AppList
        ) {
            composable<AppListDestination.AppList> {
                AppListScreen(
                    onCardTap = {
                        navController.navigate(AppListDestination.AppScreen(it))
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable
                )
            }

            composable<AppListDestination.AppScreen> { backStackEntry ->
                val appId = backStackEntry.toRoute<AppListDestination.AppScreen>().appId

                AppDetailsScreen(
                    appId = appId,
                    onBackTap = {
                        navController.popBackStack()
                    },
                    onAppTap = {
                        navController.navigate(AppListDestination.AppScreen(it)) {
                            popUpTo(AppListDestination.AppList)
                        }
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable
                )
            }
        }
    }
}