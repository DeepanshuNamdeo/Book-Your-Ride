package com.android.bookyourride.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.android.bookyourride.ui.bookingsummary.BookingSummaryScreen
import com.android.bookyourride.ui.history.HistoryScreen
import com.android.bookyourride.ui.home.HomeScreen
import com.android.bookyourride.ui.home.LabelType
import com.android.bookyourride.ui.nickname.NicknameScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        //Home Screen route
        composable("home") {
            HomeScreen(navController = navController)
        }
        //Booking Summary Screen route
        composable(
            "bookingSummary/{bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) {
            BookingSummaryScreen(navController = navController)
        }
        //Nickname Screen route
        composable(
            "nickname/{labelType}/{locationId}",
            arguments = listOf(
                navArgument("labelType") { type = NavType.EnumType(LabelType::class.java) },
                navArgument("locationId") { type = NavType.LongType }
            )
        ) {
            NicknameScreen(
                navController = navController,
            )
        }
        //History Screen route
        composable("history") {
            HistoryScreen(navController = navController)
        }
    }
}
