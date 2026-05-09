package com.ivin.advent.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ivin.advent.ui.theme.screens.DutyRota.DutyRotaScreen
import com.ivin.advent.ui.theme.screens.getstarted.GetStartedScreen
import com.ivin.advent.ui.theme.screens.health.HealthScreen
import com.ivin.advent.ui.theme.screens.home.HomeScreen
import com.ivin.advent.ui.theme.screens.login.LoginScreen
import com.ivin.advent.ui.theme.screens.lostfound.LostFoundScreen
import com.ivin.advent.ui.theme.screens.news.ChurchNewsScreen
import com.ivin.advent.ui.theme.screens.pledge.PledgeScreen
import com.ivin.advent.ui.theme.screens.register.RegisterScreen
import com.ivin.advent.ui.theme.screens.sabbathschool.SabbathSchoolScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_GET_STARTED
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUTE_GET_STARTED) {
            GetStartedScreen(navController)
        }
        composable(ROUTE_LOGIN) {
            LoginScreen(navController)
        }
        composable(ROUTE_REGISTER) {
            RegisterScreen(navController)
        }
        composable(ROUTE_HOME) {
            HomeScreen(navController)
        }
        composable(ROUTE_PLEDGE) {
            PledgeScreen(onBackClick = { navController.popBackStack() })
        }
        composable(ROUTE_NEWS) {
            ChurchNewsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(ROUTE_ROSTER) {
            DutyRotaScreen(onBackClick = { navController.popBackStack() })
        }
        composable(ROUTE_HEALTH) {
            HealthScreen(navController)
        }
        composable(ROUTE_LOST_FOUND) {
            LostFoundScreen(navController)
        }
        composable(ROUTE_SABBATH_SCHOOL) {
            SabbathSchoolScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
