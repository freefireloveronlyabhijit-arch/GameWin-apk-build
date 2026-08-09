package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.EsportsViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        EsportsApp()
      }
    }
  }
}

@Composable
fun EsportsApp() {
    val navController = rememberNavController()
    val viewModel: EsportsViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.DASHBOARD) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToMatches = { category -> 
                    navController.navigate(Routes.matchListing(category))
                },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToWallet = { navController.navigate(Routes.WALLET) }
            )
        }
        
        composable(Routes.MATCH_LISTING) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "TOURNAMENT"
            MatchListingScreen(
                category = category,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onMatchClick = { matchId ->
                    navController.navigate(Routes.matchDetails(matchId))
                }
            )
        }
        
        composable(Routes.MATCH_DETAILS) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId") ?: ""
            MatchDetailsScreen(
                matchId = matchId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Routes.WALLET) {
            WalletScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
