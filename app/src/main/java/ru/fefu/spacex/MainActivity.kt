package ru.fefu.spacex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import dagger.hilt.android.AndroidEntryPoint
import ru.fefu.spacex.ui.detail.LaunchDetailScreen
import ru.fefu.spacex.ui.favorite.FavoriteLaunchesScreen
import ru.fefu.spacex.ui.list.LaunchListScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SpaceXNavHost()
        }
    }
}

@Composable
fun SpaceXNavHost() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "list") {

        composable("list") {
            LaunchListScreen(navController)
        }

        composable("detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")!!
            LaunchDetailScreen(id)
        }

        composable("favorites") {
            FavoriteLaunchesScreen(
                onLaunchClick = { launchId ->
                    navController.navigate("detail/$launchId")
                }
            )
        }
    }
}