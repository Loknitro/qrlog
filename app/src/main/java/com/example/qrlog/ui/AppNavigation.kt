package com.example.qrlog.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation(viewModel: InventarioViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lista") {
        composable("lista") {
            InventarioScreen(
                viewModel = viewModel,
                onAdicionarClick = { navController.navigate("cadastro") },
                onEscanearClick = { navController.navigate("scanner") },
                onItemClick = { itemId -> navController.navigate("detalhes/$itemId") }
            )
        }

        composable("scanner") {
            ScannerScreen(
                onCodigoLido = { codigo ->
                    viewModel.buscarPorCodigo(codigo) { itemExistente ->
                        if (itemExistente != null) {
                            navController.navigate("detalhes/${itemExistente.id}") {
                                popUpTo("scanner") { inclusive = true }
                            }
                        } else {
                            val codigoEncoded = Uri.encode(codigo)
                            navController.navigate("cadastro?codigo=$codigoEncoded") {
                                popUpTo("scanner") { inclusive = true }
                            }
                        }
                    }
                },
                onVoltar = { navController.popBackStack() }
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
            route = "cadastro?itemId={itemId}&codigo={codigo}",
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("codigo") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId")?.takeIf { it > 0 }
            val codigoInicial = backStackEntry.arguments?.getString("codigo")
            CadastroEdicaoScreen(
                itemId = itemId,
                codigoInicial = codigoInicial,
                viewModel = viewModel,
                onVoltar = { navController.popBackStack() }
            )
        }
    }
}