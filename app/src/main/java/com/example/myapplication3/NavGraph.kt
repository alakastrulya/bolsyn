package com.example.myapplication3


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "person_list"
    ) {

        composable("person_list") {
            PersonListScreen(
                onPersonClick = { personId ->
                    if (personId == 0L) {
                        navController.navigate("add_person")
                    } else {
                        navController.navigate("person_detail/$personId")
                    }
                }
            )
        }


        composable("add_person") {
            AddEditPersonScreen(
                navController = navController,
                personId = null
            )
        }

        composable(
            route = "person_detail/{personId}",
            arguments = listOf(navArgument("personId") { type = NavType.LongType })
        ) { backStackEntry ->
            val personId = backStackEntry.arguments?.getLong("personId") ?: return@composable
            PersonDetailScreen(personId = personId)
        }

        composable(
            route = "edit_person/{personId}",
            arguments = listOf(navArgument("personId") { type = NavType.LongType })
        ) { backStackEntry ->
            val personId = backStackEntry.arguments?.getLong("personId")!!
            AddEditPersonScreen(
                navController = navController,
                personId = personId
            )
        }
    }
}