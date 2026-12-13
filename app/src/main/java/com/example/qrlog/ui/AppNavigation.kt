package com.example.qrlog.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seu.pacote.ui.InventarioViewModel

@Composable
fun AppNavigation(viewModel: InventarioViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lista") {
        composable("lista") {
            InventarioScreen(
                viewModel = viewModel,
                onAdicionarClick = { navController.navigate("cadastro") },
                onItemClick = { itemId -> navController.navigate("detalhes/$itemId") }
            )
        }

        composable(
            route = "detalhes/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
            DetalhesScreen(
                itemId = itemId,
                viewModel = viewModel,
                onVoltar = { navController.popBackStack() },
                onEditarClick = { id -> navController.navigate("cadastro?itemId=$id") }
            )
        }

        composable(
            route = "cadastro?itemId={itemId}",
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId")?.takeIf { it > 0 }
            CadastroEdicaoScreen(
                itemId = itemId,
                viewModel = viewModel,
                onVoltar = { navController.popBackStack() }
            )
        }
    }
}